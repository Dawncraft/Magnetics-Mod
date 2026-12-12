package io.github.dawncraft.magnetics.item;

import java.util.List;

import javax.annotation.Nullable;

import io.github.dawncraft.magnetics.block.ModBlocks;
import io.github.dawncraft.magnetics.component.ModDataComponents;
import io.github.dawncraft.magnetics.tileentity.TileEntityMagnetDoor;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.util.StringUtil;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DoubleHighBlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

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
        if (!level.isClientSide)
        {
            String uuid = stack.get(ModDataComponents.DOOR_LOCK_UUID.get());
            if (!StringUtil.isNullOrEmpty(uuid))
            {
                BlockEntity blockEntity = level.getBlockEntity(pos);
                if (blockEntity instanceof TileEntityMagnetDoor door)
                {
                    door.setUUID(uuid);
                    return true;
                }
            }
        }
        return updated;
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag)
    {
        String uuid = stack.get(ModDataComponents.DOOR_LOCK_UUID.get());
        if (!StringUtil.isNullOrEmpty(uuid))
        {
            tooltip.add(Component.translatable(this.getDescriptionId() + ".desc", uuid).withStyle(ChatFormatting.GRAY));
        }
    }
}
