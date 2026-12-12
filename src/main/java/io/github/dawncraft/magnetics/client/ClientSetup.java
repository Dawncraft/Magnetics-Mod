package io.github.dawncraft.magnetics.client;

import io.github.dawncraft.magnetics.MagneticsMod;
import io.github.dawncraft.magnetics.client.gui.container.GuiLightningArrester;
import io.github.dawncraft.magnetics.client.gui.container.GuiPosTerminal;
import io.github.dawncraft.magnetics.client.renderer.entity.ModEntityRenderers;
import io.github.dawncraft.magnetics.client.renderer.tileentity.ModTileEntityRenderers;
import io.github.dawncraft.magnetics.container.ModContainers;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

/**
 * Client-only initialization and renderer registration.
 *
 * @author QingChenW
 */
@Mod.EventBusSubscriber(modid = MagneticsMod.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public class ClientSetup
{
    @SubscribeEvent
    public static void init(final FMLClientSetupEvent event)
    {
        event.enqueueWork(() -> {
            MenuScreens.register(ModContainers.LIGHTNING_ARRESTER.get(), GuiLightningArrester::new);
            MenuScreens.register(ModContainers.POS_TERMINAL.get(), GuiPosTerminal::new);
        });
    }

    @SubscribeEvent
    public static void registerRenderers(final EntityRenderersEvent.RegisterRenderers event)
    {
        ModEntityRenderers.register(event);
        ModTileEntityRenderers.register(event);
    }
}
