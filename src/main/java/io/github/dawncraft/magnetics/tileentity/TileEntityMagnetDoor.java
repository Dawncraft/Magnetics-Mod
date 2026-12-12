package io.github.dawncraft.magnetics.tileentity;

import net.minecraft.block.BlockState;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.StringUtils;
import net.minecraftforge.common.util.Constants;

/**
 * Magnet door's tile entity
 *
 * @author QingChenW
 */
public class TileEntityMagnetDoor extends TileEntity
{
    private String uuid;

    public TileEntityMagnetDoor()
    {
        super(ModTileEntities.MAGNET_DOOR.get());
    }

    @Override
    public CompoundNBT save(CompoundNBT compound)
    {
        super.save(compound);
        if (!StringUtils.isNullOrEmpty(this.uuid))
        {
            compound.putString("UUID", this.uuid);
        }
        return compound;
    }

    @Override
    public void load(BlockState state, CompoundNBT compound)
    {
        super.load(state, compound);
        if (compound.contains("UUID", Constants.NBT.TAG_STRING))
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
        return !StringUtils.isNullOrEmpty(this.getUUID());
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
