package io.github.dawncraft.magnetics.tileentity;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import io.github.dawncraft.magnetics.ConfigLoader;
import io.github.dawncraft.magnetics.api.recipe.LightningStrikeRecipeManager;
import io.github.dawncraft.magnetics.container.ContainerLightningArrester;
import io.github.dawncraft.magnetics.event.EventListener;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.Nameable;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.items.ItemStackHandler;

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
            IEnergyStorage storage = stack.getCapability(Capabilities.EnergyStorage.ITEM);
            return storage != null && storage.canReceive() && storage.getMaxEnergyStored() > 0;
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

    public TileEntityLightningArrester(BlockPos pos, BlockState state)
    {
        super(ModTileEntities.LIGHTNING_ARRESTER.get(), pos, state);
    }

    public ItemStackHandler getInventory()
    {
        return this.inventory;
    }

    @Override
    public void setLevel(Level level)
    {
        super.setLevel(level);
        EventListener.registerArrester(this);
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

        int remaining = strikeEnergy;

        // 1. Charge Forge/NeoForge Energy capable item inside the slot first
        if (!stack.isEmpty())
        {
            IEnergyStorage storage = stack.getCapability(Capabilities.EnergyStorage.ITEM);
            if (storage != null && storage.canReceive())
            {
                int before = remaining;
                for (int i = 0; i < 1000 && remaining > 0; ++i)
                {
                    int received = storage.receiveEnergy(remaining, false);
                    if (received <= 0)
                    {
                        break;
                    }
                    remaining -= received;
                }
                if (remaining < before)
                {
                    this.inventory.setStackInSlot(0, stack);
                    this.setChanged();
                }
            }
        }

        // 2. Push any remaining Energy into adjacent FE receivers (starting downward)
        if (remaining > 0 && this.level != null)
        {
            for (Direction dir : Direction.values())
            {
                if (remaining <= 0)
                {
                    break;
                }
                BlockPos neighborPos = this.worldPosition.relative(dir);
                IEnergyStorage storage = this.level.getCapability(Capabilities.EnergyStorage.BLOCK, neighborPos, dir.getOpposite());
                if (storage != null && storage.canReceive())
                {
                    for (int i = 0; i < 1000 && remaining > 0; ++i)
                    {
                        int received = storage.receiveEnergy(remaining, false);
                        if (received <= 0)
                        {
                            break;
                        }
                        remaining -= received;
                    }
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
    }
}
