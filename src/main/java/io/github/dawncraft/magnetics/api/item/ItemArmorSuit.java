package io.github.dawncraft.magnetics.api.item;

import java.util.List;

import javax.annotation.Nullable;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * Armor item suit
 *
 * @author QingChenW
 */
public class ItemArmorSuit extends ArmorItem
{
    public ItemArmorSuit(ArmorMaterial material, ArmorItem.Type type, Properties properties)
    {
        super(material, type, properties);
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag)
    {
        tooltip.add(Component.translatable("item.suit_effect").withStyle(ChatFormatting.GRAY));
        int count = getArmorCount(Minecraft.getInstance().player, this.getMaterial());
        ChatFormatting formatCode = count < 4 ? ChatFormatting.DARK_GRAY : ChatFormatting.GREEN;
        tooltip.add(Component.literal(" ").append(
                Component.translatable("item.armor." + this.getMaterial().getName() + ".suit_effect", count).withStyle(formatCode)));
    }

    public static int getArmorCount(@Nullable Player player, ArmorMaterial material)
    {
        int count = 0;
        if (player != null)
        {
            for (ItemStack stack : player.getArmorSlots())
            {
                Item item = stack.getItem();
                if (item instanceof ArmorItem && ((ArmorItem) item).getMaterial() == material)
                {
                    ++count;
                }
            }
        }
        return count;
    }
}
