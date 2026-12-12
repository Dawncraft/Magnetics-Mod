package io.github.dawncraft.magnetics.entity;

import io.github.dawncraft.magnetics.MagneticsMod;
import io.github.dawncraft.magnetics.entity.projectile.EntityMagnetBall;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Register some entities.
 *
 * @author QingChenW
 */
public class ModEntities
{
    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(Registries.ENTITY_TYPE, MagneticsMod.MODID);

    public static final DeferredHolder<EntityType<?>, EntityType<EntityMagnetBall>> MAGNET_BALL = ENTITIES.register("magnet_ball",
            () -> EntityType.Builder.<EntityMagnetBall>of(EntityMagnetBall::new, MobCategory.MISC)
                    .sized(0.25F, 0.25F)
                    .clientTrackingRange(4)
                    .updateInterval(10)
                    .build(ResourceLocation.fromNamespaceAndPath(MagneticsMod.MODID, "magnet_ball").toString()));
}
