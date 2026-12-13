package io.github.dawncraft.magnetics.platform

import io.github.dawncraft.magnetics.network.ServerboundWriteCardPayload
import io.github.dawncraft.magnetics.recipe.LightningStrikeRecipe
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.chat.Component
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.Container
import net.minecraft.world.MenuProvider
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LightningBolt
import net.minecraft.world.entity.player.Inventory
import net.minecraft.world.entity.player.Player
import net.minecraft.world.inventory.AbstractContainerMenu
import net.minecraft.world.inventory.MenuType
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.neoforged.fml.ModList
import net.neoforged.fml.loading.FMLEnvironment
import net.neoforged.neoforge.capabilities.Capabilities
import net.neoforged.neoforge.client.network.ClientPacketDistributor
import net.neoforged.neoforge.common.ModConfigSpec
import net.neoforged.neoforge.common.extensions.IMenuProviderExtension
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension
import net.neoforged.neoforge.event.EventHooks
import net.neoforged.neoforge.transfer.access.ItemAccess
import net.neoforged.neoforge.transfer.energy.EnergyHandler
import net.neoforged.neoforge.transfer.item.VanillaContainerWrapper
import net.neoforged.neoforge.transfer.transaction.Transaction

internal object MagneticsNeoForgeConfig {
    val SPEC: ModConfigSpec
    val USE_SEPARATE_CREATIVE_TAB: ModConfigSpec.BooleanValue
    val LIGHTNING_STRIKE_ENERGY: ModConfigSpec.IntValue

    init {
        val builder = ModConfigSpec.Builder()
        USE_SEPARATE_CREATIVE_TAB = builder
            .comment("Whether use separate creative tab or not")
            .translation("config.magnetics.useSeparateCreativeTab")
            .define("useSeparateCreativeTab", false)
        LIGHTNING_STRIKE_ENERGY = builder
            .comment("Amount of Forge Energy charged per lightning strike")
            .translation("config.magnetics.lightningStrikeEnergy")
            .defineInRange("lightningStrikeEnergy", 50000, 0, Int.MAX_VALUE)
        SPEC = builder.build()
    }
}

internal object MagneticsNeoForgeClientRecipes {
    @Volatile
    var syncedRecipes: List<LightningStrikeRecipe> = emptyList()
}

actual object MagneticsPlatform {
    actual fun isClient(): Boolean = FMLEnvironment.getDist().isClient

    actual fun isModLoaded(modId: String): Boolean = ModList.get().isLoaded(modId)

    actual fun useSeparateCreativeTab(): Boolean =
        if (MagneticsNeoForgeConfig.SPEC.isLoaded) MagneticsNeoForgeConfig.USE_SEPARATE_CREATIVE_TAB.get() else false

    actual fun lightningStrikeEnergy(): Int =
        if (MagneticsNeoForgeConfig.SPEC.isLoaded) MagneticsNeoForgeConfig.LIGHTNING_STRIKE_ENERGY.get() else 50000

    actual fun <M : AbstractContainerMenu> createBlockPosMenuType(
        factory: (Int, Inventory, BlockPos) -> M,
    ): MenuType<M> = IMenuTypeExtension.create { containerId, inventory, buffer ->
        factory(containerId, inventory, buffer.readBlockPos())
    }

    actual fun openBlockMenu(player: ServerPlayer, provider: MenuProvider, pos: BlockPos) {
        player.openMenu(
            object : MenuProvider, IMenuProviderExtension {
                override fun getDisplayName(): Component = provider.displayName

                override fun createMenu(
                    containerId: Int,
                    playerInventory: Inventory,
                    player: Player,
                ): AbstractContainerMenu? = provider.createMenu(containerId, playerInventory, player)

                override fun writeClientSideData(menu: AbstractContainerMenu, buffer: RegistryFriendlyByteBuf) {
                    buffer.writeBlockPos(pos)
                }

                override fun writeClientSideData(
                    player: ServerPlayer,
                    menu: AbstractContainerMenu,
                    buffer: RegistryFriendlyByteBuf,
                ) {
                    buffer.writeBlockPos(pos)
                }
            },
        )
    }

    actual fun sendToServer(payload: ServerboundWriteCardPayload) {
        NeoForgeClientNetwork.send(payload)
    }

    actual fun onEntityStruckByLightning(entity: Entity, bolt: LightningBolt): Boolean =
        EventHooks.onEntityStruckByLightning(entity, bolt)

    actual fun canItemReceiveEnergy(stack: ItemStack): Boolean {
        val handler = ItemAccess.forStack(stack).getCapability(Capabilities.Energy.ITEM) ?: return false
        if (handler.capacityAsLong <= 0L) return false
        Transaction.openRoot().use { transaction ->
            return handler.insert(1, transaction) > 0 || handler.amountAsLong >= handler.capacityAsLong
        }
    }

    actual fun chargeContainerSlotItem(container: Container, slot: Int, maxReceive: Int): Int {
        if (maxReceive <= 0) return 0
        val itemHandler = VanillaContainerWrapper.of(container)
        val energy = ItemAccess.forHandlerIndex(itemHandler, slot).getCapability(Capabilities.Energy.ITEM) ?: return 0
        return insertEnergy(energy, maxReceive)
    }

    actual fun pushEnergyToNeighbor(level: Level, neighborPos: BlockPos, side: Direction, maxPush: Int): Int {
        if (maxPush <= 0) return 0
        val energy = level.getCapability(Capabilities.Energy.BLOCK, neighborPos, side) ?: return 0
        return insertEnergy(energy, maxPush)
    }

    private fun insertEnergy(energy: EnergyHandler, maxAmount: Int): Int {
        if (maxAmount <= 0) return 0
        var remaining = maxAmount
        Transaction.openRoot().use { transaction ->
            for (iteration in 0 until 1000) {
                if (remaining <= 0) break
                val inserted = energy.insert(remaining, transaction)
                if (inserted <= 0) break
                remaining -= inserted
            }
            if (remaining < maxAmount) {
                transaction.commit()
            }
        }
        return maxAmount - remaining
    }

    actual fun getSyncedLightningStrikeRecipes(level: Level?): Collection<LightningStrikeRecipe> =
        MagneticsNeoForgeClientRecipes.syncedRecipes

    private object NeoForgeClientNetwork {
        fun send(payload: ServerboundWriteCardPayload) {
            ClientPacketDistributor.sendToServer(payload)
        }
    }
}
