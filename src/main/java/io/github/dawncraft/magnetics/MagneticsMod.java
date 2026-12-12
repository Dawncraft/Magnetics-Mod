package io.github.dawncraft.magnetics;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import io.github.dawncraft.magnetics.block.ModBlocks;
import io.github.dawncraft.magnetics.container.ModContainers;
import io.github.dawncraft.magnetics.entity.ModEntities;
import io.github.dawncraft.magnetics.item.ModCreativeTabs;
import io.github.dawncraft.magnetics.item.ModItems;
import io.github.dawncraft.magnetics.network.ModNetworkManager;
import io.github.dawncraft.magnetics.potion.ModPotions;
import io.github.dawncraft.magnetics.recipe.ModRecipes;
import io.github.dawncraft.magnetics.sound.ModSounds;
import io.github.dawncraft.magnetics.stats.ModStats;
import io.github.dawncraft.magnetics.tileentity.ModTileEntities;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

/**
 * Magnetics Mod For Minecraft with Forge Mod Loader.
 *
 * @version forge-1.20.1
 * @author QingChenW
 **/
@Mod(MagneticsMod.MODID)
public class MagneticsMod
{
    public static final String MODID = "magnetics";
    public static final String NAME = "Magnetics Mod";

    private static final Logger LOGGER = LogManager.getLogger(MODID);

    public MagneticsMod()
    {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();

        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, ConfigLoader.SPEC);

        ModBlocks.BLOCKS.register(modEventBus);
        ModItems.ITEMS.register(modEventBus);
        ModCreativeTabs.CREATIVE_MODE_TABS.register(modEventBus);
        ModTileEntities.TILE_ENTITIES.register(modEventBus);
        ModContainers.CONTAINERS.register(modEventBus);
        ModEntities.ENTITIES.register(modEventBus);
        ModPotions.EFFECTS.register(modEventBus);
        ModSounds.SOUNDS.register(modEventBus);
        ModStats.CUSTOM_STATS.register(modEventBus);
        ModRecipes.RECIPE_SERIALIZERS.register(modEventBus);

        modEventBus.addListener(this::commonSetup);
        modEventBus.addListener(ModCreativeTabs::addCreative);
    }

    private void commonSetup(final FMLCommonSetupEvent event)
    {
        CommonProxy.init();
        event.enqueueWork(() -> {
            ModStats.init();
            ModRecipes.init();
            ModNetworkManager.init();
            CommonProxy.registerCompat();
        });
    }

    public static Logger logger()
    {
        return LOGGER;
    }
}
