package io.github.dawncraft.magnetics.item

import io.github.dawncraft.magnetics.MagneticsMod
import io.github.dawncraft.magnetics.api.item.SuitArmorItem
import io.github.dawncraft.magnetics.block.ModBlocks
import io.github.dawncraft.magnetics.registry.RegistryEntry
import io.github.dawncraft.magnetics.registry.RegistryGroup
import net.minecraft.core.dispenser.DispenseBehaviorIds
import net.minecraft.core.registries.Registries
import net.minecraft.resources.ResourceKey
import net.minecraft.sounds.SoundEvents
import net.minecraft.tags.BlockTags
import net.minecraft.tags.TagKey
import net.minecraft.world.item.BlockItem
import net.minecraft.world.item.Item
import net.minecraft.world.item.ToolMaterial
import net.minecraft.world.item.equipment.ArmorMaterial
import net.minecraft.world.item.equipment.ArmorType
import net.minecraft.world.item.equipment.EquipmentAssets

object ModItems {
    val ITEMS = RegistryGroup(Registries.ITEM)

    val REPAIRS_MAGNET_EQUIPMENT: TagKey<Item> =
        TagKey.create(Registries.ITEM, MagneticsMod.id("repairs_magnet_equipment"))

    val MAGNET_TOOL_MATERIAL = ToolMaterial(
        BlockTags.INCORRECT_FOR_IRON_TOOL,
        285,
        6.0f,
        2.0f,
        11,
        REPAIRS_MAGNET_EQUIPMENT,
    )

    const val MAGNET_SUIT_NAME: String = "magnetics:magnet"

    val MAGNET_ARMOR_MATERIAL = ArmorMaterial(
        17,
        mapOf(
            ArmorType.BOOTS to 1,
            ArmorType.LEGGINGS to 5,
            ArmorType.CHESTPLATE to 4,
            ArmorType.HELMET to 2,
            ArmorType.BODY to 5,
        ),
        11,
        SoundEvents.ARMOR_EQUIP_IRON,
        0.0f,
        0.0f,
        REPAIRS_MAGNET_EQUIPMENT,
        ResourceKey.create(EquipmentAssets.ROOT_ID, MagneticsMod.id("magnet")),
    )

    val MAGNET_ORE: RegistryEntry<Item, BlockItem> =
        ITEMS.register("magnet_ore") { key ->
            BlockItem(ModBlocks.MAGNET_ORE.get(), Item.Properties().setId(key).useBlockDescriptionPrefix())
        }

    val DEEPSLATE_MAGNET_ORE: RegistryEntry<Item, BlockItem> =
        ITEMS.register("deepslate_magnet_ore") { key ->
            BlockItem(ModBlocks.DEEPSLATE_MAGNET_ORE.get(), Item.Properties().setId(key).useBlockDescriptionPrefix())
        }

    val RAW_MAGNET_BLOCK: RegistryEntry<Item, BlockItem> =
        ITEMS.register("raw_magnet_block") { key ->
            BlockItem(ModBlocks.RAW_MAGNET_BLOCK.get(), Item.Properties().setId(key).useBlockDescriptionPrefix())
        }

    val MAGNET_BLOCK: RegistryEntry<Item, BlockItem> =
        ITEMS.register("magnet_block") { key ->
            BlockItem(ModBlocks.MAGNET_BLOCK.get(), Item.Properties().setId(key).useBlockDescriptionPrefix())
        }

    val MAGNET_CHEST: RegistryEntry<Item, BlockItem> =
        ITEMS.register("magnet_chest") { key ->
            BlockItem(ModBlocks.MAGNET_CHEST.get(), Item.Properties().setId(key).useBlockDescriptionPrefix())
        }

    val MAGNET_RAIL: RegistryEntry<Item, BlockItem> =
        ITEMS.register("magnet_rail") { key ->
            BlockItem(ModBlocks.MAGNET_RAIL.get(), Item.Properties().setId(key).useBlockDescriptionPrefix())
        }

    val LIGHTNING_ARRESTER: RegistryEntry<Item, BlockItem> =
        ITEMS.register("lightning_arrester") { key ->
            BlockItem(ModBlocks.LIGHTNING_ARRESTER.get(), Item.Properties().setId(key).useBlockDescriptionPrefix())
        }

    val POS_TERMINAL: RegistryEntry<Item, BlockItem> =
        ITEMS.register("pos_terminal") { key ->
            BlockItem(ModBlocks.POS_TERMINAL.get(), Item.Properties().setId(key).useBlockDescriptionPrefix())
        }

    val MAGNET_DOOR: RegistryEntry<Item, MagnetDoorItem> =
        ITEMS.register("magnet_door") { key ->
            MagnetDoorItem(Item.Properties().setId(key).useBlockDescriptionPrefix())
        }

    val MAGNET_CARD: RegistryEntry<Item, MagnetCardItem> =
        ITEMS.register("magnet_card") { key ->
            MagnetCardItem(Item.Properties().setId(key))
        }

    val RAW_MAGNET: RegistryEntry<Item, Item> =
        ITEMS.register("raw_magnet") { key ->
            Item(Item.Properties().setId(key))
        }

    val MAGNET: RegistryEntry<Item, Item> =
        ITEMS.register("magnet") { key ->
            Item(Item.Properties().setId(key))
        }

    val MAGNET_INGOT: RegistryEntry<Item, Item> =
        ITEMS.register("magnet_ingot") { key ->
            Item(Item.Properties().setId(key))
        }

    val MAGNET_BALL: RegistryEntry<Item, MagnetBallItem> =
        ITEMS.register("magnet_ball") { key ->
            MagnetBallItem(
                Item.Properties()
                    .setId(key)
                    .stacksTo(16)
                    .dispensed(DispenseBehaviorIds.DEFAULT_PROJECTILE),
            )
        }

    val MAGNET_AXE: RegistryEntry<Item, Item> =
        ITEMS.register("magnet_axe") { key ->
            Item(Item.Properties().setId(key).axe(MAGNET_TOOL_MATERIAL, 5.0f, -3.2f))
        }

    val MAGNET_PICKAXE: RegistryEntry<Item, Item> =
        ITEMS.register("magnet_pickaxe") { key ->
            Item(Item.Properties().setId(key).pickaxe(MAGNET_TOOL_MATERIAL, 1.0f, -2.8f))
        }

    val MAGNET_SHOVEL: RegistryEntry<Item, Item> =
        ITEMS.register("magnet_shovel") { key ->
            Item(Item.Properties().setId(key).shovel(MAGNET_TOOL_MATERIAL, 1.5f, -3.0f))
        }

    val MAGNET_HOE: RegistryEntry<Item, Item> =
        ITEMS.register("magnet_hoe") { key ->
            Item(Item.Properties().setId(key).hoe(MAGNET_TOOL_MATERIAL, -2.0f, -1.0f))
        }

    val MAGNET_SWORD: RegistryEntry<Item, MagnetSwordItem> =
        ITEMS.register("magnet_sword") { key ->
            MagnetSwordItem(Item.Properties().setId(key).sword(MAGNET_TOOL_MATERIAL, 3.0f, -2.4f))
        }

    val MAGNET_WAND: RegistryEntry<Item, MagnetWandItem> =
        ITEMS.register("magnet_wand") { key ->
            MagnetWandItem(MAGNET_TOOL_MATERIAL, Item.Properties().setId(key).useCooldown(1.0f))
        }

    val MAGNET_HELMET: RegistryEntry<Item, SuitArmorItem> =
        ITEMS.register("magnet_helmet") { key ->
            SuitArmorItem(MAGNET_ARMOR_MATERIAL, MAGNET_SUIT_NAME, ArmorType.HELMET, Item.Properties().setId(key))
        }

    val MAGNET_CHESTPLATE: RegistryEntry<Item, SuitArmorItem> =
        ITEMS.register("magnet_chestplate") { key ->
            SuitArmorItem(MAGNET_ARMOR_MATERIAL, MAGNET_SUIT_NAME, ArmorType.CHESTPLATE, Item.Properties().setId(key))
        }

    val MAGNET_LEGGINGS: RegistryEntry<Item, SuitArmorItem> =
        ITEMS.register("magnet_leggings") { key ->
            SuitArmorItem(MAGNET_ARMOR_MATERIAL, MAGNET_SUIT_NAME, ArmorType.LEGGINGS, Item.Properties().setId(key))
        }

    val MAGNET_BOOTS: RegistryEntry<Item, SuitArmorItem> =
        ITEMS.register("magnet_boots") { key ->
            SuitArmorItem(MAGNET_ARMOR_MATERIAL, MAGNET_SUIT_NAME, ArmorType.BOOTS, Item.Properties().setId(key))
        }
}
