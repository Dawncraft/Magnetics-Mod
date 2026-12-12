package io.github.dawncraft.magnetics.network;

import java.util.List;
import java.util.function.Supplier;

import io.github.dawncraft.magnetics.api.item.IItemCard;
import io.github.dawncraft.magnetics.container.ContainerPosTerminal;
import io.github.dawncraft.magnetics.tileentity.TileEntityPosTerminal;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.Util;
import net.minecraft.util.text.StringTextComponent;
import net.minecraftforge.fml.network.NetworkEvent;

/**
 * 当客户端使用pos机时发包给服务端
 *
 * @author QingChenW
 */
public class MessageWriteCard
{
    private final Operation op;
    private final String key;
    private final String value;

    public MessageWriteCard(Operation op, String key, String value)
    {
        this.op = op;
        this.key = key;
        this.value = value;
    }

    public static MessageWriteCard decode(PacketBuffer buf)
    {
        Operation op = buf.readEnum(Operation.class);
        String key = buf.readUtf(32);
        String value = buf.readUtf(32767);
        return new MessageWriteCard(op, key, value);
    }

    public void encode(PacketBuffer buf)
    {
        buf.writeEnum(this.op);
        buf.writeUtf(this.key, 32);
        buf.writeUtf(this.value, 32767);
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

    public static void handle(MessageWriteCard msg, Supplier<NetworkEvent.Context> ctxSupplier)
    {
        NetworkEvent.Context ctx = ctxSupplier.get();
        ctx.enqueueWork(() -> {
            ServerPlayerEntity serverPlayer = ctx.getSender();
            if (serverPlayer != null && serverPlayer.containerMenu instanceof ContainerPosTerminal)
            {
                ContainerPosTerminal container = (ContainerPosTerminal) serverPlayer.containerMenu;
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
                            serverPlayer.sendMessage(new StringTextComponent("磁卡无法写入: 该键值只读! "), Util.NIL_UUID);
                        }
                    }
                }
                else if (msg.op == Operation.CONNECT)
                {
                    if (connect(tileEntity, msg.key))
                    {
                        serverPlayer.sendMessage(new StringTextComponent("已连接至: " + tileEntity.getConnected()), Util.NIL_UUID);
                    }
                    else
                    {
                        serverPlayer.sendMessage(new StringTextComponent("连接失败! "), Util.NIL_UUID);
                    }
                }
                container.broadcastChanges();
            }
        });
        ctx.setPacketHandled(true);
    }

    public static String readCard(TileEntityPosTerminal tileEntityPosTerminal, String key)
    {
        if (!key.isEmpty())
        {
            ItemStack stack = tileEntityPosTerminal.getCard();
            if (stack.getItem() instanceof IItemCard)
            {
                IItemCard itemCard = (IItemCard) stack.getItem();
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
