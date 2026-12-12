package io.github.dawncraft.magnetics.tileentity;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import io.github.dawncraft.magnetics.api.item.IItemCard;
import io.github.dawncraft.magnetics.container.ContainerPosTerminal;
import io.github.dawncraft.magnetics.sound.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.Nameable;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * POS terminal's block entity
 *
 * @author QingChenW
 */
public class TileEntityPosTerminal extends BlockEntity implements MenuProvider, Nameable
{
    public static final String DEVICE_NAME = "pos_terminal";
    public static final String[] METHOD_NAMES = { "hasCard", "readCard", "writeCard" };

    private Component customName;
    private ItemStack lastCard = ItemStack.EMPTY;
    private final Set<String> computerList = new LinkedHashSet<>();
    private String connected = "";

    private final ItemStackHandler inventory = new ItemStackHandler(1)
    {
        @Override
        public boolean isItemValid(int slot, @Nonnull ItemStack stack)
        {
            return stack.getItem() instanceof IItemCard;
        }

        @Override
        public int getSlotLimit(int slot)
        {
            return 1;
        }

        @Override
        protected void onContentsChanged(int slot)
        {
            TileEntityPosTerminal.this.setChanged();
        }
    };

    public TileEntityPosTerminal(BlockPos pos, BlockState state)
    {
        super(ModTileEntities.POS_TERMINAL.get(), pos, state);
    }

    public ItemStackHandler getInventory()
    {
        return this.inventory;
    }

    /**
     * 当POS机被刷卡时
     */
    public void onCardSwiped(Player player, ItemStack stack)
    {
        player.level().playSound(null, this.getBlockPos(), ModSounds.BLOCK_POS_TERMINAL_SWIPE.get(), SoundSource.BLOCKS, 1.0F, 1.0F);
        this.lastCard = stack.copy();
        this.setChanged();
        this.sendUpdatePacket();
    }

    /**
     * 这是上一次刷的卡,即玩家手持磁卡点击POS机,不一定是机器里放着的这张
     */
    public ItemStack getLastCard()
    {
        return this.lastCard;
    }

    /**
     * 若不是特殊情况不要用这个
     */
    @Deprecated
    public ItemStack getCard()
    {
        return this.inventory.getStackInSlot(0);
    }

    /**
     * 返回是否有卡
     */
    public boolean hasCard()
    {
        return this.inventory.getStackInSlot(0).getItem() instanceof IItemCard;
    }

    /**
     * 若无卡或为空白卡则返回空
     */
    public String readCard(String key)
    {
        if (this.hasCard())
        {
            ItemStack stack = this.inventory.getStackInSlot(0);
            IItemCard itemCard = (IItemCard) stack.getItem();
            return itemCard.getData(stack, key);
        }
        return null;
    }

    /**
     * 无卡返回false, 否则返回true
     */
    public boolean writeCard(String key, String value)
    {
        if (this.hasCard())
        {
            ItemStack stack = this.inventory.getStackInSlot(0);
            IItemCard itemCard = (IItemCard) stack.getItem();
            itemCard.setData(stack, key, value);
            this.setChanged();
            return true;
        }
        return false;
    }

    public void setCustomName(Component name)
    {
        this.customName = name;
        this.setChanged();
    }

    @Override
    public Component getName()
    {
        return this.customName != null ? this.customName : Component.translatable("container.magnetics.pos_terminal");
    }

    @Override
    public Component getDisplayName()
    {
        return this.getName();
    }

    @Nullable
    @Override
    public Component getCustomName()
    {
        return this.customName;
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int windowId, Inventory playerInventory, Player player)
    {
        return new ContainerPosTerminal(windowId, playerInventory, this);
    }

    private CompoundTag writeSyncData(CompoundTag tag, HolderLookup.Provider registries)
    {
        tag.put("Last", this.lastCard.saveOptional(registries));
        tag.putString("Connect", this.connected);
        ListTag list = new ListTag();
        for (String s : this.computerList)
        {
            list.add(StringTag.valueOf(s));
        }
        tag.put("List", list);
        return tag;
    }

    private void readSyncData(CompoundTag tag, HolderLookup.Provider registries)
    {
        this.lastCard = ItemStack.parseOptional(registries, tag.getCompound("Last"));
        this.connected = tag.getString("Connect");
        ListTag list = tag.getList("List", Tag.TAG_STRING);
        this.computerList.clear();
        for (Tag tagString : list)
        {
            this.computerList.add(tagString.getAsString());
        }
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries)
    {
        CompoundTag tag = this.saveWithoutMetadata(registries);
        return this.writeSyncData(tag, registries);
    }

    @Override
    public void handleUpdateTag(CompoundTag tag, HolderLookup.Provider registries)
    {
        this.loadWithComponents(tag, registries);
        this.readSyncData(tag, registries);
    }

    @Nullable
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket()
    {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public void onDataPacket(Connection manager, ClientboundBlockEntityDataPacket packet, HolderLookup.Provider registries)
    {
        CompoundTag tag = packet.getTag();
        if (!tag.isEmpty())
        {
            this.readSyncData(tag, registries);
        }
    }

    public void sendUpdatePacket()
    {
        if (this.level != null && !this.level.isClientSide)
        {
            BlockState state = this.getBlockState();
            this.level.sendBlockUpdated(this.getBlockPos(), state, state, Block.UPDATE_CLIENTS);
        }
    }

    @Override
    protected void applyImplicitComponents(BlockEntity.DataComponentInput componentInput)
    {
        super.applyImplicitComponents(componentInput);
        this.customName = componentInput.get(DataComponents.CUSTOM_NAME);
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder components)
    {
        super.collectImplicitComponents(components);
        components.set(DataComponents.CUSTOM_NAME, this.customName);
    }

    @Override
    public void removeComponentsFromTag(CompoundTag tag)
    {
        tag.remove("CustomName");
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries)
    {
        super.loadAdditional(tag, registries);
        if (tag.contains("CustomName", Tag.TAG_STRING))
        {
            this.customName = parseCustomNameSafe(tag.getString("CustomName"), registries);
        }
        this.inventory.deserializeNBT(registries, tag.getCompound("Inventory"));
        this.lastCard = ItemStack.parseOptional(registries, tag.getCompound("Last"));
        this.connected = tag.getString("Connect");
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries)
    {
        super.saveAdditional(tag, registries);
        if (this.customName != null)
        {
            tag.putString("CustomName", Component.Serializer.toJson(this.customName, registries));
        }
        tag.put("Inventory", this.inventory.serializeNBT(registries));
        tag.put("Last", this.lastCard.saveOptional(registries));
        tag.putString("Connect", this.connected);
    }

    // Computer peripheral helpers
    public List<String> getComputerList()
    {
        return new ArrayList<>(this.computerList);
    }

    public void addComputer(String id)
    {
        this.computerList.add(id);
        this.sendUpdatePacket();
    }

    public void removeComputer(String id)
    {
        this.computerList.remove(id);
        this.sendUpdatePacket();
    }

    public String getConnected()
    {
        return this.connected;
    }

    public void setConnected(String connected)
    {
        this.connected = connected;
        this.setChanged();
        this.sendUpdatePacket();
    }

    public Object[] invokeMethod(String method, Object... args) throws Exception
    {
        if (method.equals("hasCard"))
        {
            if (args.length == 0)
            {
                return new Boolean[] { this.hasCard() };
            }
            throw new IllegalArgumentException("bad argument (no args expected)");
        }
        else if (method.equals("readCard"))
        {
            if (args.length == 1 && args[0] instanceof String)
            {
                return new String[] { this.readCard((String) args[0]) };
            }
            throw new IllegalArgumentException("bad argument (string expected)");
        }
        else if (method.equals("writeCard"))
        {
            if (args.length == 2 && args[0] instanceof String && args[1] instanceof String)
            {
                return new Boolean[] { this.writeCard((String) args[0], (String) args[1]) };
            }
            throw new IllegalArgumentException("bad argument (string, string expected)");
        }
        throw new NoSuchMethodError();
    }
}
