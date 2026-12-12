package io.github.dawncraft.magnetics.block;

import javax.annotation.Nullable;

import io.github.dawncraft.magnetics.item.ModItems;
import io.github.dawncraft.magnetics.tileentity.TileEntityMagnetDoor;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.StringUtil;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

/**
 * Magnet door
 *
 * @author QingChenW
 */
public class BlockMagnetDoor extends DoorBlock implements EntityBlock
{
    public BlockMagnetDoor()
    {
        super(BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(5.0F, 10.0F)
                .sound(SoundType.METAL)
                .noOcclusion()
                .pushReaction(PushReaction.DESTROY),
                BlockSetType.IRON);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state)
    {
        return state.getValue(HALF) == DoubleBlockHalf.LOWER ? new TileEntityMagnetDoor(pos, state) : null;
    }

    @Override
    public void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighborBlock, BlockPos fromPos, boolean isMoving)
    {
        // Do not auto-open via redstone so magnet card locking cannot be bypassed
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit)
    {
        if (hand != InteractionHand.MAIN_HAND)
        {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide)
        {
            BlockPos lowerPos = state.getValue(HALF) == DoubleBlockHalf.UPPER ? pos.below() : pos;
            BlockState lowerState = level.getBlockState(lowerPos);
            if (lowerState.is(this))
            {
                boolean canUnlock = false;
                BlockEntity blockEntity = level.getBlockEntity(lowerPos);
                if (blockEntity instanceof TileEntityMagnetDoor)
                {
                    TileEntityMagnetDoor tileEntityMagnetDoor = (TileEntityMagnetDoor) blockEntity;
                    if (tileEntityMagnetDoor.isLocked())
                    {
                        ItemStack itemStack = player.getItemInHand(hand);
                        if (itemStack.getItem() == ModItems.MAGNET_CARD.get() && itemStack.hasTag())
                        {
                            CompoundTag nbt = itemStack.getTag();
                            String uuid = nbt.getString("UUID");
                            if (!StringUtil.isNullOrEmpty(uuid))
                            {
                                if (!player.isShiftKeyDown())
                                {
                                    canUnlock = uuid.equals(tileEntityMagnetDoor.getUUID());
                                }
                                else if (uuid.equals(tileEntityMagnetDoor.getUUID()))
                                {
                                    tileEntityMagnetDoor.resetUUID();
                                    player.displayClientMessage(Component.translatable("container.magnetics.unlock", this.getName()), true);
                                    return InteractionResult.CONSUME;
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
                            CompoundTag nbt = itemStack.getTag();
                            String uuid = nbt.getString("UUID");
                            if (!StringUtil.isNullOrEmpty(uuid))
                            {
                                if (player.isShiftKeyDown())
                                {
                                    tileEntityMagnetDoor.setUUID(uuid);
                                    player.displayClientMessage(Component.translatable("container.magnetics.lock", this.getName()), true);
                                    return InteractionResult.CONSUME;
                                }
                            }
                        }
                    }
                }
                if (canUnlock)
                {
                    lowerState = lowerState.cycle(OPEN);
                    boolean isOpen = lowerState.getValue(OPEN);
                    level.setBlock(lowerPos, lowerState, 10);
                    level.playSound(null, lowerPos, isOpen ? this.type().doorOpen() : this.type().doorClose(), SoundSource.BLOCKS, 1.0F, level.getRandom().nextFloat() * 0.1F + 0.9F);
                    level.gameEvent(player, isOpen ? GameEvent.BLOCK_OPEN : GameEvent.BLOCK_CLOSE, lowerPos);
                    return InteractionResult.CONSUME;
                }
                player.displayClientMessage(Component.translatable("container.magnetics.isLocked", this.getName()), true);
                return InteractionResult.CONSUME;
            }
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public ItemStack getCloneItemStack(BlockState state, HitResult target, BlockGetter level, BlockPos pos, Player player)
    {
        ItemStack stack = new ItemStack(this);
        BlockPos lowerPos = state.getValue(HALF) == DoubleBlockHalf.UPPER ? pos.below() : pos;
        if (player != null && player.getAbilities().instabuild)
        {
            BlockEntity blockEntity = level.getBlockEntity(lowerPos);
            if (blockEntity instanceof TileEntityMagnetDoor)
            {
                TileEntityMagnetDoor door = (TileEntityMagnetDoor) blockEntity;
                if (door.isLocked())
                {
                    stack.getOrCreateTag().putString("UUID", door.getUUID());
                }
            }
        }
        return stack;
    }

    @Override
    public boolean triggerEvent(BlockState state, Level level, BlockPos pos, int id, int param)
    {
        super.triggerEvent(state, level, pos, id, param);
        BlockEntity blockEntity = level.getBlockEntity(pos);
        return blockEntity != null && blockEntity.triggerEvent(id, param);
    }
}
