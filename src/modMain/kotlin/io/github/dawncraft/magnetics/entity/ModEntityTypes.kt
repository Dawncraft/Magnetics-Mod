package io.github.dawncraft.magnetics.entity

import io.github.dawncraft.magnetics.entity.projectile.MagnetBall
import io.github.dawncraft.magnetics.registry.RegistryEntry
import io.github.dawncraft.magnetics.registry.RegistryGroup
import net.minecraft.core.registries.Registries
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.MobCategory

object ModEntityTypes {
    val ENTITY_TYPES = RegistryGroup(Registries.ENTITY_TYPE)

    val MAGNET_BALL: RegistryEntry<EntityType<*>, EntityType<MagnetBall>> =
        ENTITY_TYPES.register("magnet_ball") { key ->
            EntityType.Builder.of(::MagnetBall, MobCategory.MISC)
                .sized(0.25f, 0.25f)
                .clientTrackingRange(4)
                .updateInterval(10)
                .build(key)
        }
}
