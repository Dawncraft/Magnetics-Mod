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
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.container.Container;
import net.minecraft.inventory.container.INamedContainerProvider;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.nbt.INBT;
import net.minecraft.nbt.ListNBT;
import net.minecraft.nbt.StringNBT;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.play.server.SUpdateTileEntityPacket;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.Direction;
import net.minecraft.util.INameable;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.util.Constants;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.CapabilityItemHandler;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;

/**
 * POS terminal's tile entity
 *
 * @author QingChenW
 */
public class TileEntityPosTerminal extends TileEntity implements INamedContainerProvider, INameable
{
    public static final String DEVICE_NAME = "pos_terminal";
    public static final String[] METHOD_NAMES = { "hasCard", "readCard", "writeCard" };

    private ITextComponent customName;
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
    private final LazyOptional<IItemHandler> inventoryCap = LazyOptional.of(() -> this.inventory);

    public TileEntityPosTerminal()
    {
        super(ModTileEntities.POS_TERMINAL.get());
    }

    /**
     * 当POS机被刷卡时
     */
    public void onCardSwiped(PlayerEntity player, ItemStack stack)
    {
        player.level.playSound(null, this.getBlockPos(), ModSounds.BLOCK_POS_TERMINAL_SWIPE.get(), SoundCategory.BLOCKS, 1.0F, 1.0F);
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

    public void setCustomName(ITextComponent name)
    {
        this.customName = name;
        this.setChanged();
    }

    @Override
    public ITextComponent getName()
    {
        return this.customName != null ? this.customName : new TranslationTextComponent("container.magnetics.pos_terminal");
    }

    @Override
    public ITextComponent getDisplayName()
    {
        return this.getName();
    }

    @Nullable
    @Override
    public ITextComponent getCustomName()
    {
        return this.customName;
    }

    @Nullable
    @Override
    public Container createMenu(int windowId, PlayerInventory playerInventory, PlayerEntity player)
    {
        return new ContainerPosTerminal(windowId, playerInventory, this);
    }

    private CompoundNBT writeSyncData(CompoundNBT tag)
    {
        tag.put("Last", this.lastCard.save(new CompoundNBT()));
        tag.putString("Connect", this.connected);
        ListNBT list = new ListNBT();
        for (String s : this.computerList)
        {
            list.add(StringNBT.valueOf(s));
        }
        tag.put("List", list);
        return tag;
    }

    private void readSyncData(CompoundNBT tag)
    {
        this.lastCard = ItemStack.of(tag.getCompound("Last"));
        this.connected = tag.getString("Connect");
        ListNBT list = tag.getList("List", Constants.NBT.TAG_STRING);
        this.computerList.clear();
        for (INBT tagString : list)
        {
            this.computerList.add(tagString.getAsString());
        }
    }

    @Override
    public CompoundNBT getUpdateTag()
    {
        CompoundNBT tag = this.save(new CompoundNBT());
        return this.writeSyncData(tag);
    }

    @Override
    public void handleUpdateTag(BlockState state, CompoundNBT tag)
    {
        this.load(state, tag);
        this.readSyncData(tag);
    }

    @Nullable
    @Override
    public SUpdateTileEntityPacket getUpdatePacket()
    {
        return new SUpdateTileEntityPacket(this.getBlockPos(), 0, this.writeSyncData(new CompoundNBT()));
    }

    @Override
    public void onDataPacket(NetworkManager manager, SUpdateTileEntityPacket packet)
    {
        this.readSyncData(packet.getTag());
    }

    public void sendUpdatePacket()
    {
        if (this.level != null && !this.level.isClientSide)
        {
            BlockState state = this.getBlockState();
            this.level.sendBlockUpdated(this.getBlockPos(), state, state, Constants.BlockFlags.BLOCK_UPDATE);
        }
    }

    @Nonnull
    @Override
    public <T> LazyOptional<T> getCapability(@Nonnull Capability<T> capability, @Nullable Direction facing)
    {
        if (capability == CapabilityItemHandler.ITEM_HANDLER_CAPABILITY)
        {
            return this.inventoryCap.cast();
        }
        return super.getCapability(capability, facing);
    }

    @Override
    protected void invalidateCaps()
    {
        super.invalidateCaps();
        this.inventoryCap.invalidate();
    }

    @Override
    public void load(BlockState state, CompoundNBT tag)
    {
        super.load(state, tag);
        if (tag.contains("CustomName", Constants.NBT.TAG_STRING))
        {
            this.customName = ITextComponent.Serializer.fromJson(tag.getString("CustomName"));
        }
        this.inventory.deserializeNBT(tag.getCompound("Inventory"));
        this.lastCard = ItemStack.of(tag.getCompound("Last"));
        this.connected = tag.getString("Connect");
    }

    @Override
    public CompoundNBT save(CompoundNBT tag)
    {
        super.save(tag);
        if (this.customName != null)
        {
            tag.putString("CustomName", ITextComponent.Serializer.toJson(this.customName));
        }
        tag.put("Inventory", this.inventory.serializeNBT());
        tag.put("Last", this.lastCard.save(new CompoundNBT()));
        tag.putString("Connect", this.connected);
        return tag;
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
