package io.github.dawncraft.magnetics.stats;

import io.github.dawncraft.magnetics.MagneticsMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.stats.StatFormatter;
import net.minecraft.stats.Stats;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

/**
 * Some stats in the mod
 *
 * @author QingChenW
 */
public class ModStats
{
    public static final DeferredRegister<ResourceLocation> CUSTOM_STATS = DeferredRegister.create(Registries.CUSTOM_STAT, MagneticsMod.MODID);

    public static final ResourceLocation LIGHTNING_ARRESTER_INTERACTION = new ResourceLocation(MagneticsMod.MODID, "lightning_arrester_interaction");
    public static final ResourceLocation POS_TERMINAL_INTERACTION = new ResourceLocation(MagneticsMod.MODID, "pos_terminal_interaction");
    public static final ResourceLocation CARD_SWIPE = new ResourceLocation(MagneticsMod.MODID, "card_swipe");

    public static final RegistryObject<ResourceLocation> LIGHTNING_ARRESTER_INTERACTION_REG = CUSTOM_STATS.register("lightning_arrester_interaction", () -> LIGHTNING_ARRESTER_INTERACTION);
    public static final RegistryObject<ResourceLocation> POS_TERMINAL_INTERACTION_REG = CUSTOM_STATS.register("pos_terminal_interaction", () -> POS_TERMINAL_INTERACTION);
    public static final RegistryObject<ResourceLocation> CARD_SWIPE_REG = CUSTOM_STATS.register("card_swipe", () -> CARD_SWIPE);

    public static void init()
    {
        Stats.CUSTOM.get(LIGHTNING_ARRESTER_INTERACTION, StatFormatter.DEFAULT);
        Stats.CUSTOM.get(POS_TERMINAL_INTERACTION, StatFormatter.DEFAULT);
        Stats.CUSTOM.get(CARD_SWIPE, StatFormatter.DEFAULT);
    }
}
