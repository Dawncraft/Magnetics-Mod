package io.github.dawncraft.magnetics.block;

import javax.annotation.Nullable;

import io.github.dawncraft.magnetics.api.item.IItemCard;
import io.github.dawncraft.magnetics.stats.ModStats;
import io.github.dawncraft.magnetics.tileentity.TileEntityPosTerminal;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.HorizontalBlock;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.inventory.InventoryHelper;
import net.minecraft.item.BlockItemUseContext;
import net.minecraft.item.ItemStack;
import net.minecraft.state.StateContainer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.Direction;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.math.shapes.ISelectionContext;
import net.minecraft.util.math.shapes.VoxelShape;
import net.minecraft.world.IBlockReader;
import net.minecraft.world.IWorldReader;
import net.minecraft.world.World;
import net.minecraftforge.fml.network.NetworkHooks;
import net.minecraftforge.items.CapabilityItemHandler;
import net.minecraftforge.items.ItemHandlerHelper;

/**
 * POS Terminal
 *
 * @author QingChenW
 */
public class BlockPosTerminal extends HorizontalBlock
{
    protected static final VoxelShape SHAPE_NS = Block.box(5.0D, 0.0D, 2.0D, 11.0D, 5.0D, 14.0D);
    protected static final VoxelShape SHAPE_WE = Block.box(2.0D, 0.0D, 5.0D, 14.0D, 5.0D, 11.0D);

    public BlockPosTerminal()
    {
        super(AbstractBlock.Properties.of(Material.METAL)
                .strength(0.7F)
                .sound(SoundType.METAL)
                .noOcclusion());
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateContainer.Builder<Block, BlockState> builder)
    {
        builder.add(FACING);
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockItemUseContext context)
    {
        return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection());
    }

    @Override
    public VoxelShape getShape(BlockState state, IBlockReader worldIn, BlockPos pos, ISelectionContext context)
    {
        Direction facing = state.getValue(FACING);
        if (facing == Direction.NORTH || facing == Direction.SOUTH)
        {
            return SHAPE_NS;
        }
        return SHAPE_WE;
    }

    @Override
    public boolean canSurvive(BlockState state, IWorldReader world, BlockPos pos)
    {
        return Block.canSupportCenter(world, pos.below(), Direction.UP);
    }

    @Override
    public boolean hasTileEntity(BlockState state)
    {
        return true;
    }

    @Nullable
    @Override
    public TileEntity createTileEntity(BlockState state, IBlockReader world)
    {
        return new TileEntityPosTerminal();
    }

    @Override
    public boolean hasAnalogOutputSignal(BlockState state)
    {
        return true;
    }

    @Override
    public int getAnalogOutputSignal(BlockState blockState, World world, BlockPos pos)
    {
        TileEntity tileEntity = world.getBlockEntity(pos);
        if (tileEntity != null)
        {
            return tileEntity.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, null)
                    .map(ItemHandlerHelper::calcRedstoneFromInventory)
                    .orElse(0);
        }
        return 0;
    }

    @Override
    public ActionResultType use(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockRayTraceResult hit)
    {
        if (!world.isClientSide && player instanceof ServerPlayerEntity)
        {
            TileEntity tileEntity = world.getBlockEntity(pos);
            if (tileEntity instanceof TileEntityPosTerminal)
            {
                TileEntityPosTerminal tileEntityPosTerminal = (TileEntityPosTerminal) tileEntity;
                ItemStack stack = player.getItemInHand(hand);
                if (stack.getItem() instanceof IItemCard)
                {
                    tileEntityPosTerminal.onCardSwiped(player, stack);
                    player.awardStat(ModStats.CARD_SWIPE);
                }
                else
                {
                    NetworkHooks.openGui((ServerPlayerEntity) player, tileEntityPosTerminal, pos);
                    player.awardStat(ModStats.POS_TERMINAL_INTERACTION);
                }
            }
        }
        return ActionResultType.sidedSuccess(world.isClientSide);
    }

    @Override
    public void onRemove(BlockState state, World world, BlockPos pos, BlockState newState, boolean isMoving)
    {
        if (!state.is(newState.getBlock()))
        {
            TileEntity tileEntity = world.getBlockEntity(pos);
            if (tileEntity != null)
            {
                tileEntity.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, null).ifPresent(itemHandler -> {
                    for (int i = 0; i < itemHandler.getSlots(); ++i)
                    {
                        ItemStack itemStack = itemHandler.getStackInSlot(i);
                        if (!itemStack.isEmpty())
                        {
                            InventoryHelper.dropItemStack(world, pos.getX(), pos.getY(), pos.getZ(), itemStack);
                        }
                    }
                    world.updateNeighbourForOutputSignal(pos, this);
                });
            }
            super.onRemove(state, world, pos, newState, isMoving);
        }
    }
}
