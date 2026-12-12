package io.github.dawncraft.magnetics.client.renderer.tileentity;

import io.github.dawncraft.magnetics.tileentity.ModTileEntities;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.fml.client.registry.ClientRegistry;

/**
 * Register tileentity renderer.
 *
 * @author QingChenW
 */
@OnlyIn(Dist.CLIENT)
public class ModTileEntityRenderers
{
    public static void init()
    {
        ClientRegistry.bindTileEntityRenderer(ModTileEntities.MAGNET_CHEST.get(), TileEntityRendererChest::new);
    }
}
