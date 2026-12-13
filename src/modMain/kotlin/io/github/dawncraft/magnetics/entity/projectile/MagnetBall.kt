package io.github.dawncraft.magnetics.entity.projectile

import io.github.dawncraft.magnetics.entity.ModEntityTypes
import io.github.dawncraft.magnetics.item.ModItems
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableBallProjectile
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.minecraft.world.phys.EntityHitResult

class MagnetBall : ThrowableBallProjectile {
    constructor(entityType: EntityType<out MagnetBall>, level: Level) : super(entityType, level)

    constructor(level: Level, shooter: LivingEntity, stack: ItemStack) :
        super(ModEntityTypes.MAGNET_BALL.get(), shooter, level, stack)

    constructor(level: Level, x: Double, y: Double, z: Double, stack: ItemStack) :
        super(ModEntityTypes.MAGNET_BALL.get(), x, y, z, level, stack)

    override fun getDefaultItem(): Item = ModItems.MAGNET_BALL.get()

    override fun getDamage(hitResult: EntityHitResult): Int = 0
}
