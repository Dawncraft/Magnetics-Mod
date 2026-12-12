package io.github.dawncraft.magnetics.tileentity;

import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Magnet chest's block entity
 *
 * @author QingChenW
 **/
public class TileEntityMagnetChest extends ChestBlockEntity
{
    public TileEntityMagnetChest(BlockPos pos, BlockState state)
    {
        super(ModTileEntities.MAGNET_CHEST.get(), pos, state);
    }

    public static void clientTick(Level level, BlockPos pos, BlockState state, TileEntityMagnetChest blockEntity)
    {
        ChestBlockEntity.lidAnimateTick(level, pos, state, blockEntity);
        blockEntity.pullItemsIn();
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, TileEntityMagnetChest blockEntity)
    {
        blockEntity.pullItemsIn();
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
                entityItem.discard();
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
            else if (ItemStack.isSameItemSameComponents(slotStack, itemStack))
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

    /**
     * Come from Trapcraft(<a>https://github.com/percivalalb/Trapcraft</a>)
     *
     * @author ProPercivalalb
     */
    public void pullItemsIn()
    {
        if (this.level == null)
        {
            return;
        }
        double centreX = this.worldPosition.getX() + 0.5D;
        double centreY = this.worldPosition.getY() + 0.5D;
        double centreZ = this.worldPosition.getZ() + 0.5D;

        AABB area = new AABB(this.worldPosition).inflate(4.0D);
        List<ItemEntity> entities = this.level.getEntitiesOfClass(ItemEntity.class, area,
                item -> item.distanceToSqr(centreX, centreY, centreZ) < 16.0D);

        for (ItemEntity itemEntity : entities)
        {
            double diffX = centreX - itemEntity.getX();
            double diffY = centreY - itemEntity.getY();
            double diffZ = centreZ - itemEntity.getZ();
            double speedMultiplier = 0.05D;
            double horizDist = Math.sqrt(diffX * diffX + diffZ * diffZ);
            if (horizDist < 1.0E-5D)
            {
                continue;
            }
            double angle = Math.asin(Mth.clamp(diffX / horizDist, -1.0D, 1.0D));
            double velX = Math.abs(Mth.sin((float) angle) * speedMultiplier);
            double velZ = Math.abs(Mth.cos((float) angle) * speedMultiplier);
            velX = diffX <= 0.0D ? -velX : velX;
            velZ = diffZ <= 0.0D ? -velZ : velZ;

            Vec3 motion = itemEntity.getDeltaMovement();
            if (Math.abs(motion.x + motion.y + motion.z) >= 0.2D)
            {
                continue;
            }

            double velY = diffY >= 0.7D ? speedMultiplier * 2.0D : motion.y;
            itemEntity.setDeltaMovement(velX, velY, velZ);
        }
    }

    @Override
    protected Component getDefaultName()
    {
        return Component.translatable("container.magnetics.magnet_chest");
    }
}
