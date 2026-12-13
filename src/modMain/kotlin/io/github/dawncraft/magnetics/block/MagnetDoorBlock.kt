package io.github.dawncraft.magnetics.block

import io.github.dawncraft.magnetics.component.ModDataComponents
import io.github.dawncraft.magnetics.item.ModItems
import io.github.dawncraft.magnetics.blockentity.MagnetDoorBlockEntity
import net.minecraft.core.BlockPos
import net.minecraft.network.chat.Component
import net.minecraft.resources.ResourceKey
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.minecraft.world.level.LevelReader
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.DoorBlock
import net.minecraft.world.level.block.EntityBlock
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.sounds.BlockSoundSets
import net.minecraft.world.level.block.state.BlockBehaviour
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.properties.BlockSetType
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf
import net.minecraft.world.level.material.MapColor
import net.minecraft.world.level.material.PushReaction
import net.minecraft.world.level.redstone.Orientation
import net.minecraft.world.phys.BlockHitResult

class MagnetDoorBlock(key: ResourceKey<Block>) : DoorBlock(
    BlockSetType.IRON,
    BlockBehaviour.Properties.of()
        .setId(key)
        .mapColor(MapColor.METAL)
        .requiresCorrectToolForDrops()
        .strength(5.0f, 10.0f)
        .sound(BlockSoundSets.METAL)
        .noOcclusion()
        .pushReaction(PushReaction.POPPED),
), EntityBlock {

    override fun newBlockEntity(pos: BlockPos, state: BlockState): BlockEntity? =
        if (state.getValue(HALF) == DoubleBlockHalf.LOWER) MagnetDoorBlockEntity(pos, state) else null

    override fun neighborChanged(
        state: BlockState,
        level: Level,
        pos: BlockPos,
        neighborBlock: Block,
        orientation: Orientation?,
        movedByPiston: Boolean,
    ) {
        // Ignore redstone power so card lock cannot be bypassed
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
        if (hand != InteractionHand.MAIN_HAND) {
            return InteractionResult.TRY_WITH_EMPTY_HAND
        }
        if (stack.`is`(ModItems.MAGNET_CARD.get())) {
            val result = tryInteractWithDoor(state, level, pos, player, stack)
            return if (result.consumesAction()) InteractionResult.SUCCESS else InteractionResult.TRY_WITH_EMPTY_HAND
        }
        return InteractionResult.TRY_WITH_EMPTY_HAND
    }

    override fun useWithoutItem(
        state: BlockState,
        level: Level,
        pos: BlockPos,
        player: Player,
        hitResult: BlockHitResult,
    ): InteractionResult = tryInteractWithDoor(state, level, pos, player, player.mainHandItem)

    internal fun tryInteractWithDoor(
        state: BlockState,
        level: Level,
        pos: BlockPos,
        player: Player,
        heldStack: ItemStack,
    ): InteractionResult {
        if (!level.isClientSide) {
            val lowerPos = if (state.getValue(HALF) == DoubleBlockHalf.UPPER) pos.below() else pos
            val lowerState = level.getBlockState(lowerPos)
            if (lowerState.`is`(this)) {
                var canToggleOpen = false
                val blockEntity = level.getBlockEntity(lowerPos)
                if (blockEntity is MagnetDoorBlockEntity) {
                    val cardUuid = if (heldStack.`is`(ModItems.MAGNET_CARD.get())) {
                        heldStack.get(ModDataComponents.CARD_DATA.get())?.uuid?.takeIf { it.isNotEmpty() }
                    } else {
                        null
                    }

                    if (blockEntity.isLocked) {
                        if (!cardUuid.isNullOrEmpty()) {
                            if (!player.isShiftKeyDown) {
                                canToggleOpen = cardUuid == blockEntity.lockUuid
                            } else if (cardUuid == blockEntity.lockUuid) {
                                blockEntity.clearLockUuid()
                                player.sendOverlayMessage(Component.translatable("container.magnetics.unlock", name))
                                return InteractionResult.CONSUME
                            }
                        }
                    } else {
                        canToggleOpen = true
                        if (!cardUuid.isNullOrEmpty() && player.isShiftKeyDown) {
                            blockEntity.lockUuid = cardUuid
                            player.sendOverlayMessage(Component.translatable("container.magnetics.lock", name))
                            return InteractionResult.CONSUME
                        }
                    }
                }

                if (canToggleOpen) {
                    setOpen(null, level, lowerState, lowerPos, !lowerState.getValue(OPEN))
                    return InteractionResult.CONSUME
                }

                player.sendOverlayMessage(Component.translatable("container.magnetics.isLocked", name))
                return InteractionResult.CONSUME
            }
        }
        return InteractionResult.SUCCESS
    }

    @Suppress("OVERRIDE_DEPRECATION")
    override fun getCloneItemStack(
        level: LevelReader,
        pos: BlockPos,
        state: BlockState,
        includeData: Boolean,
    ): ItemStack {
        val stack = ItemStack(this)
        if (includeData) {
            val lowerPos = if (state.getValue(HALF) == DoubleBlockHalf.UPPER) pos.below() else pos
            val blockEntity = level.getBlockEntity(lowerPos)
            if (blockEntity is MagnetDoorBlockEntity && blockEntity.isLocked) {
                blockEntity.lockUuid?.let { stack.set(ModDataComponents.DOOR_LOCK_UUID.get(), it) }
            }
        }
        return stack
    }
}
