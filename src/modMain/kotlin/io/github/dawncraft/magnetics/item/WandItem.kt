package io.github.dawncraft.magnetics.item

import net.minecraft.core.component.DataComponents
import net.minecraft.world.entity.EquipmentSlotGroup
import net.minecraft.world.entity.ai.attributes.AttributeModifier
import net.minecraft.world.entity.ai.attributes.Attributes
import net.minecraft.world.item.Item
import net.minecraft.world.item.ToolMaterial
import net.minecraft.world.item.component.ItemAttributeModifiers
import net.minecraft.world.item.component.Tool
import net.minecraft.world.item.component.Weapon

open class WandItem(
    material: ToolMaterial,
    properties: Properties,
) : Item(
    properties
        .durability(material.durability())
        .repairable(material.repairItems())
        .enchantable(material.enchantmentValue())
        .attributes(createAttributes(material))
        .component(DataComponents.TOOL, Tool(emptyList(), 1.0f, 2, false))
        .component(DataComponents.WEAPON, Weapon(2)),
) {
    companion object {
        private const val WAND_ATTACK_SPEED = -3.2

        fun createAttributes(material: ToolMaterial): ItemAttributeModifiers =
            ItemAttributeModifiers.builder()
                .add(
                    Attributes.ATTACK_DAMAGE,
                    AttributeModifier(
                        BASE_ATTACK_DAMAGE_ID,
                        material.attackDamageBonus().toDouble(),
                        AttributeModifier.Operation.ADD_VALUE,
                    ),
                    EquipmentSlotGroup.MAINHAND,
                )
                .add(
                    Attributes.ATTACK_SPEED,
                    AttributeModifier(
                        BASE_ATTACK_SPEED_ID,
                        WAND_ATTACK_SPEED,
                        AttributeModifier.Operation.ADD_VALUE,
                    ),
                    EquipmentSlotGroup.MAINHAND,
                )
                .build()
    }
}
