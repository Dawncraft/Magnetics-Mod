package io.github.dawncraft.magnetics.platform

import io.github.dawncraft.magnetics.MagneticsMod
import io.github.dawncraft.magnetics.network.ServerboundWriteCardPayload
import io.github.dawncraft.magnetics.recipe.LightningStrikeRecipe
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.Container
import net.minecraft.world.MenuProvider
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LightningBolt
import net.minecraft.world.entity.player.Inventory
import net.minecraft.world.inventory.AbstractContainerMenu
import net.minecraft.world.inventory.MenuType
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.minecraftforge.common.ForgeConfigSpec
import net.minecraftforge.common.capabilities.ForgeCapabilities
import net.minecraftforge.common.extensions.IForgeMenuType
import net.minecraftforge.energy.IEnergyStorage
import net.minecraftforge.event.ForgeEventFactory
import net.minecraftforge.fml.ModList
import net.minecraftforge.fml.loading.FMLEnvironment
import net.minecraftforge.network.ChannelBuilder
import net.minecraftforge.network.PacketDistributor

internal object MagneticsForgeConfig {
    val SPEC: ForgeConfigSpec
    val USE_SEPARATE_CREATIVE_TAB: ForgeConfigSpec.BooleanValue
    val LIGHTNING_STRIKE_ENERGY: ForgeConfigSpec.IntValue

    init {
        val builder = ForgeConfigSpec.Builder()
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

internal object MagneticsForgeNetwork {
    private const val PROTOCOL_VERSION = 1

    val CHANNEL = ChannelBuilder.named(MagneticsMod.id("main"))
        .networkProtocolVersion(PROTOCOL_VERSION)
        .optional()
        .payloadChannel()
        .play()
        .serverbound()
        .addMain(ServerboundWriteCardPayload.TYPE, ServerboundWriteCardPayload.STREAM_CODEC) { payload, context ->
            val sender = context.sender
            if (sender != null) {
                ServerboundWriteCardPayload.handle(payload, sender)
            }
            context.packetHandled = true
        }
        .build()

    fun init() {
        checkNotNull(CHANNEL)
    }
}

actual object MagneticsPlatform {
    actual fun isClient(): Boolean = FMLEnvironment.dist.isClient

    actual fun isModLoaded(modId: String): Boolean = ModList.isLoaded(modId)

    actual fun useSeparateCreativeTab(): Boolean =
        if (MagneticsForgeConfig.SPEC.isLoaded) MagneticsForgeConfig.USE_SEPARATE_CREATIVE_TAB.get() else false

    actual fun lightningStrikeEnergy(): Int =
        if (MagneticsForgeConfig.SPEC.isLoaded) MagneticsForgeConfig.LIGHTNING_STRIKE_ENERGY.get() else 50000

    actual fun <M : AbstractContainerMenu> createBlockPosMenuType(
        factory: (Int, Inventory, BlockPos) -> M,
    ): MenuType<M> = IForgeMenuType.create { containerId, inventory, buffer ->
        factory(containerId, inventory, buffer.readBlockPos())
    }

    actual fun openBlockMenu(player: ServerPlayer, provider: MenuProvider, pos: BlockPos) {
        player.openMenu(provider, pos)
    }

    actual fun sendToServer(payload: ServerboundWriteCardPayload) {
        MagneticsForgeNetwork.CHANNEL.send(payload, PacketDistributor.SERVER.noArg())
    }

    actual fun onEntityStruckByLightning(entity: Entity, bolt: LightningBolt): Boolean =
        ForgeEventFactory.onEntityStruckByLightning(entity, bolt)

    actual fun canItemReceiveEnergy(stack: ItemStack): Boolean {
        val storage = stack.getCapability(ForgeCapabilities.ENERGY).orElse(null) ?: return false
        return storage.canReceive() && storage.maxEnergyStored > 0
    }

    actual fun chargeContainerSlotItem(container: Container, slot: Int, maxReceive: Int): Int {
        if (maxReceive <= 0) return 0
        val stack = container.getItem(slot)
        if (stack.isEmpty) return 0
        val storage = stack.getCapability(ForgeCapabilities.ENERGY).orElse(null) ?: return 0
        val received = insertEnergy(storage, maxReceive)
        if (received > 0) {
            container.setItem(slot, stack)
        }
        return received
    }

    actual fun pushEnergyToNeighbor(level: Level, neighborPos: BlockPos, side: Direction, maxPush: Int): Int {
        if (maxPush <= 0) return 0
        val blockEntity = level.getBlockEntity(neighborPos) ?: return 0
        val storage = blockEntity.getCapability(ForgeCapabilities.ENERGY, side).orElse(null) ?: return 0
        return insertEnergy(storage, maxPush)
    }

    private fun insertEnergy(storage: IEnergyStorage, maxAmount: Int): Int {
        if (maxAmount <= 0 || !storage.canReceive()) return 0
        var remaining = maxAmount
        for (iteration in 0 until 1000) {
            if (remaining <= 0) break
            val received = storage.receiveEnergy(remaining, false)
            if (received <= 0) break
            remaining -= received
        }
        return maxAmount - remaining
    }

    actual fun getSyncedLightningStrikeRecipes(level: Level?): Collection<LightningStrikeRecipe> = emptyList()
}
