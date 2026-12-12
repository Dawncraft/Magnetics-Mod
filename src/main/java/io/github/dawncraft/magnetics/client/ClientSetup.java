package io.github.dawncraft.magnetics.client;

import io.github.dawncraft.magnetics.MagneticsMod;
import io.github.dawncraft.magnetics.block.ModBlocks;
import io.github.dawncraft.magnetics.client.gui.container.GuiLightningArrester;
import io.github.dawncraft.magnetics.client.gui.container.GuiPosTerminal;
import io.github.dawncraft.magnetics.client.renderer.entity.ModEntityRenderers;
import io.github.dawncraft.magnetics.client.renderer.tileentity.ModTileEntityRenderers;
import io.github.dawncraft.magnetics.client.renderer.tileentity.TileEntityRendererChest;
import io.github.dawncraft.magnetics.container.ModContainers;
import net.minecraft.client.gui.ScreenManager;
import net.minecraft.client.renderer.Atlases;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.RenderTypeLookup;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.TextureStitchEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

/**
 * Client-only initialization and resource stitching.
 *
 * @author QingChenW
 */
@Mod.EventBusSubscriber(modid = MagneticsMod.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public class ClientSetup
{
    @SubscribeEvent
    public static void init(final FMLClientSetupEvent event)
    {
        // Must be registered before ClientModLoader.postSidedRunnable() invokes RenderingRegistry.loadEntityRenderers()
        ModEntityRenderers.init();
        ModTileEntityRenderers.init();

        event.enqueueWork(() -> {
            ScreenManager.register(ModContainers.LIGHTNING_ARRESTER.get(), GuiLightningArrester::new);
            ScreenManager.register(ModContainers.POS_TERMINAL.get(), GuiPosTerminal::new);

            RenderTypeLookup.setRenderLayer(ModBlocks.MAGNET_DOOR.get(), RenderType.cutout());
            RenderTypeLookup.setRenderLayer(ModBlocks.MAGNET_RAIL.get(), RenderType.cutout());
        });
    }

    @SubscribeEvent
    public static void onTextureStitch(final TextureStitchEvent.Pre event)
    {
        if (event.getMap().location().equals(Atlases.CHEST_SHEET))
        {
            event.addSprite(TileEntityRendererChest.TEXTURE_SINGLE);
            event.addSprite(TileEntityRendererChest.TEXTURE_LEFT);
            event.addSprite(TileEntityRendererChest.TEXTURE_RIGHT);
        }
    }
}
