package io.github.dawncraft.magnetics.client.renderer.tileentity;

import io.github.dawncraft.magnetics.tileentity.ModTileEntities;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/**
 * Register block entity renderers.
 *
 * @author QingChenW
 */
public class ModTileEntityRenderers
{
    public static void register(EntityRenderersEvent.RegisterRenderers event)
    {
        event.registerBlockEntityRenderer(ModTileEntities.MAGNET_CHEST.get(), TileEntityRendererChest::new);
    }
}
