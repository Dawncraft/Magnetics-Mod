package io.github.dawncraft.magnetics.item;

import java.util.List;
import java.util.UUID;

import javax.annotation.Nullable;

import io.github.dawncraft.magnetics.api.item.IItemCard;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.util.StringUtil;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * A magnet card that can generate a random id and also can be written by other mods.
 *
 * @author QingChenW
 */
public class ItemMagnetCard extends Item implements IItemCard
{
    public ItemMagnetCard(Properties properties)
    {
        super(properties.stacksTo(16));
    }

    @Override
    public int getMaxStackSize(ItemStack itemStack)
    {
        return itemStack.hasTag() ? 1 : super.getMaxStackSize(itemStack);
    }

    @Override
    public boolean doesSneakBypassUse(ItemStack stack, LevelReader level, BlockPos pos, Player player)
    {
        return true;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand)
    {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide)
        {
            CompoundTag existingTag = stack.getTag();
            if (existingTag == null || !existingTag.contains("UUID", Tag.TAG_STRING))
            {
                ItemStack newStack = new ItemStack(ModItems.MAGNET_CARD.get());
                CompoundTag nbt = existingTag != null ? existingTag.copy() : new CompoundTag();
                nbt.putString("UUID", UUID.randomUUID().toString());
                nbt.putString("Owner", player.getName().getString());
                nbt.putString("Text", "");
                nbt.put("Data", new CompoundTag());
                newStack.setTag(nbt);

                if (!player.getAbilities().instabuild)
                {
                    stack.shrink(1);
                }
                if (stack.isEmpty())
                {
                    return InteractionResultHolder.consume(newStack);
                }
                if (!player.getInventory().add(newStack.copy()))
                {
                    player.drop(newStack, false);
                }
                return InteractionResultHolder.consume(stack);
            }
        }
        return InteractionResultHolder.pass(stack);
    }

    /**
     * 实现了类似原版的HideFlags
     * 1为隐藏卡号
     * 2为隐藏所有者
     * 4为隐藏额外信息
     * 7为全部隐藏
     */
    @Override
    @OnlyIn(Dist.CLIENT)
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag)
    {
        if (stack.hasTag())
        {
            CompoundTag nbt = stack.getTag();
            int hideFlags = nbt.contains("CardHideFlags", Tag.TAG_ANY_NUMERIC) ? nbt.getInt("CardHideFlags") : 0;

            if ((hideFlags & 1) == 0)
            {
                String uuid = nbt.getString("UUID");
                if (!StringUtil.isNullOrEmpty(uuid))
                {
                    tooltip.add(Component.translatable(this.getDescriptionId() + ".desc.id", uuid).withStyle(ChatFormatting.GRAY));
                }
            }
            if ((hideFlags & 2) == 0)
            {
                String name = nbt.getString("Owner");
                if (!StringUtil.isNullOrEmpty(name))
                {
                    tooltip.add(Component.translatable(this.getDescriptionId() + ".desc.name", name).withStyle(ChatFormatting.GRAY));
                }
            }
            if ((hideFlags & 4) == 0)
            {
                String text = nbt.getString("Text");
                if (!StringUtil.isNullOrEmpty(text))
                {
                    tooltip.add(Component.translatable(this.getDescriptionId() + ".desc.text", text).withStyle(ChatFormatting.GRAY));
                }
            }
        }
        else
        {
            tooltip.add(Component.translatable(this.getDescriptionId() + ".desc.blank").withStyle(ChatFormatting.GRAY));
        }
    }

    @Override
    public String getData(ItemStack stack, String key)
    {
        if (stack.hasTag())
        {
            CompoundTag nbt = stack.getTag();
            if (key.equals("UUID") || key.equals("Owner") || key.equals("Text"))
            {
                return nbt.getString(key);
            }
            else if (key.equals("CardHideFlags"))
            {
                return String.valueOf(nbt.getInt(key));
            }
            else
            {
                return stack.getOrCreateTagElement("Data").getString(key);
            }
        }
        return null;
    }

    @Override
    public void setData(ItemStack stack, String key, String value)
    {
        CompoundTag nbt = stack.getOrCreateTag();
        if (key.equals("UUID") || key.equals("Owner"))
        {
            throw new IItemCard.WriteException("read-only");
        }
        else if (key.equals("Text"))
        {
            nbt.putString(key, value);
        }
        else if (key.equals("CardHideFlags"))
        {
            try
            {
                nbt.putInt(key, Integer.parseInt(value));
            }
            catch (NumberFormatException e)
            {
                throw new IItemCard.WriteException("invalid number");
            }
        }
        else
        {
            stack.getOrCreateTagElement("Data").putString(key, value);
        }
    }
}
