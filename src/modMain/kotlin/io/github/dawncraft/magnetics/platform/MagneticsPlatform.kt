package io.github.dawncraft.magnetics.platform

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

expect object MagneticsPlatform {
    fun isClient(): Boolean

    fun isModLoaded(modId: String): Boolean

    fun useSeparateCreativeTab(): Boolean

    fun lightningStrikeEnergy(): Int

    fun <M : AbstractContainerMenu> createBlockPosMenuType(
        factory: (Int, Inventory, BlockPos) -> M,
    ): MenuType<M>

    fun openBlockMenu(player: ServerPlayer, provider: MenuProvider, pos: BlockPos)

    fun sendToServer(payload: ServerboundWriteCardPayload)

    fun onEntityStruckByLightning(entity: Entity, bolt: LightningBolt): Boolean

    fun canItemReceiveEnergy(stack: ItemStack): Boolean

    fun chargeContainerSlotItem(container: Container, slot: Int, maxReceive: Int): Int

    fun pushEnergyToNeighbor(level: Level, neighborPos: BlockPos, side: Direction, maxPush: Int): Int

    fun getSyncedLightningStrikeRecipes(level: Level?): Collection<LightningStrikeRecipe>
}
