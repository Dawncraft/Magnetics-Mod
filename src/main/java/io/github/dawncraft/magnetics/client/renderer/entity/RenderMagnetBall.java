package io.github.dawncraft.magnetics.client.renderer.entity;

import io.github.dawncraft.magnetics.entity.projectile.EntityMagnetBall;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.SpriteRenderer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * Magnet ball renderer
 *
 * @author QingChenW
 */
@OnlyIn(Dist.CLIENT)
public class RenderMagnetBall extends SpriteRenderer<EntityMagnetBall>
{
    public RenderMagnetBall(EntityRendererManager renderManager)
    {
        super(renderManager, Minecraft.getInstance().getItemRenderer());
    }
}
