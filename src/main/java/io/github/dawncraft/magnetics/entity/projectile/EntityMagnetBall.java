package io.github.dawncraft.magnetics.entity.projectile;

import io.github.dawncraft.magnetics.entity.ModEntities;
import io.github.dawncraft.magnetics.item.ModItems;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.network.NetworkHooks;

/**
 * Magnet ball
 *
 * @author QingChenW
 */
public class EntityMagnetBall extends ThrowableItemProjectile
{
    public EntityMagnetBall(EntityType<? extends EntityMagnetBall> type, Level level)
    {
        super(type, level);
    }

    public EntityMagnetBall(Level level, LivingEntity thrower)
    {
        super(ModEntities.MAGNET_BALL.get(), thrower, level);
    }

    public EntityMagnetBall(Level level, double x, double y, double z)
    {
        super(ModEntities.MAGNET_BALL.get(), x, y, z, level);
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
                this.level().addParticle(ParticleTypes.ITEM_SNOWBALL, this.getX(), this.getY(), this.getZ(), 0.0D, 0.0D, 0.0D);
            }
        }
    }

    @Override
    protected void onHit(HitResult result)
    {
        super.onHit(result);
        if (!this.level().isClientSide)
        {
            this.level().broadcastEntityEvent(this, (byte) 3);
            this.discard();
        }
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket()
    {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}
