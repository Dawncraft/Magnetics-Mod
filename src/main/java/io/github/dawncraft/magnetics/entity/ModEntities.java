package io.github.dawncraft.magnetics.entity;

import io.github.dawncraft.magnetics.MagneticsMod;
import io.github.dawncraft.magnetics.entity.projectile.EntityMagnetBall;
import net.minecraft.entity.EntityClassification;
import net.minecraft.entity.EntityType;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Register some entities.
 *
 * @author QingChenW
 */
public class ModEntities
{
    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITIES, MagneticsMod.MODID);

    public static final RegistryObject<EntityType<EntityMagnetBall>> MAGNET_BALL = ENTITIES.register("magnet_ball",
            () -> EntityType.Builder.<EntityMagnetBall>of(EntityMagnetBall::new, EntityClassification.MISC)
                    .sized(0.25F, 0.25F)
                    .clientTrackingRange(4)
                    .updateInterval(10)
                    .build(new ResourceLocation(MagneticsMod.MODID, "magnet_ball").toString()));
}
