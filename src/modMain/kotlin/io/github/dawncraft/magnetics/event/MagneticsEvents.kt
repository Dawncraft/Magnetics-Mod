package io.github.dawncraft.magnetics.event

import io.github.dawncraft.magnetics.api.item.SuitArmorItem
import io.github.dawncraft.magnetics.item.ModItems
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.entity.player.Player

object MagneticsEvents {
    fun onPlayerTick(player: Player) {
        val level = player.level()
        if (level.isClientSide) return
        if (SuitArmorItem.getEquippedSuitCount(player, ModItems.MAGNET_ARMOR_MATERIAL) == 4) {
            if (player.isAlive && !player.isSpectator) {
                val pickupArea = player.boundingBox.inflate(4.0, 1.0, 4.0)
                for (itemEntity in level.getEntitiesOfClass(ItemEntity::class.java, pickupArea)) {
                    if (itemEntity.isAlive) {
                        itemEntity.playerTouch(player)
                    }
                }
            }
        }
    }
}
