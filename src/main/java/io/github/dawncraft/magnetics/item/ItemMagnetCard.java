package io.github.dawncraft.magnetics.item;

import java.util.List;
import java.util.UUID;

import io.github.dawncraft.magnetics.api.item.IItemCard;
import io.github.dawncraft.magnetics.component.MagnetCardData;
import io.github.dawncraft.magnetics.component.ModDataComponents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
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

    public static boolean hasCardData(ItemStack stack)
    {
        return stack.has(ModDataComponents.CARD_DATA.get());
    }

    @Override
    public int getMaxStackSize(ItemStack itemStack)
    {
        return hasCardData(itemStack) ? 1 : super.getMaxStackSize(itemStack);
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
            MagnetCardData existing = stack.get(ModDataComponents.CARD_DATA.get());
            if (existing == null || !existing.hasUuid())
            {
                ItemStack newStack = new ItemStack(ModItems.MAGNET_CARD.get());
                MagnetCardData base = existing != null ? existing : MagnetCardData.EMPTY;
                MagnetCardData initialized = base.initialized(UUID.randomUUID().toString(), player.getName().getString());
                newStack.set(ModDataComponents.CARD_DATA.get(), initialized);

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
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag)
    {
        MagnetCardData cardData = stack.get(ModDataComponents.CARD_DATA.get());
        if (cardData != null)
        {
            int hideFlags = cardData.hideFlags();

            if ((hideFlags & 1) == 0)
            {
                String uuid = cardData.uuid();
                if (!StringUtil.isNullOrEmpty(uuid))
                {
                    tooltip.add(Component.translatable(this.getDescriptionId() + ".desc.id", uuid).withStyle(ChatFormatting.GRAY));
                }
            }
            if ((hideFlags & 2) == 0)
            {
                String name = cardData.owner();
                if (!StringUtil.isNullOrEmpty(name))
                {
                    tooltip.add(Component.translatable(this.getDescriptionId() + ".desc.name", name).withStyle(ChatFormatting.GRAY));
                }
            }
            if ((hideFlags & 4) == 0)
            {
                String text = cardData.text();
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
        MagnetCardData cardData = stack.get(ModDataComponents.CARD_DATA.get());
        if (cardData != null)
        {
            if (key.equals("UUID"))
            {
                return cardData.uuid();
            }
            else if (key.equals("Owner"))
            {
                return cardData.owner();
            }
            else if (key.equals("Text"))
            {
                return cardData.text();
            }
            else if (key.equals("CardHideFlags"))
            {
                return String.valueOf(cardData.hideFlags());
            }
            else
            {
                return cardData.data().getOrDefault(key, "");
            }
        }
        return null;
    }

    @Override
    public void setData(ItemStack stack, String key, String value)
    {
        MagnetCardData cardData = stack.getOrDefault(ModDataComponents.CARD_DATA.get(), MagnetCardData.EMPTY);
        if (key.equals("UUID") || key.equals("Owner"))
        {
            throw new IItemCard.WriteException("read-only");
        }
        else if (key.equals("Text"))
        {
            stack.set(ModDataComponents.CARD_DATA.get(), cardData.withText(value));
        }
        else if (key.equals("CardHideFlags"))
        {
            try
            {
                stack.set(ModDataComponents.CARD_DATA.get(), cardData.withHideFlags(Integer.parseInt(value)));
            }
            catch (NumberFormatException e)
            {
                throw new IItemCard.WriteException("invalid number");
            }
        }
        else
        {
            stack.set(ModDataComponents.CARD_DATA.get(), cardData.withCustomEntry(key, value));
        }
    }
}
