package io.github.dawncraft.magnetics.api.item;

import java.util.List;

import javax.annotation.Nullable;

import io.github.dawncraft.magnetics.client.ClientHooks;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.neoforged.fml.loading.FMLEnvironment;

/**
 * Armor item suit
 *
 * @author QingChenW
 */
public class ItemArmorSuit extends ArmorItem
{
    public ItemArmorSuit(Holder<ArmorMaterial> material, ArmorItem.Type type, Properties properties)
    {
        super(material, type, properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag)
    {
        tooltip.add(Component.translatable("item.suit_effect").withStyle(ChatFormatting.GRAY));
        Player player = FMLEnvironment.dist.isClient() ? ClientHooks.getClientPlayer() : null;
        int count = getArmorCount(player, this.getMaterial());
        ChatFormatting formatCode = count < 4 ? ChatFormatting.DARK_GRAY : ChatFormatting.GREEN;
        String materialName = this.getMaterial().unwrapKey()
                .map(key -> key.location().toString())
                .orElse("magnetics:magnet");
        tooltip.add(Component.literal(" ").append(
                Component.translatable("item.armor." + materialName + ".suit_effect", count).withStyle(formatCode)));
    }

    public static int getArmorCount(@Nullable Player player, Holder<ArmorMaterial> material)
    {
        int count = 0;
        if (player != null)
        {
            for (ItemStack stack : player.getArmorSlots())
            {
                Item item = stack.getItem();
                if (item instanceof ArmorItem armorItem && armorItem.getMaterial().equals(material))
                {
                    ++count;
                }
            }
        }
        return count;
    }
}
