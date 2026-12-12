package io.github.dawncraft.magnetics.block;

import javax.annotation.Nullable;

import io.github.dawncraft.magnetics.item.ModItems;
import io.github.dawncraft.magnetics.tileentity.TileEntityMagnetDoor;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.material.MaterialColor;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.state.properties.DoubleBlockHalf;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.Hand;
import net.minecraft.util.StringUtils;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.IBlockReader;
import net.minecraft.world.World;
import net.minecraftforge.common.ToolType;

/**
 * Magnet door
 *
 * @author QingChenW
 */
public class BlockMagnetDoor extends DoorBlock
{
    public BlockMagnetDoor()
    {
        super(AbstractBlock.Properties.of(Material.METAL, MaterialColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(5.0F, 10.0F)
                .sound(SoundType.METAL)
                .harvestTool(ToolType.PICKAXE)
                .harvestLevel(1)
                .noOcclusion());
    }

    @Override
    public boolean hasTileEntity(BlockState state)
    {
        return state.getValue(HALF) == DoubleBlockHalf.LOWER;
    }

    @Nullable
    @Override
    public TileEntity createTileEntity(BlockState state, IBlockReader world)
    {
        return state.getValue(HALF) == DoubleBlockHalf.LOWER ? new TileEntityMagnetDoor() : null;
    }

    @Override
    public void neighborChanged(BlockState state, World world, BlockPos pos, Block neighborBlock, BlockPos fromPos, boolean isMoving)
    {
        // Do not auto-open via redstone so magnet card locking cannot be bypassed
    }

    @Override
    public ActionResultType use(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockRayTraceResult hit)
    {
        if (hand != Hand.MAIN_HAND)
        {
            return ActionResultType.PASS;
        }
        if (!world.isClientSide)
        {
            BlockPos lowerPos = state.getValue(HALF) == DoubleBlockHalf.UPPER ? pos.below() : pos;
            BlockState lowerState = world.getBlockState(lowerPos);
            if (lowerState.is(this))
            {
                boolean canUnlock = false;
                TileEntity tileEntity = world.getBlockEntity(lowerPos);
                if (tileEntity instanceof TileEntityMagnetDoor)
                {
                    TileEntityMagnetDoor tileEntityMagnetDoor = (TileEntityMagnetDoor) tileEntity;
                    if (tileEntityMagnetDoor.isLocked())
                    {
                        ItemStack itemStack = player.getItemInHand(hand);
                        if (itemStack.getItem() == ModItems.MAGNET_CARD.get() && itemStack.hasTag())
                        {
                            CompoundNBT nbt = itemStack.getTag();
                            String uuid = nbt.getString("UUID");
                            if (!StringUtils.isNullOrEmpty(uuid))
                            {
                                if (!player.isShiftKeyDown())
                                {
                                    canUnlock = uuid.equals(tileEntityMagnetDoor.getUUID());
                                }
                                else if (uuid.equals(tileEntityMagnetDoor.getUUID()))
                                {
                                    tileEntityMagnetDoor.resetUUID();
                                    player.displayClientMessage(new TranslationTextComponent("container.magnetics.unlock", this.getName()), true);
                                    return ActionResultType.CONSUME;
                                }
                            }
                        }
                    }
                    else
                    {
                        canUnlock = true;
                        ItemStack itemStack = player.getItemInHand(hand);
                        if (itemStack.getItem() == ModItems.MAGNET_CARD.get() && itemStack.hasTag())
                        {
                            CompoundNBT nbt = itemStack.getTag();
                            String uuid = nbt.getString("UUID");
                            if (!StringUtils.isNullOrEmpty(uuid))
                            {
                                if (player.isShiftKeyDown())
                                {
                                    tileEntityMagnetDoor.setUUID(uuid);
                                    player.displayClientMessage(new TranslationTextComponent("container.magnetics.lock", this.getName()), true);
                                    return ActionResultType.CONSUME;
                                }
                            }
                        }
                    }
                }
                if (canUnlock)
                {
                    lowerState = lowerState.cycle(OPEN);
                    world.setBlock(lowerPos, lowerState, 10);
                    world.levelEvent(null, lowerState.getValue(OPEN) ? 1005 : 1011, lowerPos, 0);
                    return ActionResultType.CONSUME;
                }
                player.displayClientMessage(new TranslationTextComponent("container.magnetics.isLocked", this.getName()), true);
                return ActionResultType.CONSUME;
            }
        }
        return ActionResultType.SUCCESS;
    }

    @Override
    public ItemStack getPickBlock(BlockState state, RayTraceResult target, IBlockReader world, BlockPos pos, PlayerEntity player)
    {
        ItemStack stack = new ItemStack(this);
        BlockPos lowerPos = state.getValue(HALF) == DoubleBlockHalf.UPPER ? pos.below() : pos;
        if (player != null && player.abilities.instabuild)
        {
            TileEntity tileEntity = world.getBlockEntity(lowerPos);
            if (tileEntity instanceof TileEntityMagnetDoor)
            {
                TileEntityMagnetDoor door = (TileEntityMagnetDoor) tileEntity;
                if (door.isLocked())
                {
                    stack.getOrCreateTag().putString("UUID", door.getUUID());
                }
            }
        }
        return stack;
    }

    @Override
    public boolean triggerEvent(BlockState state, World world, BlockPos pos, int id, int param)
    {
        super.triggerEvent(state, world, pos, id, param);
        TileEntity tileEntity = world.getBlockEntity(pos);
        return tileEntity != null && tileEntity.triggerEvent(id, param);
    }
}
