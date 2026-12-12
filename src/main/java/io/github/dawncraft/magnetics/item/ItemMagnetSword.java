package io.github.dawncraft.magnetics.item;

import io.github.dawncraft.magnetics.util.Utils;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.IItemTier;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Rarity;
import net.minecraft.item.SwordItem;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.util.NonNullList;

/**
 * Magnet sword
 *
 * @author QingChenW
 */
public class ItemMagnetSword extends SwordItem
{
    public ItemMagnetSword(IItemTier tier, int attackDamageModifier, float attackSpeedModifier, Properties properties)
    {
        super(tier, attackDamageModifier, attackSpeedModifier, properties);
    }

    @Override
    public String getDescriptionId(ItemStack stack)
    {
        return super.getDescriptionId(stack) + (this.isPowered(stack) ? ".powered" : "");
    }

    @Override
    public Rarity getRarity(ItemStack stack)
    {
        if (this.isPowered(stack))
        {
            return Rarity.EPIC;
        }
        return super.getRarity(stack);
    }

    @Override
    public boolean isFoil(ItemStack stack)
    {
        return this.isPowered(stack) || super.isFoil(stack);
    }

    @Override
    public void fillItemCategory(ItemGroup group, NonNullList<ItemStack> items)
    {
        if (this.allowdedIn(group))
        {
            items.add(new ItemStack(this));
            ItemStack stack = new ItemStack(this);
            stack.getOrCreateTag().putBoolean("isPowered", true);
            items.add(stack);
        }
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker)
    {
        super.hurtEnemy(stack, target, attacker);
        if (this.isPowered(stack) && !target.level.isClientSide)
        {
            Utils.summonLightningBoltAt(attacker, target.level, target.getX(), target.getY(), target.getZ());
        }
        return true;
    }

    private boolean isPowered(ItemStack stack)
    {
        if (stack.hasTag())
        {
            CompoundNBT nbt = stack.getTag();
            return nbt.getBoolean("isPowered");
        }
        return false;
    }
}
