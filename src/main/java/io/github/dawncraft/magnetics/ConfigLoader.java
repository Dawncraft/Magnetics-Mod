package io.github.dawncraft.magnetics;

import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * Mod configuration using ModConfigSpec.
 *
 * @author QingChenW
 */
public class ConfigLoader
{
    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.BooleanValue USE_SEPARATE_CREATIVE_TAB;
    public static final ModConfigSpec.IntValue LIGHTNING_STRIKE_ENERGY;

    static
    {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();

        builder.push("general");
        USE_SEPARATE_CREATIVE_TAB = builder
                .comment("Whether use separate creative tab for mod items or not.")
                .translation("config." + MagneticsMod.MODID + ".useSeparateCreativeTab")
                .define("useSeparateCreativeTab", true);
        LIGHTNING_STRIKE_ENERGY = builder
                .comment("Amount of Forge Energy (FE) charged into an energy-capable item per lightning strike in a Lightning Arrester.")
                .translation("config." + MagneticsMod.MODID + ".lightningStrikeEnergy")
                .defineInRange("lightningStrikeEnergy", 400000, 0, Integer.MAX_VALUE);
        builder.pop();

        SPEC = builder.build();
    }

    public static boolean useSeparateCreativeTab()
    {
        return SPEC.isLoaded() ? USE_SEPARATE_CREATIVE_TAB.get() : true;
    }

    public static int lightningStrikeEnergy()
    {
        return SPEC.isLoaded() ? LIGHTNING_STRIKE_ENERGY.get() : 400000;
    }
}
