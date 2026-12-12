package io.github.dawncraft.magnetics.client.renderer.tileentity;

import io.github.dawncraft.magnetics.tileentity.ModTileEntities;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.event.EntityRenderersEvent;

/**
 * Register block entity renderers.
 *
 * @author QingChenW
 */
@OnlyIn(Dist.CLIENT)
public class ModTileEntityRenderers
{
    public static void register(EntityRenderersEvent.RegisterRenderers event)
    {
        event.registerBlockEntityRenderer(ModTileEntities.MAGNET_CHEST.get(), TileEntityRendererChest::new);
    }
}
