package io.github.dawncraft.magnetics.block

import io.github.dawncraft.magnetics.blockentity.MagnetChestBlockEntity
import io.github.dawncraft.magnetics.blockentity.ModBlockEntities
import net.minecraft.core.BlockPos
import net.minecraft.resources.ResourceKey
import net.minecraft.sounds.SoundEvents
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.InsideBlockEffectApplier
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.ChestBlock
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.entity.BlockEntityTicker
import net.minecraft.world.level.block.entity.BlockEntityType
import net.minecraft.world.level.block.entity.HopperBlockEntity
import net.minecraft.world.level.block.sounds.BlockSoundSets
import net.minecraft.world.level.block.state.BlockBehaviour
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument
import net.minecraft.world.level.material.MapColor
import java.util.function.Supplier

class MagnetChestBlock(key: ResourceKey<Block>) : ChestBlock(
    Supplier { ModBlockEntities.MAGNET_CHEST.get() },
    SoundEvents.CHEST_OPEN,
    SoundEvents.CHEST_CLOSE,
    BlockBehaviour.Properties.of()
        .setId(key)
        .mapColor(MapColor.WOOD)
        .instrument(NoteBlockInstrument.BASS)
        .strength(2.5f)
        .sound(BlockSoundSets.WOOD)
        .ignitedByLava(),
) {
    override fun newBlockEntity(pos: BlockPos, state: BlockState): BlockEntity =
        MagnetChestBlockEntity(pos, state)

    override fun <T : BlockEntity> getTicker(
        level: Level,
        state: BlockState,
        blockEntityType: BlockEntityType<T>,
    ): BlockEntityTicker<T>? = createTickerHelper(
        blockEntityType,
        ModBlockEntities.MAGNET_CHEST.get(),
        if (level.isClientSide) MagnetChestBlockEntity::clientTick else MagnetChestBlockEntity::serverTick,
    )

    override fun entityInside(
        state: BlockState,
        level: Level,
        pos: BlockPos,
        entity: Entity,
        effectApplier: InsideBlockEffectApplier,
        isPrecise: Boolean,
    ) {
        if (!level.isClientSide && entity.isAlive && entity is ItemEntity) {
            val container = getContainer(this, state, level, pos, true) ?: return
            HopperBlockEntity.addItem(container, entity)
        }
    }
}
