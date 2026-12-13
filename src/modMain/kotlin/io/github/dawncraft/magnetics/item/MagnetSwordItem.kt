package io.github.dawncraft.magnetics.item

import io.github.dawncraft.magnetics.component.ModDataComponents
import io.github.dawncraft.magnetics.util.MagneticsUtil
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack

class MagnetSwordItem(properties: Properties) : Item(properties) {

    override fun hurtEnemy(stack: ItemStack, target: LivingEntity, attacker: LivingEntity) {
        super.hurtEnemy(stack, target, attacker)
        if (isPowered(stack) && !target.level().isClientSide) {
            MagneticsUtil.spawnLightningAt(attacker, target.level(), target.x, target.y, target.z)
        }
    }

    fun isPowered(stack: ItemStack): Boolean =
        stack.get(ModDataComponents.POWERED.get()) == true
}
