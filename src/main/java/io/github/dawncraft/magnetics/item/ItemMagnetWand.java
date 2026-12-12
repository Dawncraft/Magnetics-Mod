package io.github.dawncraft.magnetics.item;

import io.github.dawncraft.magnetics.util.Utils;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.Tier;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

/**
 * Magnet wand
 *
 * @author QingChenW
 */
public class ItemMagnetWand extends ItemWand
{
    public ItemMagnetWand(Tier tier, Properties properties)
    {
        super(tier, properties);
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
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand)
    {
        ItemStack itemStack = player.getItemInHand(hand);
        if (this.isPowered(itemStack))
        {
            HitResult result = Utils.rayTrace(player, 12.0D);
            if (result != null && result.getType() == HitResult.Type.ENTITY)
            {
                Entity target = ((EntityHitResult) result).getEntity();
                if (!level.isClientSide)
                {
                    Utils.summonLightningBoltAt(player, target.level(), target.getX(), target.getY(), target.getZ());
                    itemStack.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(hand));
                }
                player.getCooldowns().addCooldown(this, 20);
                return InteractionResultHolder.sidedSuccess(itemStack, level.isClientSide);
            }
        }
        return InteractionResultHolder.pass(itemStack);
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
