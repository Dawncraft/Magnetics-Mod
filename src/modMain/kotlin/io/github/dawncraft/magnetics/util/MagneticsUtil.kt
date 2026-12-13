package io.github.dawncraft.magnetics.util

import io.github.dawncraft.magnetics.platform.MagneticsPlatform
import io.github.dawncraft.magnetics.potion.ModMobEffects
import net.minecraft.core.BlockPos
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.tags.StructureTags
import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntitySpawnReason
import net.minecraft.world.entity.EntityTypes
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.level.Level
import net.minecraft.world.phys.AABB

object MagneticsUtil {
    fun findNearestMineshaft(level: Level, origin: BlockPos, radius: Int): BlockPos? =
        if (level is ServerLevel) {
            level.findNearestMapStructure(StructureTags.MINESHAFT, origin, radius, false)
        } else {
            null
        }

    fun spawnLightningAt(source: Entity?, level: Level, x: Double, y: Double, z: Double) {
        val serverLevel = level as? ServerLevel ?: return
        val bolt = EntityTypes.LIGHTNING_BOLT.create(serverLevel, EntitySpawnReason.TRIGGERED) ?: return
        bolt.snapTo(x, y, z)
        bolt.setCause(source as? ServerPlayer)
        bolt.setVisualOnly(true)
        serverLevel.addFreshEntity(bolt)

        val strikeArea = AABB(x, y, z, x, y + 6.0, z).inflate(3.0)
        for (target in serverLevel.getEntities(bolt, strikeArea)) {
            if (target !== source && !MagneticsPlatform.onEntityStruckByLightning(target, bolt)) {
                target.thunderHit(serverLevel, bolt)
                if (target is LivingEntity) {
                    target.addEffect(MobEffectInstance(ModMobEffects.paralysisHolder(), 60))
                }
            }
        }
    }
}
