package io.github.dawncraft.magnetics.container

import io.github.dawncraft.magnetics.blockentity.LightningArresterBlockEntity
import net.minecraft.world.Container
import net.minecraft.world.SimpleContainer
import net.minecraft.world.entity.player.Inventory
import net.minecraft.world.entity.player.Player
import net.minecraft.world.inventory.AbstractContainerMenu
import net.minecraft.world.inventory.MenuType
import net.minecraft.world.inventory.Slot
import net.minecraft.world.item.ItemStack

abstract class SingleSlotContainerMenu(
    menuType: MenuType<*>,
    containerId: Int,
) : AbstractContainerMenu(menuType, containerId) {

    override fun quickMoveStack(player: Player, slotIndex: Int): ItemStack {
        val slot = slots.getOrNull(slotIndex) ?: return ItemStack.EMPTY
        if (!slot.hasItem()) return ItemStack.EMPTY

        val slotStack = slot.item
        val quickMovedStack = slotStack.copy()

        val moved = when (slotIndex) {
            0 -> moveItemStackTo(slotStack, INV_SLOT_START, USE_ROW_SLOT_END, true)
            in INV_SLOT_START until INV_SLOT_END ->
                moveItemStackTo(slotStack, 0, 1, false) ||
                    moveItemStackTo(slotStack, USE_ROW_SLOT_START, USE_ROW_SLOT_END, false)
            in USE_ROW_SLOT_START until USE_ROW_SLOT_END ->
                moveItemStackTo(slotStack, 0, 1, false) ||
                    moveItemStackTo(slotStack, INV_SLOT_START, INV_SLOT_END, false)
            else -> false
        }
        if (!moved) {
            return ItemStack.EMPTY
        }

        if (slotStack.isEmpty) {
            slot.set(ItemStack.EMPTY)
        } else {
            slot.setChanged()
        }
        slot.onTake(player, slotStack)
        return quickMovedStack
    }

    companion object {
        private const val INV_SLOT_START = 1
        private const val INV_SLOT_END = 28
        private const val USE_ROW_SLOT_START = 28
        private const val USE_ROW_SLOT_END = 37
    }
}

class LightningArresterMenu(
    containerId: Int,
    playerInventory: Inventory,
    private val container: Container,
) : SingleSlotContainerMenu(ModMenuTypes.LIGHTNING_ARRESTER.get(), containerId) {

    constructor(containerId: Int, playerInventory: Inventory) :
        this(containerId, playerInventory, SimpleContainer(LightningArresterBlockEntity.CONTAINER_SIZE))

    init {
        checkContainerSize(container, LightningArresterBlockEntity.CONTAINER_SIZE)
        val level = playerInventory.player.level()
        addSlot(
            object : Slot(container, LightningArresterBlockEntity.SLOT_TARGET, 80, 49, Section.CONTAINER) {
                override fun mayPlace(stack: ItemStack): Boolean =
                    LightningArresterBlockEntity.canAcceptStack(level, stack)

                override fun getMaxStackSize(): Int = 1
            },
        )
        addStandardInventorySlots(playerInventory, 8, 84)
    }

    override fun stillValid(player: Player): Boolean =
        container.stillValid(player)
}
