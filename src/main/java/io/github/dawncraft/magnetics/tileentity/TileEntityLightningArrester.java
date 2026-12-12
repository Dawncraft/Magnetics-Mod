package io.github.dawncraft.magnetics.tileentity;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import io.github.dawncraft.magnetics.ConfigLoader;
import io.github.dawncraft.magnetics.api.recipe.LightningStrikeRecipeManager;
import io.github.dawncraft.magnetics.container.ContainerLightningArrester;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.container.Container;
import net.minecraft.inventory.container.INamedContainerProvider;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.Direction;
import net.minecraft.util.INameable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.util.Constants;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.energy.CapabilityEnergy;
import net.minecraftforge.items.CapabilityItemHandler;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;

/**
 * Lightning arrester's tile entity
 *
 * @author QingChenW
 */
public class TileEntityLightningArrester extends TileEntity implements INamedContainerProvider, INameable
{
    private ITextComponent customName;
    private final ItemStackHandler inventory = new ItemStackHandler(1)
    {
        @Override
        public boolean isItemValid(int slot, @Nonnull ItemStack stack)
        {
            if (LightningStrikeRecipeManager.getInstance().hasRecipe(stack.getItem()))
            {
                return true;
            }
            return stack.getCapability(CapabilityEnergy.ENERGY)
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

    public TileEntityLightningArrester()
    {
        super(ModTileEntities.LIGHTNING_ARRESTER.get());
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
            stack.getCapability(CapabilityEnergy.ENERGY).ifPresent(storage -> {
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
                TileEntity neighbor = this.level.getBlockEntity(neighborPos);
                if (neighbor != null)
                {
                    neighbor.getCapability(CapabilityEnergy.ENERGY, dir.getOpposite()).ifPresent(storage -> {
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

    public void setCustomName(ITextComponent name)
    {
        this.customName = name;
        this.setChanged();
    }

    @Override
    public ITextComponent getName()
    {
        return this.customName != null ? this.customName : new TranslationTextComponent("container.magnetics.lightning_arrester");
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
        return new ContainerLightningArrester(windowId, playerInventory, this);
    }

    @Nonnull
    @Override
    public <T> LazyOptional<T> getCapability(@Nonnull Capability<T> capability, @Nullable Direction facing)
    {
        if (capability == CapabilityItemHandler.ITEM_HANDLER_CAPABILITY && facing != Direction.DOWN)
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
        return tag;
    }
}
