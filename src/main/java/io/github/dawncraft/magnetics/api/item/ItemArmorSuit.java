package io.github.dawncraft.magnetics.api.item;

import java.util.List;

import javax.annotation.Nullable;

import net.minecraft.client.Minecraft;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.IArmorMaterial;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * Armor item suit
 *
 * @author QingChenW
 */
public class ItemArmorSuit extends ArmorItem
{
    public ItemArmorSuit(IArmorMaterial material, EquipmentSlotType equipmentSlot, Properties properties)
    {
        super(material, equipmentSlot, properties);
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void appendHoverText(ItemStack stack, @Nullable World world, List<ITextComponent> tooltip, ITooltipFlag flag)
    {
        tooltip.add(new TranslationTextComponent("item.suit_effect").withStyle(TextFormatting.GRAY));
        int count = getArmorCount(Minecraft.getInstance().player, this.getMaterial());
        TextFormatting formatCode = count < 4 ? TextFormatting.DARK_GRAY : TextFormatting.GREEN;
        tooltip.add(new StringTextComponent(" ").append(
                new TranslationTextComponent("item.armor." + this.getMaterial().getName() + ".suit_effect", count).withStyle(formatCode)));
    }

    public static int getArmorCount(@Nullable PlayerEntity player, IArmorMaterial material)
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
