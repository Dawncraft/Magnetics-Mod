package io.github.dawncraft.magnetics.tileentity;

import java.util.List;

import net.minecraft.entity.item.ItemEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.ChestTileEntity;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TranslationTextComponent;

/**
 * Magnet chest's tile entity
 *
 * @author QingChenW
 **/
public class TileEntityMagnetChest extends ChestTileEntity
{
    public TileEntityMagnetChest()
    {
        super(ModTileEntities.MAGNET_CHEST.get());
    }

    public boolean insertStackFromEntity(ItemEntity entityItem)
    {
        if (entityItem == null || !entityItem.isAlive())
        {
            return false;
        }
        else
        {
            ItemStack itemStack = entityItem.getItem().copy();
            ItemStack newItemStack = this.insertStack(itemStack);

            if (newItemStack.isEmpty())
            {
                entityItem.remove();
                return true;
            }

            entityItem.setItem(newItemStack);
            return false;
        }
    }

    public ItemStack insertStack(ItemStack itemStack)
    {
        int size = this.getContainerSize();

        for (int k = 0; k < size && !itemStack.isEmpty(); ++k)
        {
            itemStack = this.tryInsertStackToSlot(itemStack, k);
        }

        if (itemStack.isEmpty())
        {
            itemStack = ItemStack.EMPTY;
        }

        return itemStack;
    }

    public ItemStack tryInsertStackToSlot(ItemStack itemStack, int slot)
    {
        ItemStack slotStack = this.getItem(slot);

        if (this.canPlaceItem(slot, itemStack))
        {
            boolean changed = false;

            if (slotStack.isEmpty())
            {
                int max = Math.min(itemStack.getMaxStackSize(), this.getMaxStackSize());
                if (itemStack.getCount() <= max)
                {
                    this.setItem(slot, itemStack);
                    itemStack = ItemStack.EMPTY;
                }
                else
                {
                    this.setItem(slot, itemStack.split(max));
                }
                changed = true;
            }
            else if (ItemStack.isSame(slotStack, itemStack) && ItemStack.tagMatches(slotStack, itemStack))
            {
                int max = Math.min(itemStack.getMaxStackSize(), this.getMaxStackSize());
                if (slotStack.getCount() < max)
                {
                    int transfer = Math.min(itemStack.getCount(), max - slotStack.getCount());
                    itemStack.shrink(transfer);
                    slotStack.grow(transfer);
                    changed = transfer > 0;
                }
            }

            if (changed)
            {
                this.setChanged();
            }
        }
        return itemStack;
    }

    @Override
    public void tick()
    {
        super.tick();
        if (this.level != null)
        {
            this.pullItemsIn();
        }
    }

    /**
     * Come from Trapcraft(<a>https://github.com/percivalalb/Trapcraft</a>)
     *
     * @author ProPercivalalb
     */
    public void pullItemsIn()
    {
        double centreX = this.worldPosition.getX() + 0.5D;
        double centreY = this.worldPosition.getY() + 0.5D;
        double centreZ = this.worldPosition.getZ() + 0.5D;

        AxisAlignedBB area = new AxisAlignedBB(this.worldPosition).inflate(4.0D);
        List<ItemEntity> entities = this.level.getEntitiesOfClass(ItemEntity.class, area,
                item -> item.distanceToSqr(centreX, centreY, centreZ) < 16.0D);

        for (ItemEntity itemEntity : entities)
        {
            double diffX = centreX - itemEntity.getX();
            double diffY = centreY - itemEntity.getY();
            double diffZ = centreZ - itemEntity.getZ();
            double speedMultiplier = 0.05D;
            double horizDist = MathHelper.sqrt(diffX * diffX + diffZ * diffZ);
            if (horizDist < 1.0E-5D)
            {
                continue;
            }
            double angle = Math.asin(MathHelper.clamp(diffX / horizDist, -1.0D, 1.0D));
            double velX = Math.abs(MathHelper.sin((float) angle) * speedMultiplier);
            double velZ = Math.abs(MathHelper.cos((float) angle) * speedMultiplier);
            velX = diffX <= 0.0D ? -velX : velX;
            velZ = diffZ <= 0.0D ? -velZ : velZ;

            Vector3d motion = itemEntity.getDeltaMovement();
            if (MathHelper.abs((float) (motion.x + motion.y + motion.z)) >= 0.2D)
            {
                continue;
            }

            double velY = diffY >= 0.7D ? speedMultiplier * 2.0D : motion.y;
            itemEntity.setDeltaMovement(velX, velY, velZ);
        }
    }

    @Override
    protected ITextComponent getDefaultName()
    {
        return new TranslationTextComponent("container.magnetics.magnet_chest");
    }
}
