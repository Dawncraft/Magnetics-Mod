package io.github.dawncraft.magnetics.network;

import io.github.dawncraft.magnetics.MagneticsMod;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

public class ModNetworkManager
{
    private static final String PROTOCOL_VERSION = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(MagneticsMod.MODID, "main"),
            () -> PROTOCOL_VERSION,
            PROTOCOL_VERSION::equals,
            PROTOCOL_VERSION::equals
    );
    private static int nextID = 0;

    public static void init()
    {
        CHANNEL.messageBuilder(MessageWriteCard.class, nextID++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(MessageWriteCard::encode)
                .decoder(MessageWriteCard::decode)
                .consumerNetworkThread(MessageWriteCard::handle)
                .add();
    }

    public static void sendMessageToPlayer(Object msg, ServerPlayer player)
    {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), msg);
    }

    public static void sendMessageToAll(Object msg)
    {
        CHANNEL.send(PacketDistributor.ALL.noArg(), msg);
    }

    public static void sendMessageAroundPos(Object msg, ResourceKey<Level> dim, BlockPos pos)
    {
        CHANNEL.send(PacketDistributor.NEAR.with(() -> new PacketDistributor.TargetPoint(pos.getX(), pos.getY(), pos.getZ(), 64.0D, dim)), msg);
    }

    public static void sendMessageToDimension(Object msg, ResourceKey<Level> dim)
    {
        CHANNEL.send(PacketDistributor.DIMENSION.with(() -> dim), msg);
    }

    public static void sendMessageToAllTracking(Object msg, Entity entity)
    {
        CHANNEL.send(PacketDistributor.TRACKING_ENTITY.with(() -> entity), msg);
    }

    public static void sendMessageToServer(Object msg)
    {
        CHANNEL.sendToServer(msg);
    }
}
