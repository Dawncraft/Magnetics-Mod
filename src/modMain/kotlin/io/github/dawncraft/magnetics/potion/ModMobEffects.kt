package io.github.dawncraft.magnetics.potion

import io.github.dawncraft.magnetics.MagneticsMod
import io.github.dawncraft.magnetics.registry.RegistryEntry
import io.github.dawncraft.magnetics.registry.RegistryGroup
import net.minecraft.core.Holder
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.core.registries.Registries
import net.minecraft.server.level.ServerLevel
import net.minecraft.util.Mth
import net.minecraft.world.effect.MobEffect
import net.minecraft.world.effect.MobEffectCategory
import net.minecraft.world.entity.ai.attributes.AttributeModifier
import net.minecraft.world.entity.ai.attributes.Attributes
import net.minecraft.world.entity.player.Player

object ModMobEffects {
    val MOB_EFFECTS = RegistryGroup(Registries.MOB_EFFECT)

    val PARALYSIS: RegistryEntry<MobEffect, MobEffect> =
        MOB_EFFECTS.register("paralysis") {
            ParalysisMobEffect(MobEffectCategory.HARMFUL, 0x3C64C8)
                .addAttributeModifier(
                    Attributes.MOVEMENT_SPEED,
                    MagneticsMod.id("effect.paralysis.speed"),
                    -0.25,
                    AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL,
                )
                .addAttributeModifier(
                    Attributes.ATTACK_DAMAGE,
                    MagneticsMod.id("effect.paralysis.attack_damage"),
                    -3.0,
                    AttributeModifier.Operation.ADD_VALUE,
                )
        }

    fun paralysisHolder(): Holder<MobEffect> =
        MOB_EFFECTS.holder(BuiltInRegistries.MOB_EFFECT, PARALYSIS)

    fun shouldPreventAttack(player: Player): Boolean {
        val level = player.level()
        if (!level.isClientSide && player.hasEffect(paralysisHolder())) {
            if (level.random.nextBoolean()) {
                val yawRadians = (player.yRot * Mth.DEG_TO_RAD).toDouble()
                val offsetX = -Mth.sin(yawRadians).toDouble()
                val offsetZ = Mth.cos(yawRadians).toDouble()
                if (level is ServerLevel) {
                    level.sendParticles(
                        ParticleTypes.WITCH,
                        player.x + offsetX,
                        player.y + player.bbHeight * 0.5,
                        player.z + offsetZ,
                        1,
                        offsetX,
                        0.0,
                        offsetZ,
                        0.0,
                    )
                }
                return true
            }
        }
        return false
    }

    private class ParalysisMobEffect(category: MobEffectCategory, color: Int) : MobEffect(category, color)
}
