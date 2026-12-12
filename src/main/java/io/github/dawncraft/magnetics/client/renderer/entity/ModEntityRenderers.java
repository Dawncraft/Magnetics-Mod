package io.github.dawncraft.magnetics.client.renderer.entity;

import io.github.dawncraft.magnetics.entity.ModEntities;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.event.EntityRenderersEvent;

/**
 * Register entity renderers.
 *
 * @author QingChenW
 */
@OnlyIn(Dist.CLIENT)
public class ModEntityRenderers
{
    public static void register(EntityRenderersEvent.RegisterRenderers event)
    {
        event.registerEntityRenderer(ModEntities.MAGNET_BALL.get(), RenderMagnetBall::new);
    }
}
