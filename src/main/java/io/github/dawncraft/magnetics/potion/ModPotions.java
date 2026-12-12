package io.github.dawncraft.magnetics.potion;

import io.github.dawncraft.magnetics.MagneticsMod;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.potion.Effect;
import net.minecraft.potion.EffectType;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Register mob effects.
 *
 * @author QingChenW
 */
@Mod.EventBusSubscriber(modid = MagneticsMod.MODID)
public class ModPotions
{
    public static final DeferredRegister<Effect> EFFECTS = DeferredRegister.create(ForgeRegistries.POTIONS, MagneticsMod.MODID);

    public static final RegistryObject<Effect> PARALYSIS = EFFECTS.register("paralysis",
            () -> new MagneticsEffect(EffectType.HARMFUL, 0x3C64C8)
                    .addAttributeModifier(Attributes.MOVEMENT_SPEED, "D7E4C176-9516-6FB0-1099-1640D8327AC3", -0.25D, AttributeModifier.Operation.MULTIPLY_TOTAL)
                    .addAttributeModifier(Attributes.ATTACK_DAMAGE, "A6FC931F-16EE-4097-98C8-3DF2910073EB", -3.0D, AttributeModifier.Operation.ADDITION));

    @SubscribeEvent
    public static void onPlayerAttack(AttackEntityEvent event)
    {
        PlayerEntity player = event.getPlayer();
        if (!player.level.isClientSide && player.hasEffect(PARALYSIS.get()))
        {
            if (player.level.random.nextBoolean())
            {
                double xOffset = -MathHelper.sin(player.yRot * 0.017453292F);
                double zOffset = MathHelper.cos(player.yRot * 0.017453292F);
                if (player.level instanceof ServerWorld)
                {
                    ((ServerWorld) player.level).sendParticles(ParticleTypes.WITCH,
                            player.getX() + xOffset, player.getY() + player.getBbHeight() * 0.5D, player.getZ() + zOffset,
                            1, xOffset, 0.0D, zOffset, 0.0D);
                }
                event.setCanceled(true);
            }
        }
    }

    private static class MagneticsEffect extends Effect
    {
        public MagneticsEffect(EffectType type, int color)
        {
            super(type, color);
        }
    }
}
