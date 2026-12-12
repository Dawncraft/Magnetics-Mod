package io.github.dawncraft.magnetics.entity.projectile;

import io.github.dawncraft.magnetics.entity.ModEntities;
import io.github.dawncraft.magnetics.item.ModItems;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.projectile.ProjectileItemEntity;
import net.minecraft.item.Item;
import net.minecraft.network.IPacket;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.fml.network.NetworkHooks;

/**
 * Magnet ball
 *
 * @author QingChenW
 */
public class EntityMagnetBall extends ProjectileItemEntity
{
    public EntityMagnetBall(EntityType<? extends EntityMagnetBall> type, World world)
    {
        super(type, world);
    }

    public EntityMagnetBall(World world, LivingEntity thrower)
    {
        super(ModEntities.MAGNET_BALL.get(), thrower, world);
    }

    public EntityMagnetBall(World world, double x, double y, double z)
    {
        super(ModEntities.MAGNET_BALL.get(), x, y, z, world);
    }

    @Override
    protected Item getDefaultItem()
    {
        return ModItems.MAGNET_BALL.get();
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void handleEntityEvent(byte id)
    {
        if (id == 3)
        {
            for (int i = 0; i < 8; ++i)
            {
                this.level.addParticle(ParticleTypes.ITEM_SNOWBALL, this.getX(), this.getY(), this.getZ(), 0.0D, 0.0D, 0.0D);
            }
        }
    }

    @Override
    protected void onHit(RayTraceResult result)
    {
        super.onHit(result);
        if (!this.level.isClientSide)
        {
            this.level.broadcastEntityEvent(this, (byte) 3);
            this.remove();
        }
    }

    @Override
    public IPacket<?> getAddEntityPacket()
    {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}
