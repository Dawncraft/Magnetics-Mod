package io.github.dawncraft.magnetics.util;

import javax.annotation.Nullable;

import io.github.dawncraft.magnetics.potion.ModPotions;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.StructureTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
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
    public static HitResult rayTrace(Entity entity, double reachDistance)
    {
        Vec3 start = entity.getEyePosition(1.0F);
        Vec3 look = entity.getViewVector(1.0F).scale(reachDistance + 1.0D);
        Vec3 end = start.add(look);
        HitResult blockResult = entity.level().clip(new ClipContext(start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, entity));
        if (blockResult.getType() != HitResult.Type.MISS)
        {
            end = blockResult.getLocation();
        }
        AABB searchBox = entity.getBoundingBox().expandTowards(look).inflate(1.0D);
        EntityHitResult entityResult = ProjectileUtil.getEntityHitResult(entity.level(), entity, start, end, searchBox,
                e -> !e.isSpectator() && e.isPickable());
        return entityResult != null ? entityResult : blockResult;
    }

    /**
     * 磁力球寻找目标
     * 目前会用找人工矿洞结构来代替,毕竟矿洞里全是铁嘛(bushi)
     */
    @Nullable
    public static BlockPos findBlock(Block target, Level level, BlockPos start, int range)
    {
        if (level instanceof ServerLevel)
        {
            return ((ServerLevel) level).findNearestMapStructure(StructureTags.MINESHAFT, start, range, false);
        }
        return null;
    }

    /**
     * 不重新实现会导致闪电劈到自己,我可不想玩三国杀
     *
     * @param owner 闪电的发出者
     * @param level 世界
     * @param x     要劈的x坐标
     * @param y     要劈的y坐标
     * @param z     要劈的z坐标
     */
    public static void summonLightningBoltAt(Entity owner, Level level, double x, double y, double z)
    {
        if (!(level instanceof ServerLevel))
        {
            return;
        }
        ServerLevel serverLevel = (ServerLevel) level;
        LightningBolt entityLightningBolt = EntityType.LIGHTNING_BOLT.create(serverLevel);
        if (entityLightningBolt == null)
        {
            return;
        }
        entityLightningBolt.moveTo(x, y, z);
        entityLightningBolt.setVisualOnly(true);
        serverLevel.addFreshEntity(entityLightningBolt);

        AABB area = new AABB(x, y, z, x, y + 6.0D, z).inflate(3.0D);
        for (Entity entity : serverLevel.getEntities(entityLightningBolt, area))
        {
            if (entity != owner && !ForgeEventFactory.onEntityStruckByLightning(entity, entityLightningBolt))
            {
                entity.thunderHit(serverLevel, entityLightningBolt);
                if (entity instanceof LivingEntity)
                {
                    ((LivingEntity) entity).addEffect(new MobEffectInstance(ModPotions.PARALYSIS.get(), 60));
                }
            }
        }
    }
}
