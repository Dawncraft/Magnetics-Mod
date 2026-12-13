package io.github.dawncraft.magnetics.block

import net.minecraft.resources.ResourceKey
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart
import net.minecraft.world.level.block.BaseRailBlock
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.Mirror
import net.minecraft.world.level.block.Rotation
import net.minecraft.world.level.block.sounds.BlockSoundSets
import net.minecraft.world.level.block.state.BlockBehaviour
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.StateDefinition
import net.minecraft.world.level.block.state.properties.BlockStateProperties
import net.minecraft.world.level.block.state.properties.EnumProperty
import net.minecraft.world.level.block.state.properties.Property
import net.minecraft.world.level.block.state.properties.RailShape

class MagnetRailBlock(key: ResourceKey<Block>) : BaseRailBlock(
    true,
    BlockBehaviour.Properties.of()
        .setId(key)
        .noCollision()
        .strength(0.7f)
        .sound(BlockSoundSets.METAL),
) {
    init {
        registerDefaultState(
            stateDefinition.any()
                .setValue(SHAPE, RailShape.NORTH_SOUTH)
                .setValue(WATERLOGGED, false),
        )
    }

    @Suppress("DEPRECATION", "OVERRIDE_DEPRECATION")
    override fun getShapeProperty(): Property<RailShape> = SHAPE

    override fun createBlockStateDefinition(builder: StateDefinition.Builder<Block, BlockState>) {
        builder.add(SHAPE, WATERLOGGED)
    }

    override fun rotate(state: BlockState, rotation: Rotation): BlockState =
        state.setValue(SHAPE, rotate(state.getValue(SHAPE), rotation))

    override fun mirror(state: BlockState, mirror: Mirror): BlockState =
        state.setValue(SHAPE, mirror(state.getValue(SHAPE), mirror))

    companion object {
        @JvmField
        val SHAPE: EnumProperty<RailShape> = BlockStateProperties.RAIL_SHAPE_STRAIGHT
        const val MAX_SPEED: Double = 0.6

        @JvmStatic
        fun boostMinecart(minecart: AbstractMinecart) {
            val deltaMovement = minecart.deltaMovement
            val speedFactor = if (minecart.isVehicle) 1.25 else 1.66
            minecart.setDeltaMovement(
                deltaMovement.x * speedFactor,
                deltaMovement.y,
                deltaMovement.z * speedFactor,
            )
        }
    }
}
