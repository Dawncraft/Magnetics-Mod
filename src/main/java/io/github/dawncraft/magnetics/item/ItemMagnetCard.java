package io.github.dawncraft.magnetics.item;

import java.util.List;
import java.util.UUID;

import javax.annotation.Nullable;

import io.github.dawncraft.magnetics.api.item.IItemCard;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.StringUtils;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.IWorldReader;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.common.util.Constants;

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
    public int getItemStackLimit(ItemStack itemStack)
    {
        return itemStack.hasTag() ? 1 : super.getItemStackLimit(itemStack);
    }

    @Override
    public boolean doesSneakBypassUse(ItemStack stack, IWorldReader world, BlockPos pos, PlayerEntity player)
    {
        return true;
    }

    @Override
    public ActionResult<ItemStack> use(World world, PlayerEntity player, Hand hand)
    {
        ItemStack stack = player.getItemInHand(hand);
        if (!world.isClientSide)
        {
            CompoundNBT existingTag = stack.getTag();
            if (existingTag == null || !existingTag.contains("UUID", Constants.NBT.TAG_STRING))
            {
                ItemStack newStack = new ItemStack(ModItems.MAGNET_CARD.get());
                CompoundNBT nbt = existingTag != null ? existingTag.copy() : new CompoundNBT();
                nbt.putString("UUID", UUID.randomUUID().toString());
                nbt.putString("Owner", player.getName().getString());
                nbt.putString("Text", "");
                nbt.put("Data", new CompoundNBT());
                newStack.setTag(nbt);

                if (!player.abilities.instabuild)
                {
                    stack.shrink(1);
                }
                if (stack.isEmpty())
                {
                    return ActionResult.consume(newStack);
                }
                if (!player.inventory.add(newStack.copy()))
                {
                    player.drop(newStack, false);
                }
                return ActionResult.consume(stack);
            }
        }
        return ActionResult.pass(stack);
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
    public void appendHoverText(ItemStack stack, @Nullable World world, List<ITextComponent> tooltip, ITooltipFlag flag)
    {
        if (stack.hasTag())
        {
            CompoundNBT nbt = stack.getTag();
            int hideFlags = nbt.contains("CardHideFlags", Constants.NBT.TAG_ANY_NUMERIC) ? nbt.getInt("CardHideFlags") : 0;

            if ((hideFlags & 1) == 0)
            {
                String uuid = nbt.getString("UUID");
                if (!StringUtils.isNullOrEmpty(uuid))
                {
                    tooltip.add(new TranslationTextComponent(this.getDescriptionId() + ".desc.id", uuid).withStyle(TextFormatting.GRAY));
                }
            }
            if ((hideFlags & 2) == 0)
            {
                String name = nbt.getString("Owner");
                if (!StringUtils.isNullOrEmpty(name))
                {
                    tooltip.add(new TranslationTextComponent(this.getDescriptionId() + ".desc.name", name).withStyle(TextFormatting.GRAY));
                }
            }
            if ((hideFlags & 4) == 0)
            {
                String text = nbt.getString("Text");
                if (!StringUtils.isNullOrEmpty(text))
                {
                    tooltip.add(new TranslationTextComponent(this.getDescriptionId() + ".desc.text", text).withStyle(TextFormatting.GRAY));
                }
            }
        }
        else
        {
            tooltip.add(new TranslationTextComponent(this.getDescriptionId() + ".desc.blank").withStyle(TextFormatting.GRAY));
        }
    }

    @Override
    public String getData(ItemStack stack, String key)
    {
        if (stack.hasTag())
        {
            CompoundNBT nbt = stack.getTag();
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
        CompoundNBT nbt = stack.getOrCreateTag();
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
