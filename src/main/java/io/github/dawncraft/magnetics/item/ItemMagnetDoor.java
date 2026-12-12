package io.github.dawncraft.magnetics.item;

import java.util.List;

import javax.annotation.Nullable;

import io.github.dawncraft.magnetics.block.ModBlocks;
import io.github.dawncraft.magnetics.tileentity.TileEntityMagnetDoor;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.util.StringUtil;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DoubleHighBlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * Magnet door
 *
 * @author QingChenW
 */
public class ItemMagnetDoor extends DoubleHighBlockItem
{
    public ItemMagnetDoor(Properties properties)
    {
        super(ModBlocks.MAGNET_DOOR.get(), properties);
    }

    @Override
    protected boolean updateCustomBlockEntityTag(BlockPos pos, Level level, @Nullable Player player, ItemStack stack, BlockState state)
    {
        boolean updated = super.updateCustomBlockEntityTag(pos, level, player, stack, state);
        if (!level.isClientSide && stack.hasTag())
        {
            CompoundTag nbt = stack.getTag();
            if (nbt.contains("UUID", Tag.TAG_STRING))
            {
                BlockEntity blockEntity = level.getBlockEntity(pos);
                if (blockEntity instanceof TileEntityMagnetDoor)
                {
                    ((TileEntityMagnetDoor) blockEntity).setUUID(nbt.getString("UUID"));
                    return true;
                }
            }
        }
        return updated;
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag)
    {
        if (stack.hasTag())
        {
            CompoundTag nbt = stack.getTag();
            String uuid = nbt.getString("UUID");
            if (!StringUtil.isNullOrEmpty(uuid))
            {
                tooltip.add(Component.translatable(this.getDescriptionId() + ".desc", uuid).withStyle(ChatFormatting.GRAY));
            }
        }
    }
}
