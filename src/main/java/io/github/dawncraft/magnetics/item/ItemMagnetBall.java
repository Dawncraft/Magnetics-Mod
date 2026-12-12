package io.github.dawncraft.magnetics.item;

import io.github.dawncraft.magnetics.entity.projectile.EntityMagnetBall;
import io.github.dawncraft.magnetics.util.Utils;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;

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
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand)
    {
        ItemStack stack = player.getItemInHand(hand);
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.SNOWBALL_THROW, SoundSource.NEUTRAL, 0.5F, 0.4F / (level.getRandom().nextFloat() * 0.4F + 0.8F));
        if (!level.isClientSide)
        {
            EntityMagnetBall entityMagnetBall = new EntityMagnetBall(level, player);
            entityMagnetBall.setItem(stack);
            BlockPos blockPos = Utils.findBlock(Blocks.IRON_ORE, level, player.blockPosition(), 64);
            if (blockPos != null)
            {
                double dx = blockPos.getX() + 0.5D - player.getX();
                double dy = blockPos.getY() + 0.5D - player.getEyeY();
                double dz = blockPos.getZ() + 0.5D - player.getZ();
                entityMagnetBall.shoot(dx, dy, dz, 1.0F, 0.5F);
            }
            else
            {
                entityMagnetBall.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, 1.0F, 0.5F);
            }
            level.addFreshEntity(entityMagnetBall);
        }
        player.awardStat(Stats.ITEM_USED.get(this));
        if (!player.getAbilities().instabuild)
        {
            stack.shrink(1);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
