package io.github.dawncraft.magnetics.api.item

import net.minecraft.world.item.ItemStack

interface MagneticCard {
    fun getCardData(stack: ItemStack, key: String): String?

    fun setCardData(stack: ItemStack, key: String, value: String)

    class WriteException(@JvmField val reason: String) :
        RuntimeException("Cannot write data into magnetic card: $reason")
}
