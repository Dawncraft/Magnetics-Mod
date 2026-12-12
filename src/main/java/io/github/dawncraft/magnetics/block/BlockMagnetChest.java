package io.github.dawncraft.magnetics.block;

import io.github.dawncraft.magnetics.tileentity.ModTileEntities;
import io.github.dawncraft.magnetics.tileentity.TileEntityMagnetChest;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.ChestBlock;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.ItemEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockReader;
import net.minecraft.world.World;
import net.minecraftforge.common.ToolType;

/**
 * A magnet chest which can attract items around it.
 *
 * @author QingChenW
 **/
public class BlockMagnetChest extends ChestBlock
{
    public BlockMagnetChest()
    {
        super(AbstractBlock.Properties.of(Material.WOOD)
                .strength(2.5F)
                .sound(SoundType.WOOD)
                .harvestTool(ToolType.AXE)
                .harvestLevel(0),
                () -> ModTileEntities.MAGNET_CHEST.get());
    }

    @Override
    public TileEntity newBlockEntity(IBlockReader worldIn)
    {
        return new TileEntityMagnetChest();
    }

    @Override
    public void entityInside(BlockState state, World world, BlockPos pos, Entity entity)
    {
        if (!world.isClientSide && entity.isAlive())
        {
            if (entity instanceof ItemEntity)
            {
                TileEntity tileEntity = world.getBlockEntity(pos);
                if (tileEntity instanceof TileEntityMagnetChest)
                {
                    ((TileEntityMagnetChest) tileEntity).insertStackFromEntity((ItemEntity) entity);
                }
            }
        }
    }
}
