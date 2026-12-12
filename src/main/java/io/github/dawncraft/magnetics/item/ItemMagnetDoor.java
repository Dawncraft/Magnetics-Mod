package io.github.dawncraft.magnetics.item;

import java.util.List;

import javax.annotation.Nullable;

import io.github.dawncraft.magnetics.block.ModBlocks;
import io.github.dawncraft.magnetics.tileentity.TileEntityMagnetDoor;
import net.minecraft.block.BlockState;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.TallBlockItem;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.StringUtils;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.common.util.Constants;

/**
 * Magnet door
 *
 * @author QingChenW
 */
public class ItemMagnetDoor extends TallBlockItem
{
    public ItemMagnetDoor(Properties properties)
    {
        super(ModBlocks.MAGNET_DOOR.get(), properties);
    }

    @Override
    protected boolean updateCustomBlockEntityTag(BlockPos pos, World world, @Nullable PlayerEntity player, ItemStack stack, BlockState state)
    {
        boolean updated = super.updateCustomBlockEntityTag(pos, world, player, stack, state);
        if (!world.isClientSide && stack.hasTag())
        {
            CompoundNBT nbt = stack.getTag();
            if (nbt.contains("UUID", Constants.NBT.TAG_STRING))
            {
                TileEntity tileEntity = world.getBlockEntity(pos);
                if (tileEntity instanceof TileEntityMagnetDoor)
                {
                    ((TileEntityMagnetDoor) tileEntity).setUUID(nbt.getString("UUID"));
                    return true;
                }
            }
        }
        return updated;
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void appendHoverText(ItemStack stack, @Nullable World world, List<ITextComponent> tooltip, ITooltipFlag flag)
    {
        if (stack.hasTag())
        {
            CompoundNBT nbt = stack.getTag();
            String uuid = nbt.getString("UUID");
            if (!StringUtils.isNullOrEmpty(uuid))
            {
                tooltip.add(new TranslationTextComponent(this.getDescriptionId() + ".desc", uuid).withStyle(TextFormatting.GRAY));
            }
        }
    }
}
