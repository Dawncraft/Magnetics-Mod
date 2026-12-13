package io.github.dawncraft.magnetics.item

import io.github.dawncraft.magnetics.entity.projectile.MagnetBall
import io.github.dawncraft.magnetics.util.MagneticsUtil
import net.minecraft.core.Direction
import net.minecraft.core.Position
import net.minecraft.server.level.ServerLevel
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.stats.Stats
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.entity.player.Player
import net.minecraft.world.entity.projectile.Projectile
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.ProjectileItem
import net.minecraft.world.level.Level

class MagnetBallItem(properties: Properties) : Item(properties), ProjectileItem {

    override fun use(level: Level, player: Player, hand: InteractionHand): InteractionResult {
        val heldStack = player.getItemInHand(hand)
        level.playSound(
            null,
            player.x,
            player.y,
            player.z,
            SoundEvents.SNOWBALL_THROW,
            SoundSource.NEUTRAL,
            0.5f,
            0.4f / (level.random.nextFloat() * 0.4f + 0.8f),
        )
        if (level is ServerLevel) {
            val targetPos = MagneticsUtil.findNearestMineshaft(level, player.blockPosition(), SEARCH_RADIUS)
            if (targetPos != null) {
                val dx = targetPos.x + 0.5 - player.x
                val dy = targetPos.y + 0.5 - player.eyeY
                val dz = targetPos.z + 0.5 - player.z
                Projectile.spawnProjectileUsingShoot(
                    ::MagnetBall,
                    level,
                    heldStack,
                    player,
                    dx,
                    dy,
                    dz,
                    PROJECTILE_SHOOT_POWER,
                    PROJECTILE_INACCURACY,
                )
            } else {
                Projectile.spawnProjectileFromRotation(
                    ::MagnetBall,
                    level,
                    heldStack,
                    player,
                    0.0f,
                    PROJECTILE_SHOOT_POWER,
                    PROJECTILE_INACCURACY,
                )
            }
        }
        player.awardStat(Stats.ITEM_USED.get(this))
        heldStack.consume(1, player)
        return InteractionResult.SUCCESS
    }

    override fun asProjectile(level: Level, pos: Position, stack: ItemStack, direction: Direction): Projectile =
        MagnetBall(level, pos.x(), pos.y(), pos.z(), stack.copyWithCount(1))

    override fun shoot(
        projectile: Projectile,
        dx: Double,
        dy: Double,
        dz: Double,
        power: Float,
        inaccuracy: Float,
    ) {
        val targetPos = MagneticsUtil.findNearestMineshaft(projectile.level(), projectile.blockPosition(), SEARCH_RADIUS)
        if (targetPos != null) {
            projectile.shoot(
                targetPos.x + 0.5 - projectile.x,
                targetPos.y + 0.5 - projectile.y,
                targetPos.z + 0.5 - projectile.z,
                PROJECTILE_SHOOT_POWER,
                PROJECTILE_INACCURACY,
            )
        } else {
            super.shoot(projectile, dx, dy, dz, power, inaccuracy)
        }
    }

    companion object {
        private const val SEARCH_RADIUS = 64
        private const val PROJECTILE_SHOOT_POWER = 1.0f
        private const val PROJECTILE_INACCURACY = 0.5f
    }
}
