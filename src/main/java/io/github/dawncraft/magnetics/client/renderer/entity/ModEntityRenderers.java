package io.github.dawncraft.magnetics.client.renderer.entity;

import io.github.dawncraft.magnetics.entity.ModEntities;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/**
 * Register entity renderers.
 *
 * @author QingChenW
 */
public class ModEntityRenderers
{
    public static void register(EntityRenderersEvent.RegisterRenderers event)
    {
        event.registerEntityRenderer(ModEntities.MAGNET_BALL.get(), RenderMagnetBall::new);
    }
}
