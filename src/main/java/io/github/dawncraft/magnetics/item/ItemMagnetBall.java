package io.github.dawncraft.magnetics.item;

import io.github.dawncraft.magnetics.entity.projectile.EntityMagnetBall;
import io.github.dawncraft.magnetics.util.Utils;
import net.minecraft.block.Blocks;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.stats.Stats;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * Magnet ball.
 *
 * @author QingChenW
 */
public class ItemMagnetBall extends Item
{
    public ItemMagnetBall(Properties properties)
    {
        super(properties.stacksTo(16));
    }

    @Override
    public ActionResult<ItemStack> use(World world, PlayerEntity player, Hand hand)
    {
        ItemStack stack = player.getItemInHand(hand);
        world.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.SNOWBALL_THROW, SoundCategory.NEUTRAL, 0.5F, 0.4F / (random.nextFloat() * 0.4F + 0.8F));
        if (!world.isClientSide)
        {
            EntityMagnetBall entityMagnetBall = new EntityMagnetBall(world, player);
            entityMagnetBall.setItem(stack);
            BlockPos blockPos = Utils.findBlock(Blocks.IRON_ORE, world, player.blockPosition(), 64);
            if (blockPos != null)
            {
                double dx = blockPos.getX() + 0.5D - player.getX();
                double dy = blockPos.getY() + 0.5D - player.getEyeY();
                double dz = blockPos.getZ() + 0.5D - player.getZ();
                entityMagnetBall.shoot(dx, dy, dz, 1.0F, 0.5F);
            }
            else
            {
                entityMagnetBall.shootFromRotation(player, player.xRot, player.yRot, 0.0F, 1.0F, 0.5F);
            }
            world.addFreshEntity(entityMagnetBall);
        }
        player.awardStat(Stats.ITEM_USED.get(this));
        if (!player.abilities.instabuild)
        {
            stack.shrink(1);
        }
        return ActionResult.sidedSuccess(stack, world.isClientSide);
    }
}
