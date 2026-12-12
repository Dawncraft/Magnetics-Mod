package io.github.dawncraft.magnetics.world.gen.feature;

import io.github.dawncraft.magnetics.MagneticsMod;
import io.github.dawncraft.magnetics.block.ModBlocks;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.registry.Registry;
import net.minecraft.util.registry.WorldGenRegistries;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.gen.GenerationStage;
import net.minecraft.world.gen.feature.ConfiguredFeature;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.OreFeatureConfig;
import net.minecraftforge.event.world.BiomeLoadingEvent;

/**
 * Register some ore generators.
 *
 * @author QingChenW
 */
public class ModWorldGenerators
{
    public static ConfiguredFeature<?, ?> MAGNET_ORE_FEATURE;

    public static void init()
    {
        MAGNET_ORE_FEATURE = Registry.register(
                WorldGenRegistries.CONFIGURED_FEATURE,
                new ResourceLocation(MagneticsMod.MODID, "magnet_ore"),
                Feature.ORE.configured(new OreFeatureConfig(
                        OreFeatureConfig.FillerBlockType.NATURAL_STONE,
                        ModBlocks.MAGNET_ORE.get().defaultBlockState(),
                        6))
                        .range(63)
                        .squared()
                        .count(8)
        );
    }

    public static void onBiomeLoading(BiomeLoadingEvent event)
    {
        if (MAGNET_ORE_FEATURE == null)
        {
            return;
        }
        Biome.Category category = event.getCategory();
        if (category != Biome.Category.NETHER && category != Biome.Category.THEEND)
        {
            event.getGeneration().addFeature(GenerationStage.Decoration.UNDERGROUND_ORES, MAGNET_ORE_FEATURE);
        }
    }
}
