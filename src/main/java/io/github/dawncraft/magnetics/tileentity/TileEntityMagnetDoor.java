package io.github.dawncraft.magnetics.tileentity;

import io.github.dawncraft.magnetics.component.ModDataComponents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.util.StringUtil;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Magnet door's block entity
 *
 * @author QingChenW
 */
public class TileEntityMagnetDoor extends BlockEntity
{
    private String uuid;

    public TileEntityMagnetDoor(BlockPos pos, BlockState state)
    {
        super(ModTileEntities.MAGNET_DOOR.get(), pos, state);
    }

    @Override
    protected void applyImplicitComponents(BlockEntity.DataComponentInput componentInput)
    {
        super.applyImplicitComponents(componentInput);
        String lockedUuid = componentInput.get(ModDataComponents.DOOR_LOCK_UUID.get());
        if (!StringUtil.isNullOrEmpty(lockedUuid))
        {
            this.uuid = lockedUuid;
        }
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder components)
    {
        super.collectImplicitComponents(components);
        if (!StringUtil.isNullOrEmpty(this.uuid))
        {
            components.set(ModDataComponents.DOOR_LOCK_UUID.get(), this.uuid);
        }
    }

    @Override
    public void removeComponentsFromTag(CompoundTag tag)
    {
        tag.remove("UUID");
    }

    @Override
    protected void saveAdditional(CompoundTag compound, HolderLookup.Provider registries)
    {
        super.saveAdditional(compound, registries);
        if (!StringUtil.isNullOrEmpty(this.uuid))
        {
            compound.putString("UUID", this.uuid);
        }
    }

    @Override
    protected void loadAdditional(CompoundTag compound, HolderLookup.Provider registries)
    {
        super.loadAdditional(compound, registries);
        if (compound.contains("UUID", Tag.TAG_STRING))
        {
            this.uuid = compound.getString("UUID");
        }
        else
        {
            this.uuid = null;
        }
    }

    public boolean isLocked()
    {
        return !StringUtil.isNullOrEmpty(this.getUUID());
    }

    public String getUUID()
    {
        return this.uuid;
    }

    public void setUUID(String uuid)
    {
        this.uuid = uuid;
        this.setChanged();
    }

    public void resetUUID()
    {
        this.setUUID(null);
    }
}
