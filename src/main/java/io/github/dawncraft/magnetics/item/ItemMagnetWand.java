package io.github.dawncraft.magnetics.item;

import io.github.dawncraft.magnetics.util.Utils;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.IItemTier;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Rarity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.EntityRayTraceResult;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.World;

/**
 * Magnet wand
 *
 * @author QingChenW
 */
public class ItemMagnetWand extends ItemWand
{
    public ItemMagnetWand(IItemTier tier, Properties properties)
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
    public ActionResult<ItemStack> use(World world, PlayerEntity player, Hand hand)
    {
        ItemStack itemStack = player.getItemInHand(hand);
        if (this.isPowered(itemStack))
        {
            RayTraceResult result = Utils.rayTrace(player, 12.0D);
            if (result != null && result.getType() == RayTraceResult.Type.ENTITY)
            {
                Entity target = ((EntityRayTraceResult) result).getEntity();
                if (!world.isClientSide)
                {
                    Utils.summonLightningBoltAt(player, target.level, target.getX(), target.getY(), target.getZ());
                    itemStack.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(hand));
                }
                player.getCooldowns().addCooldown(this, 20);
                return ActionResult.sidedSuccess(itemStack, world.isClientSide);
            }
        }
        return ActionResult.pass(itemStack);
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
