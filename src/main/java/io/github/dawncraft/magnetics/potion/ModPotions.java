package io.github.dawncraft.magnetics.potion;

import io.github.dawncraft.magnetics.MagneticsMod;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * Register mob effects.
 *
 * @author QingChenW
 */
@Mod.EventBusSubscriber(modid = MagneticsMod.MODID)
public class ModPotions
{
    public static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, MagneticsMod.MODID);

    public static final RegistryObject<MobEffect> PARALYSIS = EFFECTS.register("paralysis",
            () -> new MagneticsEffect(MobEffectCategory.HARMFUL, 0x3C64C8)
                    .addAttributeModifier(Attributes.MOVEMENT_SPEED, "D7E4C176-9516-6FB0-1099-1640D8327AC3", -0.25D, AttributeModifier.Operation.MULTIPLY_TOTAL)
                    .addAttributeModifier(Attributes.ATTACK_DAMAGE, "A6FC931F-16EE-4097-98C8-3DF2910073EB", -3.0D, AttributeModifier.Operation.ADDITION));

    @SubscribeEvent
    public static void onPlayerAttack(AttackEntityEvent event)
    {
        Player player = event.getEntity();
        if (!player.level().isClientSide && player.hasEffect(PARALYSIS.get()))
        {
            if (player.level().getRandom().nextBoolean())
            {
                double xOffset = -Mth.sin(player.getYRot() * 0.017453292F);
                double zOffset = Mth.cos(player.getYRot() * 0.017453292F);
                if (player.level() instanceof ServerLevel)
                {
                    ((ServerLevel) player.level()).sendParticles(ParticleTypes.WITCH,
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
