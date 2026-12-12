package io.github.dawncraft.magnetics.stats;

import io.github.dawncraft.magnetics.MagneticsMod;
import net.minecraft.stats.IStatFormatter;
import net.minecraft.stats.Stats;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.registry.Registry;

/**
 * Some stats in the mod
 *
 * @author QingChenW
 */
public class ModStats
{
    public static final ResourceLocation LIGHTNING_ARRESTER_INTERACTION = new ResourceLocation(MagneticsMod.MODID, "lightning_arrester_interaction");
    public static final ResourceLocation POS_TERMINAL_INTERACTION = new ResourceLocation(MagneticsMod.MODID, "pos_terminal_interaction");
    public static final ResourceLocation CARD_SWIPE = new ResourceLocation(MagneticsMod.MODID, "card_swipe");

    public static void init()
    {
        registerStat(LIGHTNING_ARRESTER_INTERACTION);
        registerStat(POS_TERMINAL_INTERACTION);
        registerStat(CARD_SWIPE);
    }

    private static void registerStat(ResourceLocation id)
    {
        Registry.register(Registry.CUSTOM_STAT, id, id);
        Stats.CUSTOM.get(id, IStatFormatter.DEFAULT);
    }
}
