package io.github.dawncraft.magnetics.block;

import javax.annotation.Nullable;

import io.github.dawncraft.magnetics.component.MagnetCardData;
import io.github.dawncraft.magnetics.component.ModDataComponents;
import io.github.dawncraft.magnetics.item.ModItems;
import io.github.dawncraft.magnetics.tileentity.TileEntityMagnetDoor;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.StringUtil;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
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
        super(BlockSetType.IRON, BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(5.0F, 10.0F)
                .sound(SoundType.METAL)
                .noOcclusion()
                .pushReaction(PushReaction.DESTROY));
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state)
    {
        return state.getValue(HALF) == DoubleBlockHalf.LOWER ? new TileEntityMagnetDoor(pos, state) : null;
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighborBlock, BlockPos fromPos, boolean isMoving)
    {
        // Do not auto-open via redstone so magnet card locking cannot be bypassed
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit)
    {
        if (hand != InteractionHand.MAIN_HAND)
        {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (stack.is(ModItems.MAGNET_CARD.get()))
        {
            InteractionResult result = this.handleDoorInteraction(state, level, pos, player, stack);
            return result.consumesAction() ? ItemInteractionResult.sidedSuccess(level.isClientSide) : ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit)
    {
        return this.handleDoorInteraction(state, level, pos, player, player.getMainHandItem());
    }

    private InteractionResult handleDoorInteraction(BlockState state, Level level, BlockPos pos, Player player, ItemStack itemStack)
    {
        if (!level.isClientSide)
        {
            BlockPos lowerPos = state.getValue(HALF) == DoubleBlockHalf.UPPER ? pos.below() : pos;
            BlockState lowerState = level.getBlockState(lowerPos);
            if (lowerState.is(this))
            {
                boolean canUnlock = false;
                BlockEntity blockEntity = level.getBlockEntity(lowerPos);
                if (blockEntity instanceof TileEntityMagnetDoor tileEntityMagnetDoor)
                {
                    String cardUuid = null;
                    if (itemStack.is(ModItems.MAGNET_CARD.get()))
                    {
                        MagnetCardData cardData = itemStack.get(ModDataComponents.CARD_DATA.get());
                        if (cardData != null && cardData.hasUuid())
                        {
                            cardUuid = cardData.uuid();
                        }
                    }

                    if (tileEntityMagnetDoor.isLocked())
                    {
                        if (!StringUtil.isNullOrEmpty(cardUuid))
                        {
                            if (!player.isShiftKeyDown())
                            {
                                canUnlock = cardUuid.equals(tileEntityMagnetDoor.getUUID());
                            }
                            else if (cardUuid.equals(tileEntityMagnetDoor.getUUID()))
                            {
                                tileEntityMagnetDoor.resetUUID();
                                player.displayClientMessage(Component.translatable("container.magnetics.unlock", this.getName()), true);
                                return InteractionResult.CONSUME;
                            }
                        }
                    }
                    else
                    {
                        canUnlock = true;
                        if (!StringUtil.isNullOrEmpty(cardUuid) && player.isShiftKeyDown())
                        {
                            tileEntityMagnetDoor.setUUID(cardUuid);
                            player.displayClientMessage(Component.translatable("container.magnetics.lock", this.getName()), true);
                            return InteractionResult.CONSUME;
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
    public ItemStack getCloneItemStack(BlockState state, HitResult target, LevelReader level, BlockPos pos, Player player)
    {
        ItemStack stack = new ItemStack(this);
        BlockPos lowerPos = state.getValue(HALF) == DoubleBlockHalf.UPPER ? pos.below() : pos;
        if (player != null && player.getAbilities().instabuild)
        {
            BlockEntity blockEntity = level.getBlockEntity(lowerPos);
            if (blockEntity instanceof TileEntityMagnetDoor door && door.isLocked())
            {
                stack.set(ModDataComponents.DOOR_LOCK_UUID.get(), door.getUUID());
            }
        }
        return stack;
    }

    @Override
    protected boolean triggerEvent(BlockState state, Level level, BlockPos pos, int id, int param)
    {
        super.triggerEvent(state, level, pos, id, param);
        BlockEntity blockEntity = level.getBlockEntity(pos);
        return blockEntity != null && blockEntity.triggerEvent(id, param);
    }
}
