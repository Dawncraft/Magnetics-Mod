package io.github.dawncraft.magnetics.client;

import io.github.dawncraft.magnetics.MagneticsMod;
import io.github.dawncraft.magnetics.client.gui.container.GuiLightningArrester;
import io.github.dawncraft.magnetics.client.gui.container.GuiPosTerminal;
import io.github.dawncraft.magnetics.client.renderer.entity.ModEntityRenderers;
import io.github.dawncraft.magnetics.client.renderer.tileentity.ModTileEntityItemStackRenderer;
import io.github.dawncraft.magnetics.client.renderer.tileentity.ModTileEntityRenderers;
import io.github.dawncraft.magnetics.container.ModContainers;
import io.github.dawncraft.magnetics.item.ModItems;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

/**
 * Client-only initialization, screen registration, and renderer registration.
 *
 * @author QingChenW
 */
@Mod(value = MagneticsMod.MODID, dist = Dist.CLIENT)
public class ClientSetup
{
    public ClientSetup(IEventBus modEventBus)
    {
        modEventBus.addListener(ClientSetup::registerScreens);
        modEventBus.addListener(ClientSetup::registerRenderers);
        modEventBus.addListener(ClientSetup::registerClientExtensions);
    }

    private static void registerScreens(final RegisterMenuScreensEvent event)
    {
        event.register(ModContainers.LIGHTNING_ARRESTER.get(), GuiLightningArrester::new);
        event.register(ModContainers.POS_TERMINAL.get(), GuiPosTerminal::new);
    }

    private static void registerRenderers(final EntityRenderersEvent.RegisterRenderers event)
    {
        ModEntityRenderers.register(event);
        ModTileEntityRenderers.register(event);
    }

    private static void registerClientExtensions(final RegisterClientExtensionsEvent event)
    {
        event.registerItem(new IClientItemExtensions()
        {
            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer()
            {
                return ModTileEntityItemStackRenderer.getInstance();
            }
        }, ModItems.MAGNET_CHEST.get());
    }
}
