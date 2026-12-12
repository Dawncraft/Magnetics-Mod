package io.github.dawncraft.magnetics.network;

import java.util.List;

import io.github.dawncraft.magnetics.MagneticsMod;
import io.github.dawncraft.magnetics.api.item.IItemCard;
import io.github.dawncraft.magnetics.container.ContainerPosTerminal;
import io.github.dawncraft.magnetics.tileentity.TileEntityPosTerminal;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * 当客户端使用pos机时发包给服务端
 *
 * @author QingChenW
 */
public record MessageWriteCard(Operation op, String key, String value) implements CustomPacketPayload
{
    public static final CustomPacketPayload.Type<MessageWriteCard> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(MagneticsMod.MODID, "write_card"));

    public static final StreamCodec<FriendlyByteBuf, MessageWriteCard> STREAM_CODEC = StreamCodec.of(
            (buf, msg) -> {
                buf.writeEnum(msg.op);
                buf.writeUtf(msg.key, 32);
                buf.writeUtf(msg.value, 32767);
            },
            buf -> {
                Operation op = buf.readEnum(Operation.class);
                String key = buf.readUtf(32);
                String value = buf.readUtf(32767);
                return new MessageWriteCard(op, key, value);
            }
    );

    @Override
    public Type<? extends CustomPacketPayload> type()
    {
        return TYPE;
    }

    public static MessageWriteCard createReadMessage(String key)
    {
        return new MessageWriteCard(Operation.READ, key, "");
    }

    public static MessageWriteCard createWriteMessage(String key, String value)
    {
        return new MessageWriteCard(Operation.WRITE, key, value);
    }

    public static MessageWriteCard createConnectMessage(String id)
    {
        return new MessageWriteCard(Operation.CONNECT, id, "");
    }

    public static void handle(MessageWriteCard msg, IPayloadContext context)
    {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer serverPlayer && serverPlayer.containerMenu instanceof ContainerPosTerminal container)
            {
                TileEntityPosTerminal tileEntity = container.getTileEntityPosTerminal();
                if (tileEntity == null)
                {
                    return;
                }
                if (msg.op == Operation.READ)
                {
                    return;
                }
                else if (msg.op == Operation.WRITE)
                {
                    try
                    {
                        writeCard(tileEntity, msg.key, msg.value);
                    }
                    catch (IItemCard.WriteException e)
                    {
                        if ("read-only".equals(e.reason))
                        {
                            serverPlayer.sendSystemMessage(Component.literal("磁卡无法写入: 该键值只读! "));
                        }
                    }
                }
                else if (msg.op == Operation.CONNECT)
                {
                    if (connect(tileEntity, msg.key))
                    {
                        serverPlayer.sendSystemMessage(Component.literal("已连接至: " + tileEntity.getConnected()));
                    }
                    else
                    {
                        serverPlayer.sendSystemMessage(Component.literal("连接失败! "));
                    }
                }
                container.broadcastChanges();
            }
        });
    }

    public static String readCard(TileEntityPosTerminal tileEntityPosTerminal, String key)
    {
        if (!key.isEmpty())
        {
            ItemStack stack = tileEntityPosTerminal.getCard();
            if (stack.getItem() instanceof IItemCard itemCard)
            {
                String value = itemCard.getData(stack, key);
                if (value != null)
                {
                    return value;
                }
            }
        }
        return "";
    }

    public static boolean writeCard(TileEntityPosTerminal tileEntityPosTerminal, String key, String value) throws IItemCard.WriteException
    {
        return tileEntityPosTerminal.writeCard(key, value);
    }

    public static boolean connect(TileEntityPosTerminal tileEntityPosTerminal, String id)
    {
        List<String> list = tileEntityPosTerminal.getComputerList();
        if (list.contains(id))
        {
            tileEntityPosTerminal.setConnected(id);
            return true;
        }
        return false;
    }

    public enum Operation
    {
        READ, WRITE, CONNECT
    }
}
