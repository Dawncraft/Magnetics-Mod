package io.github.dawncraft.magnetics.client.renderer.entity;

import io.github.dawncraft.magnetics.entity.projectile.EntityMagnetBall;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;

/**
 * Magnet ball renderer
 *
 * @author QingChenW
 */
public class RenderMagnetBall extends ThrownItemRenderer<EntityMagnetBall>
{
    public RenderMagnetBall(EntityRendererProvider.Context context)
    {
        super(context);
    }
}
