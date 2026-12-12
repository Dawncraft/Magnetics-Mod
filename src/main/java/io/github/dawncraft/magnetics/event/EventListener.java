package io.github.dawncraft.magnetics.event;

import java.util.List;

import io.github.dawncraft.magnetics.MagneticsMod;
import io.github.dawncraft.magnetics.api.item.ItemArmorSuit;
import io.github.dawncraft.magnetics.item.ModItems;
import io.github.dawncraft.magnetics.tileentity.TileEntityLightningArrester;
import net.minecraft.entity.Entity;
import net.minecraft.entity.effect.LightningBoltEntity;
import net.minecraft.entity.item.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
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
    /**
     * 目前用于处理避雷针吸引闪电
     *
     * @param event 实体加入世界事件
     */
    @SubscribeEvent
    public static void onEntityCreated(EntityJoinWorldEvent event)
    {
        Entity entity = event.getEntity();
        World world = event.getWorld();
        if (entity instanceof LightningBoltEntity)
        {
            LightningBoltEntity entityLightningBolt = (LightningBoltEntity) entity;
            BlockPos pos = entityLightningBolt.blockPosition();

            TileEntityLightningArrester tileEntityLightningArrester = null;
            double distance = Double.MAX_VALUE;
            for (TileEntity tileEntity : world.blockEntityList)
            {
                if (tileEntity instanceof TileEntityLightningArrester)
                {
                    double queryDistance = tileEntity.getBlockPos().distSqr(pos);
                    if (queryDistance < 16384.0D && queryDistance < distance)
                    {
                        distance = queryDistance;
                        tileEntityLightningArrester = (TileEntityLightningArrester) tileEntity;
                    }
                }
            }

            if (tileEntityLightningArrester != null)
            {
                BlockPos pos2 = tileEntityLightningArrester.getBlockPos();
                entityLightningBolt.moveTo(pos2.getX() + 0.5D, pos2.getY(), pos2.getZ() + 0.5D, 0.0F, 0.0F);
                if (!world.isClientSide)
                {
                    tileEntityLightningArrester.lightningStrike();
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
            PlayerEntity player = event.player;
            if (ItemArmorSuit.getArmorCount(player, ModItems.MAGNET_ARMOR) == 4)
            {
                if (player.getHealth() > 0.0F && !player.isSpectator())
                {
                    AxisAlignedBB axisAlignedBB = player.getBoundingBox().inflate(4.0D, 1.0D, 4.0D);
                    List<ItemEntity> list = player.level.getEntitiesOfClass(ItemEntity.class, axisAlignedBB);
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
