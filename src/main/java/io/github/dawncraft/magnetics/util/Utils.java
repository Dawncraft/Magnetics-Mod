package io.github.dawncraft.magnetics.util;

import javax.annotation.Nullable;

import io.github.dawncraft.magnetics.potion.ModPotions;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.LightningBoltEntity;
import net.minecraft.entity.projectile.ProjectileHelper;
import net.minecraft.potion.EffectInstance;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.EntityRayTraceResult;
import net.minecraft.util.math.RayTraceContext;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.structure.Structure;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.event.ForgeEventFactory;

/**
 * Utils
 *
 * @author QingChenW
 */
public class Utils
{
    private Utils() {}

    /**
     * Ray trace from entity eye position to find blocks or entities within reachDistance.
     */
    public static RayTraceResult rayTrace(Entity entity, double reachDistance)
    {
        Vector3d start = entity.getEyePosition(1.0F);
        Vector3d look = entity.getViewVector(1.0F).scale(reachDistance + 1.0D);
        Vector3d end = start.add(look);
        RayTraceResult blockResult = entity.level.clip(new RayTraceContext(start, end, RayTraceContext.BlockMode.COLLIDER, RayTraceContext.FluidMode.NONE, entity));
        if (blockResult.getType() != RayTraceResult.Type.MISS)
        {
            end = blockResult.getLocation();
        }
        AxisAlignedBB searchBox = entity.getBoundingBox().expandTowards(look).inflate(1.0D);
        EntityRayTraceResult entityResult = ProjectileHelper.getEntityHitResult(entity.level, entity, start, end, searchBox,
                e -> !e.isSpectator() && e.isPickable());
        return entityResult != null ? entityResult : blockResult;
    }

    /**
     * 磁力球寻找目标
     * 目前会用找人工矿洞结构来代替,毕竟矿洞里全是铁嘛(bushi)
     */
    @Nullable
    public static BlockPos findBlock(Block target, World world, BlockPos start, int range)
    {
        if (world instanceof ServerWorld)
        {
            return ((ServerWorld) world).findNearestMapFeature(Structure.MINESHAFT, start, range, false);
        }
        return null;
    }

    /**
     * 不重新实现会导致闪电劈到自己,我可不想玩三国杀
     *
     * @param owner 闪电的发出者
     * @param world 世界
     * @param x     要劈的x坐标
     * @param y     要劈的y坐标
     * @param z     要劈的z坐标
     */
    public static void summonLightningBoltAt(Entity owner, World world, double x, double y, double z)
    {
        if (!(world instanceof ServerWorld))
        {
            return;
        }
        ServerWorld serverWorld = (ServerWorld) world;
        LightningBoltEntity entityLightningBolt = EntityType.LIGHTNING_BOLT.create(serverWorld);
        if (entityLightningBolt == null)
        {
            return;
        }
        entityLightningBolt.moveTo(x, y, z);
        entityLightningBolt.setVisualOnly(true);
        serverWorld.addFreshEntity(entityLightningBolt);

        AxisAlignedBB area = new AxisAlignedBB(x, y, z, x, y + 6.0D, z).inflate(3.0D);
        for (Entity entity : serverWorld.getEntities(entityLightningBolt, area))
        {
            if (entity != owner && !ForgeEventFactory.onEntityStruckByLightning(entity, entityLightningBolt))
            {
                entity.thunderHit(serverWorld, entityLightningBolt);
                if (entity instanceof LivingEntity)
                {
                    ((LivingEntity) entity).addEffect(new EffectInstance(ModPotions.PARALYSIS.get(), 60));
                }
            }
        }
    }
}
