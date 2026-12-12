package io.github.dawncraft.magnetics.client.renderer.entity;

import io.github.dawncraft.magnetics.entity.ModEntities;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.fml.client.registry.RenderingRegistry;

/**
 * Register entity render.
 *
 * @author QingChenW
 */
@OnlyIn(Dist.CLIENT)
public class ModEntityRenderers
{
    public static void init()
    {
        RenderingRegistry.registerEntityRenderingHandler(ModEntities.MAGNET_BALL.get(), RenderMagnetBall::new);
    }
}
