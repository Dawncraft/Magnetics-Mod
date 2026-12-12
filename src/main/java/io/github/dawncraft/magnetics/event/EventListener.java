package io.github.dawncraft.magnetics.event;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;

import io.github.dawncraft.magnetics.MagneticsMod;
import io.github.dawncraft.magnetics.api.item.ItemArmorSuit;
import io.github.dawncraft.magnetics.item.ModItems;
import io.github.dawncraft.magnetics.tileentity.TileEntityLightningArrester;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.level.LevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.LogicalSide;
import net.minecraftforge.fml.common.Mod;

/**
 * Events' listener
 *
 * @author QingChenW
 */
@Mod.EventBusSubscriber(modid = MagneticsMod.MODID)
public class EventListener
{
    private static final Map<Level, Set<TileEntityLightningArrester>> LOADED_ARRESTERS = new WeakHashMap<>();

    public static void registerArrester(TileEntityLightningArrester arrester)
    {
        Level level = arrester.getLevel();
        if (level != null)
        {
            synchronized (LOADED_ARRESTERS)
            {
                LOADED_ARRESTERS.computeIfAbsent(level, k -> ConcurrentHashMap.newKeySet()).add(arrester);
            }
        }
    }

    public static void unregisterArrester(TileEntityLightningArrester arrester)
    {
        Level level = arrester.getLevel();
        if (level != null)
        {
            synchronized (LOADED_ARRESTERS)
            {
                Set<TileEntityLightningArrester> set = LOADED_ARRESTERS.get(level);
                if (set != null)
                {
                    set.remove(arrester);
                }
            }
        }
    }

    @SubscribeEvent
    public static void onLevelUnload(LevelEvent.Unload event)
    {
        if (event.getLevel() instanceof Level)
        {
            synchronized (LOADED_ARRESTERS)
            {
                LOADED_ARRESTERS.remove((Level) event.getLevel());
            }
        }
    }

    /**
     * 目前用于处理避雷针吸引闪电
     *
     * @param event 实体加入世界事件
     */
    @SubscribeEvent
    public static void onEntityCreated(EntityJoinLevelEvent event)
    {
        Entity entity = event.getEntity();
        Level level = event.getLevel();
        if (entity instanceof LightningBolt)
        {
            LightningBolt entityLightningBolt = (LightningBolt) entity;
            BlockPos pos = entityLightningBolt.blockPosition();

            Set<TileEntityLightningArrester> arresters;
            synchronized (LOADED_ARRESTERS)
            {
                arresters = LOADED_ARRESTERS.get(level);
            }

            if (arresters != null && !arresters.isEmpty())
            {
                TileEntityLightningArrester tileEntityLightningArrester = null;
                double distance = Double.MAX_VALUE;
                for (TileEntityLightningArrester candidate : arresters)
                {
                    if (candidate.isRemoved())
                    {
                        continue;
                    }
                    double queryDistance = candidate.getBlockPos().distSqr(pos);
                    if (queryDistance < 16384.0D && queryDistance < distance)
                    {
                        distance = queryDistance;
                        tileEntityLightningArrester = candidate;
                    }
                }

                if (tileEntityLightningArrester != null)
                {
                    BlockPos pos2 = tileEntityLightningArrester.getBlockPos();
                    entityLightningBolt.moveTo(pos2.getX() + 0.5D, pos2.getY(), pos2.getZ() + 0.5D, 0.0F, 0.0F);
                    if (!level.isClientSide)
                    {
                        tileEntityLightningArrester.lightningStrike();
                    }
                }
            }
        }
    }

    /**
     * 目前用于处理磁铁套装增加拾取范围
     *
     * @param event 玩家每刻更新事件
     */
    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event)
    {
        if (event.phase == TickEvent.Phase.END && event.side == LogicalSide.SERVER)
        {
            Player player = event.player;
            if (ItemArmorSuit.getArmorCount(player, ModItems.MAGNET_ARMOR) == 4)
            {
                if (player.getHealth() > 0.0F && !player.isSpectator())
                {
                    AABB axisAlignedBB = player.getBoundingBox().inflate(4.0D, 1.0D, 4.0D);
                    List<ItemEntity> list = player.level().getEntitiesOfClass(ItemEntity.class, axisAlignedBB);
                    for (ItemEntity itemEntity : list)
                    {
                        if (itemEntity.isAlive())
                        {
                            itemEntity.playerTouch(player);
                        }
                    }
                }
            }
        }
    }
}
