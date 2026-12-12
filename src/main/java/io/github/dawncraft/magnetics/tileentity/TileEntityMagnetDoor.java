package io.github.dawncraft.magnetics.tileentity;

import net.minecraft.core.BlockPos;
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
    protected void saveAdditional(CompoundTag compound)
    {
        super.saveAdditional(compound);
        if (!StringUtil.isNullOrEmpty(this.uuid))
        {
            compound.putString("UUID", this.uuid);
        }
    }

    @Override
    public void load(CompoundTag compound)
    {
        super.load(compound);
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
