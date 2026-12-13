package io.github.dawncraft.magnetics.api.item

import io.github.dawncraft.magnetics.client.ClientHooks
import io.github.dawncraft.magnetics.platform.MagneticsPlatform
import net.minecraft.ChatFormatting
import net.minecraft.network.chat.Component
import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.TooltipFlag
import net.minecraft.world.item.component.TooltipDisplay
import net.minecraft.world.item.equipment.ArmorMaterial
import net.minecraft.world.item.equipment.ArmorType
import java.util.function.Consumer

class SuitArmorItem(
    val material: ArmorMaterial,
    val suitName: String,
    armorType: ArmorType,
    properties: Properties,
) : Item(properties.humanoidArmor(material, armorType)) {

    @Suppress("OVERRIDE_DEPRECATION")
    override fun appendHoverText(
        stack: ItemStack,
        context: TooltipContext,
        tooltipDisplay: TooltipDisplay,
        tooltipAdder: Consumer<Component>,
        flag: TooltipFlag,
    ) {
        tooltipAdder.accept(Component.translatable("item.suit_effect").withStyle(ChatFormatting.GRAY))
        val player = if (MagneticsPlatform.isClient()) ClientHooks.getLocalPlayer() else null
        val equippedCount = getEquippedSuitCount(player, material)
        val style = if (equippedCount < 4) ChatFormatting.DARK_GRAY else ChatFormatting.GREEN
        tooltipAdder.accept(
            Component.literal(" ").append(
                Component.translatable("item.armor.$suitName.suit_effect", equippedCount).withStyle(style),
            ),
        )
    }

    companion object {
        private val HUMANOID_ARMOR_SLOTS = arrayOf(
            EquipmentSlot.HEAD,
            EquipmentSlot.CHEST,
            EquipmentSlot.LEGS,
            EquipmentSlot.FEET,
        )

        fun getEquippedSuitCount(player: Player?, material: ArmorMaterial): Int {
            if (player == null) return 0
            var count = 0
            for (slot in HUMANOID_ARMOR_SLOTS) {
                val item = player.getItemBySlot(slot).item
                if (item is SuitArmorItem && item.material == material) {
                    count++
                }
            }
            return count
        }
    }
}
