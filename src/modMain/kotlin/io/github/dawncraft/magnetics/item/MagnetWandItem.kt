package io.github.dawncraft.magnetics.item

import io.github.dawncraft.magnetics.component.ModDataComponents
import io.github.dawncraft.magnetics.util.MagneticsUtil
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.entity.player.Player
import net.minecraft.world.entity.projectile.ProjectileUtil
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.ToolMaterial
import net.minecraft.world.level.Level
import net.minecraft.world.phys.EntityHitResult
import net.minecraft.world.phys.HitResult

class MagnetWandItem(
    material: ToolMaterial,
    properties: Properties,
) : WandItem(material, properties) {

    override fun use(level: Level, player: Player, hand: InteractionHand): InteractionResult {
        val heldStack = player.getItemInHand(hand)
        if (isPowered(heldStack)) {
            val hitResult = ProjectileUtil.getHitResultOnViewVector(
                player,
                { candidate -> !candidate.isSpectator && candidate.isPickable },
                REACH_DISTANCE,
            )
            if (hitResult.type == HitResult.Type.ENTITY && hitResult is EntityHitResult) {
                val target = hitResult.entity
                if (!level.isClientSide) {
                    MagneticsUtil.spawnLightningAt(player, target.level(), target.x, target.y, target.z)
                    val equipmentSlot =
                        if (hand == InteractionHand.MAIN_HAND) EquipmentSlot.MAINHAND else EquipmentSlot.OFFHAND
                    heldStack.hurtAndBreak(1, player, equipmentSlot)
                }
                return InteractionResult.SUCCESS
            }
        }
        return InteractionResult.PASS
    }

    fun isPowered(stack: ItemStack): Boolean =
        stack.get(ModDataComponents.POWERED.get()) == true

    companion object {
        private const val REACH_DISTANCE = 12.0
    }
}
