package io.github.dawncraft.magnetics.client.renderer.entity;

import io.github.dawncraft.magnetics.entity.projectile.EntityMagnetBall;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * Magnet ball renderer
 *
 * @author QingChenW
 */
@OnlyIn(Dist.CLIENT)
public class RenderMagnetBall extends ThrownItemRenderer<EntityMagnetBall>
{
    public RenderMagnetBall(EntityRendererProvider.Context context)
    {
        super(context);
    }
}
