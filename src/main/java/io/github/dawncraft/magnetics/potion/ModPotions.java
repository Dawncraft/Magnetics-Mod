package io.github.dawncraft.magnetics.potion;

import io.github.dawncraft.magnetics.MagneticsMod;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Register mob effects.
 *
 * @author QingChenW
 */
@EventBusSubscriber(modid = MagneticsMod.MODID)
public class ModPotions
{
    public static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(Registries.MOB_EFFECT, MagneticsMod.MODID);

    public static final DeferredHolder<MobEffect, MobEffect> PARALYSIS = EFFECTS.register("paralysis",
            () -> new MagneticsEffect(MobEffectCategory.HARMFUL, 0x3C64C8)
                    .addAttributeModifier(Attributes.MOVEMENT_SPEED,
                            ResourceLocation.fromNamespaceAndPath(MagneticsMod.MODID, "effect.paralysis.speed"),
                            -0.25D, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL)
                    .addAttributeModifier(Attributes.ATTACK_DAMAGE,
                            ResourceLocation.fromNamespaceAndPath(MagneticsMod.MODID, "effect.paralysis.attack_damage"),
                            -3.0D, AttributeModifier.Operation.ADD_VALUE));

    @SubscribeEvent
    public static void onPlayerAttack(AttackEntityEvent event)
    {
        Player player = event.getEntity();
        if (!player.level().isClientSide && player.hasEffect(PARALYSIS))
        {
            if (player.level().getRandom().nextBoolean())
            {
                double xOffset = -Mth.sin(player.getYRot() * 0.017453292F);
                double zOffset = Mth.cos(player.getYRot() * 0.017453292F);
                if (player.level() instanceof ServerLevel serverLevel)
                {
                    serverLevel.sendParticles(ParticleTypes.WITCH,
                            player.getX() + xOffset, player.getY() + player.getBbHeight() * 0.5D, player.getZ() + zOffset,
                            1, xOffset, 0.0D, zOffset, 0.0D);
                }
                event.setCanceled(true);
            }
        }
    }

    private static class MagneticsEffect extends MobEffect
    {
        public MagneticsEffect(MobEffectCategory category, int color)
        {
            super(category, color);
        }
    }
}
