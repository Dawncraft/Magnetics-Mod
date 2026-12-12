package io.github.dawncraft.magnetics.tileentity;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import io.github.dawncraft.magnetics.ConfigLoader;
import io.github.dawncraft.magnetics.api.recipe.LightningStrikeRecipeManager;
import io.github.dawncraft.magnetics.container.ContainerLightningArrester;
import io.github.dawncraft.magnetics.event.EventListener;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.Nameable;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;

/**
 * Lightning arrester's block entity
 *
 * @author QingChenW
 */
public class TileEntityLightningArrester extends BlockEntity implements MenuProvider, Nameable
{
    private Component customName;
    private final ItemStackHandler inventory = new ItemStackHandler(1)
    {
        @Override
        public boolean isItemValid(int slot, @Nonnull ItemStack stack)
        {
            if (LightningStrikeRecipeManager.getInstance().hasRecipe(stack.getItem()))
            {
                return true;
            }
            return stack.getCapability(ForgeCapabilities.ENERGY)
                    .map(storage -> storage.canReceive() && storage.getMaxEnergyStored() > 0)
                    .orElse(false);
        }

        @Override
        public int getSlotLimit(int slot)
        {
            return 1;
        }

        @Override
        protected void onContentsChanged(int slot)
        {
            TileEntityLightningArrester.this.setChanged();
        }
    };
    private final LazyOptional<IItemHandler> inventoryCap = LazyOptional.of(() -> this.inventory);

    public TileEntityLightningArrester(BlockPos pos, BlockState state)
    {
        super(ModTileEntities.LIGHTNING_ARRESTER.get(), pos, state);
    }

    @Override
    public void onLoad()
    {
        super.onLoad();
        EventListener.registerArrester(this);
    }

    @Override
    public void setRemoved()
    {
        EventListener.unregisterArrester(this);
        super.setRemoved();
    }

    @Override
    public void onChunkUnloaded()
    {
        EventListener.unregisterArrester(this);
        super.onChunkUnloaded();
    }

    public void lightningStrike()
    {
        ItemStack stack = this.inventory.getStackInSlot(0);
        if (!stack.isEmpty() && LightningStrikeRecipeManager.getInstance().hasRecipe(stack.getItem()))
        {
            this.inventory.setStackInSlot(0, LightningStrikeRecipeManager.getInstance().getResult(stack));
            this.setChanged();
            return;
        }

        int strikeEnergy = ConfigLoader.lightningStrikeEnergy();
        if (strikeEnergy <= 0)
        {
            return;
        }

        int[] remaining = new int[] { strikeEnergy };

        // 1. Charge Forge Energy capable item inside the slot first
        if (!stack.isEmpty())
        {
            stack.getCapability(ForgeCapabilities.ENERGY).ifPresent(storage -> {
                if (storage.canReceive())
                {
                    int before = remaining[0];
                    for (int i = 0; i < 1000 && remaining[0] > 0; ++i)
                    {
                        int received = storage.receiveEnergy(remaining[0], false);
                        if (received <= 0)
                        {
                            break;
                        }
                        remaining[0] -= received;
                    }
                    if (remaining[0] < before)
                    {
                        this.inventory.setStackInSlot(0, stack);
                        this.setChanged();
                    }
                }
            });
        }

        // 2. Push any remaining Forge Energy into adjacent FE receivers (starting downward)
        if (remaining[0] > 0 && this.level != null)
        {
            for (Direction dir : Direction.values())
            {
                if (remaining[0] <= 0)
                {
                    break;
                }
                BlockPos neighborPos = this.worldPosition.relative(dir);
                BlockEntity neighbor = this.level.getBlockEntity(neighborPos);
                if (neighbor != null)
                {
                    neighbor.getCapability(ForgeCapabilities.ENERGY, dir.getOpposite()).ifPresent(storage -> {
                        if (storage.canReceive())
                        {
                            for (int i = 0; i < 1000 && remaining[0] > 0; ++i)
                            {
                                int received = storage.receiveEnergy(remaining[0], false);
                                if (received <= 0)
                                {
                                    break;
                                }
                                remaining[0] -= received;
                            }
                        }
                    });
                }
            }
        }
    }

    public void setCustomName(Component name)
    {
        this.customName = name;
        this.setChanged();
    }

    @Override
    public Component getName()
    {
        return this.customName != null ? this.customName : Component.translatable("container.magnetics.lightning_arrester");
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
        return new ContainerLightningArrester(windowId, playerInventory, this);
    }

    @Nonnull
    @Override
    public <T> LazyOptional<T> getCapability(@Nonnull Capability<T> capability, @Nullable Direction facing)
    {
        if (capability == ForgeCapabilities.ITEM_HANDLER && facing != Direction.DOWN)
        {
            return this.inventoryCap.cast();
        }
        return super.getCapability(capability, facing);
    }

    @Override
    public void invalidateCaps()
    {
        super.invalidateCaps();
        this.inventoryCap.invalidate();
    }

    @Override
    public void load(CompoundTag tag)
    {
        super.load(tag);
        if (tag.contains("CustomName", Tag.TAG_STRING))
        {
            this.customName = Component.Serializer.fromJson(tag.getString("CustomName"));
        }
        this.inventory.deserializeNBT(tag.getCompound("Inventory"));
    }

    @Override
    protected void saveAdditional(CompoundTag tag)
    {
        super.saveAdditional(tag);
        if (this.customName != null)
        {
            tag.putString("CustomName", Component.Serializer.toJson(this.customName));
        }
        tag.put("Inventory", this.inventory.serializeNBT());
    }
}
