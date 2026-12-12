package io.github.dawncraft.magnetics;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import io.github.dawncraft.magnetics.block.ModBlocks;
import io.github.dawncraft.magnetics.component.ModDataComponents;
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
import net.minecraft.core.Direction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/**
 * Magnetics Mod For Minecraft with NeoForge.
 *
 * @version neoforge-1.21.1
 * @author QingChenW
 **/
@Mod(MagneticsMod.MODID)
public class MagneticsMod
{
    public static final String MODID = "magnetics";
    public static final String NAME = "Magnetics Mod";

    private static final Logger LOGGER = LogManager.getLogger(MODID);

    public MagneticsMod(IEventBus modEventBus, ModContainer modContainer)
    {
        modContainer.registerConfig(ModConfig.Type.COMMON, ConfigLoader.SPEC);

        ModDataComponents.DATA_COMPONENTS.register(modEventBus);
        ModItems.ARMOR_MATERIALS.register(modEventBus);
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
        modEventBus.addListener(this::registerCapabilities);
        modEventBus.addListener(ModNetworkManager::register);
        modEventBus.addListener(ModCreativeTabs::addCreative);
    }

    private void commonSetup(final FMLCommonSetupEvent event)
    {
        CommonProxy.init();
        event.enqueueWork(() -> {
            ModStats.init();
            ModRecipes.init();
        });
    }

    private void registerCapabilities(final RegisterCapabilitiesEvent event)
    {
        event.registerBlockEntity(
                Capabilities.ItemHandler.BLOCK,
                ModTileEntities.LIGHTNING_ARRESTER.get(),
                (be, side) -> side != Direction.DOWN ? be.getInventory() : null
        );
        event.registerBlockEntity(
                Capabilities.ItemHandler.BLOCK,
                ModTileEntities.POS_TERMINAL.get(),
                (be, side) -> be.getInventory()
        );
        CommonProxy.registerCapabilities(event);
    }

    public static Logger logger()
    {
        return LOGGER;
    }
}
