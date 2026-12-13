package io.github.dawncraft.magnetics.platform

import io.github.dawncraft.magnetics.network.ServerboundWriteCardPayload
import io.github.dawncraft.magnetics.recipe.LightningStrikeRecipe
import io.github.dawncraft.magnetics.recipe.ModRecipeTypes
import net.fabricmc.api.EnvType
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking
import net.fabricmc.fabric.api.menu.v1.ExtendedMenuProvider
import net.fabricmc.fabric.api.menu.v1.ExtendedMenuType
import net.fabricmc.fabric.api.recipe.v1.FabricRecipeAccess
import net.fabricmc.fabric.api.transfer.v1.context.ContainerItemContext
import net.fabricmc.fabric.api.transfer.v1.item.ContainerStorage
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction
import net.fabricmc.loader.api.FabricLoader
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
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
import team.reborn.energy.api.EnergyStorage
import java.nio.file.Files

internal object MagneticsFabricConfig {
    @Volatile
    private var loaded = false

    @Volatile
    var useSeparateCreativeTab: Boolean = false
        private set

    @Volatile
    var lightningStrikeEnergy: Int = 50000
        private set

    fun ensureLoaded() {
        if (loaded) return
        synchronized(this) {
            if (loaded) return
            val configPath = FabricLoader.getInstance().configDir.resolve("magnetics-common.toml")
            if (Files.isRegularFile(configPath)) {
                for (rawLine in Files.readAllLines(configPath)) {
                    val line = rawLine.substringBefore('#').trim()
                    if (line.isEmpty() || '=' !in line) continue
                    val key = line.substringBefore('=').trim()
                    val value = line.substringAfter('=').trim()
                    when (key) {
                        "useSeparateCreativeTab" -> {
                            value.toBooleanStrictOrNull()?.let { useSeparateCreativeTab = it }
                        }
                        "lightningStrikeEnergy" -> {
                            value.toIntOrNull()?.coerceAtLeast(0)?.let { lightningStrikeEnergy = it }
                        }
                    }
                }
            } else {
                runCatching {
                    Files.createDirectories(configPath.parent)
                    Files.writeString(
                        configPath,
                        buildString {
                            appendLine("# Whether use separate creative tab or not")
                            appendLine("useSeparateCreativeTab = false")
                            appendLine()
                            appendLine("# Amount of Forge Energy charged per lightning strike")
                            appendLine("# Range: >= 0")
                            appendLine("lightningStrikeEnergy = 50000")
                        },
                    )
                }
            }
            loaded = true
        }
    }
}

actual object MagneticsPlatform {
    actual fun isClient(): Boolean =
        FabricLoader.getInstance().environmentType == EnvType.CLIENT

    actual fun isModLoaded(modId: String): Boolean =
        FabricLoader.getInstance().isModLoaded(modId)

    actual fun useSeparateCreativeTab(): Boolean {
        MagneticsFabricConfig.ensureLoaded()
        return MagneticsFabricConfig.useSeparateCreativeTab
    }

    actual fun lightningStrikeEnergy(): Int {
        MagneticsFabricConfig.ensureLoaded()
        return MagneticsFabricConfig.lightningStrikeEnergy
    }

    actual fun <M : AbstractContainerMenu> createBlockPosMenuType(
        factory: (Int, Inventory, BlockPos) -> M,
    ): MenuType<M> = ExtendedMenuType(
        { containerId, inventory, pos -> factory(containerId, inventory, pos) },
        BlockPos.STREAM_CODEC,
    )

    actual fun openBlockMenu(player: ServerPlayer, provider: MenuProvider, pos: BlockPos) {
        player.openMenu(
            object : ExtendedMenuProvider<BlockPos> {
                override fun getScreenOpeningData(player: ServerPlayer): BlockPos = pos

                override fun getDisplayName(): Component = provider.displayName

                override fun createMenu(
                    containerId: Int,
                    playerInventory: Inventory,
                    player: Player,
                ): AbstractContainerMenu? = provider.createMenu(containerId, playerInventory, player)
            },
        )
    }

    actual fun sendToServer(payload: ServerboundWriteCardPayload) {
        FabricClientNetwork.send(payload)
    }

    actual fun onEntityStruckByLightning(entity: Entity, bolt: LightningBolt): Boolean = false

    actual fun canItemReceiveEnergy(stack: ItemStack): Boolean {
        val context = ContainerItemContext.withConstant(stack)
        val storage = context.find(EnergyStorage.ITEM) ?: return false
        return storage.supportsInsertion() && storage.capacity > 0L
    }

    actual fun chargeContainerSlotItem(container: Container, slot: Int, maxReceive: Int): Int {
        if (maxReceive <= 0) return 0
        val slotStorage = ContainerStorage.of(container, null).getSlot(slot)
        val energy = ContainerItemContext.ofSingleSlot(slotStorage).find(EnergyStorage.ITEM) ?: return 0
        return insertEnergy(energy, maxReceive)
    }

    actual fun pushEnergyToNeighbor(level: Level, neighborPos: BlockPos, side: Direction, maxPush: Int): Int {
        if (maxPush <= 0) return 0
        val energy = EnergyStorage.SIDED.find(level, neighborPos, side) ?: return 0
        return insertEnergy(energy, maxPush)
    }

    private fun insertEnergy(energy: EnergyStorage, maxAmount: Int): Int {
        if (maxAmount <= 0 || !energy.supportsInsertion()) return 0
        var remaining = maxAmount.toLong()
        Transaction.openOuter().use { transaction ->
            for (iteration in 0 until 1000) {
                if (remaining <= 0L) break
                val inserted = energy.insert(remaining, transaction)
                if (inserted <= 0L) break
                remaining -= inserted
            }
            if (remaining < maxAmount.toLong()) {
                transaction.commit()
            }
        }
        return (maxAmount.toLong() - remaining).toInt()
    }

    actual fun getSyncedLightningStrikeRecipes(level: Level?): Collection<LightningStrikeRecipe> {
        val access = level?.recipeAccess() as? FabricRecipeAccess ?: return emptyList()
        return access.synchronizedRecipes.getAllOfType(ModRecipeTypes.LIGHTNING_STRIKE.get()).map { it.value() }
    }

    private object FabricClientNetwork {
        fun send(payload: ServerboundWriteCardPayload) {
            ClientPlayNetworking.send(payload)
        }
    }
}
