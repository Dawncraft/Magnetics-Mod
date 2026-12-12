package io.github.dawncraft.magnetics.item;

import io.github.dawncraft.magnetics.util.Utils;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;

/**
 * Magnet sword
 *
 * @author QingChenW
 */
public class ItemMagnetSword extends SwordItem
{
    public ItemMagnetSword(Tier tier, int attackDamageModifier, float attackSpeedModifier, Properties properties)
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
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker)
    {
        super.hurtEnemy(stack, target, attacker);
        if (this.isPowered(stack) && !target.level().isClientSide)
        {
            Utils.summonLightningBoltAt(attacker, target.level(), target.getX(), target.getY(), target.getZ());
        }
        return true;
    }

    public boolean isPowered(ItemStack stack)
    {
        if (stack.hasTag())
        {
            CompoundTag nbt = stack.getTag();
            return nbt.getBoolean("isPowered");
        }
        return false;
    }
}
