package io.github.dawncraft.magnetics.container;

import io.github.dawncraft.magnetics.tileentity.TileEntityLightningArrester;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.container.Container;
import net.minecraft.inventory.container.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketBuffer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.Direction;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.items.CapabilityItemHandler;
import net.minecraftforge.items.SlotItemHandler;

/**
 * Lightning arrester container
 *
 * @author QingChenW
 */
public class ContainerLightningArrester extends Container
{
    private final TileEntityLightningArrester tileEntityLightningArrester;

    public ContainerLightningArrester(int windowId, PlayerInventory playerInv, PacketBuffer extraData)
    {
        this(windowId, playerInv, playerInv.player.level.getBlockEntity(extraData.readBlockPos()));
    }

    public ContainerLightningArrester(int windowId, PlayerInventory playerInv, TileEntity tileEntity)
    {
        super(ModContainers.LIGHTNING_ARRESTER.get(), windowId);
        this.tileEntityLightningArrester = (TileEntityLightningArrester) tileEntity;
        if (tileEntity != null)
        {
            tileEntity.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, Direction.UP).ifPresent(itemHandler -> {
                this.addSlot(new SlotItemHandler(itemHandler, 0, 80, 49));
            });
        }
        for (int i = 0; i < 3; ++i)
        {
            for (int j = 0; j < 9; ++j)
            {
                this.addSlot(new Slot(playerInv, j + i * 9 + 9, 8 + j * 18, 84 + i * 18));
            }
        }
        for (int i = 0; i < 9; ++i)
        {
            this.addSlot(new Slot(playerInv, i, 8 + i * 18, 142));
        }
    }

    @Override
    public boolean stillValid(PlayerEntity player)
    {
        if (this.tileEntityLightningArrester == null || this.tileEntityLightningArrester.getLevel() == null)
        {
            return false;
        }
        BlockPos pos = this.tileEntityLightningArrester.getBlockPos();
        if (this.tileEntityLightningArrester.getLevel().getBlockEntity(pos) == this.tileEntityLightningArrester)
        {
            return player.distanceToSqr(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D) <= 64.0D;
        }
        return false;
    }

    @Override
    public ItemStack quickMoveStack(PlayerEntity player, int index)
    {
        ItemStack oldItemstack = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);

        if (slot != null && slot.hasItem())
        {
            ItemStack newItemstack = slot.getItem();
            oldItemstack = newItemstack.copy();

            boolean isMerged = false;
            if (index == 0)
            {
                isMerged = this.moveItemStackTo(newItemstack, 1, 37, true);
            }
            else if (index >= 1 && index < 28)
            {
                isMerged = this.moveItemStackTo(newItemstack, 0, 1, false) || this.moveItemStackTo(newItemstack, 28, 37, false);
            }
            else if (index >= 28 && index < 37)
            {
                isMerged = this.moveItemStackTo(newItemstack, 0, 1, false) || this.moveItemStackTo(newItemstack, 1, 28, false);
            }
            if (!isMerged)
            {
                return ItemStack.EMPTY;
            }

            if (newItemstack.isEmpty())
            {
                slot.set(ItemStack.EMPTY);
            }
            else
            {
                slot.setChanged();
            }

            slot.onTake(player, newItemstack);
        }
        return oldItemstack;
    }

    public TileEntityLightningArrester getTileEntityLightningArrester()
    {
        return this.tileEntityLightningArrester;
    }
}
