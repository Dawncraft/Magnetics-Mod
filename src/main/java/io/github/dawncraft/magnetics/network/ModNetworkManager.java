package io.github.dawncraft.magnetics.network;

import io.github.dawncraft.magnetics.MagneticsMod;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public class ModNetworkManager
{
    private static final String PROTOCOL_VERSION = "1";

    public static void register(RegisterPayloadHandlersEvent event)
    {
        PayloadRegistrar registrar = event.registrar(MagneticsMod.MODID).versioned(PROTOCOL_VERSION);
        registrar.playToServer(MessageWriteCard.TYPE, MessageWriteCard.STREAM_CODEC, MessageWriteCard::handle);
    }

    public static void sendMessageToPlayer(CustomPacketPayload msg, ServerPlayer player)
    {
        PacketDistributor.sendToPlayer(player, msg);
    }

    public static void sendMessageToAll(CustomPacketPayload msg)
    {
        PacketDistributor.sendToAllPlayers(msg);
    }

    public static void sendMessageAroundPos(CustomPacketPayload msg, ServerLevel level, BlockPos pos)
    {
        PacketDistributor.sendToPlayersNear(level, null, pos.getX(), pos.getY(), pos.getZ(), 64.0D, msg);
    }

    public static void sendMessageToDimension(CustomPacketPayload msg, ServerLevel level)
    {
        PacketDistributor.sendToPlayersInDimension(level, msg);
    }

    public static void sendMessageToAllTracking(CustomPacketPayload msg, Entity entity)
    {
        PacketDistributor.sendToPlayersTrackingEntity(entity, msg);
    }

    public static void sendMessageToServer(CustomPacketPayload msg)
    {
        PacketDistributor.sendToServer(msg);
    }
}
