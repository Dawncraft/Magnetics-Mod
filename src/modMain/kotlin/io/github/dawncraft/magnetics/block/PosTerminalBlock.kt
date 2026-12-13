package io.github.dawncraft.magnetics.block

import io.github.dawncraft.magnetics.api.item.MagneticCard
import io.github.dawncraft.magnetics.platform.MagneticsPlatform
import io.github.dawncraft.magnetics.stats.ModStats
import io.github.dawncraft.magnetics.blockentity.PosTerminalBlockEntity
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.resources.ResourceKey
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.Containers
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.entity.player.Player
import net.minecraft.world.inventory.AbstractContainerMenu
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.context.BlockPlaceContext
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.Level
import net.minecraft.world.level.LevelReader
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.EntityBlock
import net.minecraft.world.level.block.HorizontalDirectionalBlock
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.sounds.BlockSoundSets
import net.minecraft.world.level.block.state.BlockBehaviour
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.StateDefinition
import net.minecraft.world.level.material.MapColor
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.shapes.CollisionContext
import net.minecraft.world.phys.shapes.VoxelShape

class PosTerminalBlock(key: ResourceKey<Block>) : HorizontalDirectionalBlock(
    BlockBehaviour.Properties.of()
        .setId(key)
        .mapColor(MapColor.METAL)
        .strength(0.7f)
        .sound(BlockSoundSets.METAL)
        .noOcclusion(),
), EntityBlock {

    init {
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH))
    }

    override fun createBlockStateDefinition(builder: StateDefinition.Builder<Block, BlockState>) {
        builder.add(FACING)
    }

    override fun getStateForPlacement(context: BlockPlaceContext): BlockState =
        defaultBlockState().setValue(FACING, context.horizontalDirection)

    override fun getShape(
        state: BlockState,
        level: BlockGetter,
        pos: BlockPos,
        context: CollisionContext,
    ): VoxelShape {
        val facing = state.getValue(FACING)
        return if (facing == Direction.NORTH || facing == Direction.SOUTH) SHAPE_NORTH_SOUTH else SHAPE_WEST_EAST
    }

    override fun canSurvive(state: BlockState, level: LevelReader, pos: BlockPos): Boolean =
        canSupportCenter(level, pos.below(), Direction.UP)

    override fun newBlockEntity(pos: BlockPos, state: BlockState): BlockEntity =
        PosTerminalBlockEntity(pos, state)

    override fun hasAnalogOutputSignal(state: BlockState): Boolean = true

    override fun getAnalogOutputSignal(
        state: BlockState,
        level: Level,
        pos: BlockPos,
        direction: Direction,
    ): Int = AbstractContainerMenu.getRedstoneSignalFromBlockEntity(level.getBlockEntity(pos))

    override fun affectNeighborsAfterRemoval(
        state: BlockState,
        level: ServerLevel,
        pos: BlockPos,
        movedByPiston: Boolean,
    ) {
        Containers.updateNeighboursAfterDestroy(state, level, pos)
    }

    override fun useItemOn(
        stack: ItemStack,
        state: BlockState,
        level: Level,
        pos: BlockPos,
        player: Player,
        hand: InteractionHand,
        hitResult: BlockHitResult,
    ): InteractionResult {
        if (stack.item is MagneticCard) {
            if (!level.isClientSide) {
                val blockEntity = level.getBlockEntity(pos)
                if (blockEntity is PosTerminalBlockEntity) {
                    blockEntity.onCardSwiped(player, stack)
                    player.awardStat(ModStats.SWIPE_CARD)
                }
            }
            return InteractionResult.SUCCESS
        }
        return InteractionResult.TRY_WITH_EMPTY_HAND
    }

    override fun useWithoutItem(
        state: BlockState,
        level: Level,
        pos: BlockPos,
        player: Player,
        hitResult: BlockHitResult,
    ): InteractionResult {
        if (!level.isClientSide && player is ServerPlayer) {
            val blockEntity = level.getBlockEntity(pos)
            if (blockEntity is PosTerminalBlockEntity) {
                MagneticsPlatform.openBlockMenu(player, blockEntity, pos)
                player.awardStat(ModStats.INTERACT_WITH_POS_TERMINAL)
            }
        }
        return InteractionResult.SUCCESS
    }

    companion object {
        private val SHAPE_NORTH_SOUTH: VoxelShape = box(5.0, 0.0, 2.0, 11.0, 5.0, 14.0)
        private val SHAPE_WEST_EAST: VoxelShape = box(2.0, 0.0, 5.0, 14.0, 5.0, 11.0)
    }
}
