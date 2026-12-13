package io.github.dawncraft.magnetics.blockentity

import net.minecraft.core.BlockPos
import net.minecraft.network.chat.Component
import net.minecraft.util.Mth
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.ChestBlock
import net.minecraft.world.level.block.entity.ChestBlockEntity
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.properties.ChestType
import net.minecraft.world.phys.AABB
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt

class MagnetChestBlockEntity(
    pos: BlockPos,
    state: BlockState,
) : ChestBlockEntity(ModBlockEntities.MAGNET_CHEST.get(), pos, state) {

    fun attractNearbyItems() {
        val currentLevel = level ?: return
        val chestType = blockState.getValue(ChestBlock.TYPE)
        var partnerPos: BlockPos? = null
        if (chestType != ChestType.SINGLE) {
            val connectedPos = worldPosition.relative(ChestBlock.getConnectedDirection(blockState))
            if (currentLevel.getBlockEntity(connectedPos) is MagnetChestBlockEntity) {
                if (chestType == ChestType.RIGHT) return
                partnerPos = connectedPos
            }
        }

        val minX = min(worldPosition.x, partnerPos?.x ?: worldPosition.x) + 0.5
        val maxX = max(worldPosition.x, partnerPos?.x ?: worldPosition.x) + 0.5
        val targetY = worldPosition.y + 0.5
        val minZ = min(worldPosition.z, partnerPos?.z ?: worldPosition.z) + 0.5
        val maxZ = max(worldPosition.z, partnerPos?.z ?: worldPosition.z) + 0.5

        val baseBox = if (partnerPos != null) {
            AABB(worldPosition).minmax(AABB(partnerPos))
        } else {
            AABB(worldPosition)
        }
        val nearbyItems = currentLevel.getEntitiesOfClass(ItemEntity::class.java, baseBox.inflate(ATTRACT_RADIUS)) {
            it.isAlive
        }

        for (itemEntity in nearbyItems) {
            val targetX = itemEntity.x.coerceIn(minX, maxX)
            val targetZ = itemEntity.z.coerceIn(minZ, maxZ)
            val dx = targetX - itemEntity.x
            val dy = targetY - itemEntity.y
            val dz = targetZ - itemEntity.z
            val distanceSqr = dx * dx + dy * dy + dz * dz
            if (distanceSqr < MIN_DISTANCE_SQR || distanceSqr >= ATTRACT_RADIUS_SQR) continue

            val distance = sqrt(distanceSqr)
            val pullSpeed = (distance * SPEED_DISTANCE_FACTOR).coerceAtMost(MAX_PULL_SPEED)
            val gravityCompensation = ITEM_GRAVITY * (dy / LIFT_RAMP_HEIGHT).coerceIn(0.0, 1.0)

            val current = itemEntity.deltaMovement
            val nextX = Mth.lerp(VELOCITY_BLEND, current.x, (dx / distance) * pullSpeed)
            val nextY = Mth.lerp(
                VELOCITY_BLEND,
                current.y + gravityCompensation,
                (dy / distance) * pullSpeed + gravityCompensation,
            )
            val nextZ = Mth.lerp(VELOCITY_BLEND, current.z, (dz / distance) * pullSpeed)
            itemEntity.setDeltaMovement(nextX, nextY, nextZ)
        }
    }

    override fun getDefaultName(): Component =
        Component.translatable("container.magnetics.magnet_chest")

    companion object {
        private const val ATTRACT_RADIUS = 4.0
        private const val ATTRACT_RADIUS_SQR = ATTRACT_RADIUS * ATTRACT_RADIUS
        private const val MIN_DISTANCE_SQR = 1.0e-6
        private const val MAX_PULL_SPEED = 0.18
        private const val SPEED_DISTANCE_FACTOR = 0.25
        private const val VELOCITY_BLEND = 0.35
        private const val ITEM_GRAVITY = 0.04
        private const val LIFT_RAMP_HEIGHT = 0.25

        @Suppress("UNUSED_PARAMETER")
        fun clientTick(level: Level, pos: BlockPos, state: BlockState, blockEntity: MagnetChestBlockEntity) {
            lidAnimateTick(level, pos, state, blockEntity)
            blockEntity.attractNearbyItems()
        }

        @Suppress("UNUSED_PARAMETER")
        fun serverTick(level: Level, pos: BlockPos, state: BlockState, blockEntity: MagnetChestBlockEntity) {
            blockEntity.attractNearbyItems()
        }
    }
}
