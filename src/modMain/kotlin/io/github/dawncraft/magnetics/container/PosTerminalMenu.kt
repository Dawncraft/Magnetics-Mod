package io.github.dawncraft.magnetics.container

import io.github.dawncraft.magnetics.blockentity.PosTerminalBlockEntity
import net.minecraft.core.BlockPos
import net.minecraft.world.entity.player.Inventory
import net.minecraft.world.entity.player.Player
import net.minecraft.world.inventory.Slot
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.block.entity.BlockEntity

class PosTerminalMenu(
    containerId: Int,
    playerInventory: Inventory,
    targetEntity: BlockEntity?,
) : SingleSlotContainerMenu(ModMenuTypes.POS_TERMINAL.get(), containerId) {

    val blockEntity: PosTerminalBlockEntity? =
        targetEntity as? PosTerminalBlockEntity

    constructor(containerId: Int, playerInventory: Inventory, pos: BlockPos) :
        this(containerId, playerInventory, playerInventory.player.level().getBlockEntity(pos))

    init {
        if (blockEntity != null) {
            addSlot(
                object : Slot(blockEntity, PosTerminalBlockEntity.SLOT_CARD, 17, 8, Section.CONTAINER) {
                    override fun mayPlace(stack: ItemStack): Boolean =
                        container.canPlaceItem(containerSlot, stack)
                },
            )
        }
        addStandardInventorySlots(playerInventory, 8, 84)
    }

    override fun stillValid(player: Player): Boolean =
        blockEntity?.stillValid(player) == true

    override fun quickMoveStack(player: Player, slotIndex: Int): ItemStack {
        if (blockEntity == null) return ItemStack.EMPTY
        return super.quickMoveStack(player, slotIndex)
    }
}
