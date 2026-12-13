package io.github.dawncraft.magnetics.item

import io.github.dawncraft.magnetics.MagneticsMod
import io.github.dawncraft.magnetics.component.ModDataComponents
import io.github.dawncraft.magnetics.platform.MagneticsPlatform
import io.github.dawncraft.magnetics.registry.RegistryEntry
import io.github.dawncraft.magnetics.registry.RegistryGroup
import net.minecraft.core.component.DataComponents
import net.minecraft.core.registries.Registries
import net.minecraft.network.chat.Component
import net.minecraft.resources.ResourceKey
import net.minecraft.world.item.CreativeModeTab
import net.minecraft.world.item.CreativeModeTabs
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Rarity
import net.minecraft.world.level.ItemLike

object ModCreativeTabs {
    val CREATIVE_MODE_TABS = RegistryGroup(Registries.CREATIVE_MODE_TAB)

    @Suppress("DEPRECATION")
    val MAGNETICS: RegistryEntry<CreativeModeTab, CreativeModeTab> =
        CREATIVE_MODE_TABS.register("magnetics") {
            CreativeModeTab.builder(CreativeModeTab.Row.TOP, 0)
                .title(Component.translatable("itemGroup.${MagneticsMod.MOD_ID}"))
                .icon { ItemStack(ModItems.MAGNET.get()) }
                .displayItems { _, output ->
                    if (MagneticsPlatform.useSeparateCreativeTab()) {
                        output.accept(ModItems.MAGNET_ORE.get())
                        output.accept(ModItems.DEEPSLATE_MAGNET_ORE.get())
                        output.accept(ModItems.RAW_MAGNET_BLOCK.get())
                        output.accept(ModItems.MAGNET_BLOCK.get())
                        output.accept(ModItems.MAGNET_CHEST.get())
                        output.accept(ModItems.MAGNET_RAIL.get())
                        output.accept(ModItems.LIGHTNING_ARRESTER.get())
                        output.accept(ModItems.POS_TERMINAL.get())

                        output.accept(ModItems.MAGNET_DOOR.get())
                        output.accept(ModItems.MAGNET_CARD.get())

                        output.accept(ModItems.RAW_MAGNET.get())
                        output.accept(ModItems.MAGNET.get())
                        output.accept(ModItems.MAGNET_INGOT.get())
                        output.accept(ModItems.MAGNET_BALL.get())

                        output.accept(ModItems.MAGNET_AXE.get())
                        output.accept(ModItems.MAGNET_PICKAXE.get())
                        output.accept(ModItems.MAGNET_SHOVEL.get())
                        output.accept(ModItems.MAGNET_HOE.get())

                        output.accept(ModItems.MAGNET_SWORD.get())
                        output.accept(createPoweredStack(ModItems.MAGNET_SWORD.get()))
                        output.accept(ModItems.MAGNET_WAND.get())
                        output.accept(createPoweredStack(ModItems.MAGNET_WAND.get()))

                        output.accept(ModItems.MAGNET_HELMET.get())
                        output.accept(ModItems.MAGNET_CHESTPLATE.get())
                        output.accept(ModItems.MAGNET_LEGGINGS.get())
                        output.accept(ModItems.MAGNET_BOOTS.get())
                    }
                }
                .build()
        }

    fun createPoweredStack(item: ItemLike): ItemStack {
        val stack = ItemStack(item)
        setPowered(stack, true)
        return stack
    }

    fun setPowered(stack: ItemStack, powered: Boolean) {
        if (powered) {
            stack.set(ModDataComponents.POWERED.get(), true)
            stack.set(DataComponents.RARITY, Rarity.EPIC)
            stack.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true)
            stack.set(DataComponents.ITEM_NAME, Component.translatable("${stack.item.descriptionId}.powered"))
        } else {
            stack.remove(ModDataComponents.POWERED.get())
            stack.remove(DataComponents.RARITY)
            stack.remove(DataComponents.ENCHANTMENT_GLINT_OVERRIDE)
            stack.remove(DataComponents.ITEM_NAME)
        }
    }

    fun populateVanillaTab(tabKey: ResourceKey<CreativeModeTab>, accept: (ItemStack) -> Unit) {
        if (MagneticsPlatform.useSeparateCreativeTab()) {
            return
        }
        when (tabKey) {
            CreativeModeTabs.BUILDING_BLOCKS -> {
                accept(ItemStack(ModItems.MAGNET_BLOCK.get()))
            }
            CreativeModeTabs.NATURAL_BLOCKS -> {
                accept(ItemStack(ModItems.MAGNET_ORE.get()))
                accept(ItemStack(ModItems.DEEPSLATE_MAGNET_ORE.get()))
                accept(ItemStack(ModItems.RAW_MAGNET_BLOCK.get()))
            }
            CreativeModeTabs.FUNCTIONAL_BLOCKS -> {
                accept(ItemStack(ModItems.MAGNET_CHEST.get()))
                accept(ItemStack(ModItems.LIGHTNING_ARRESTER.get()))
            }
            CreativeModeTabs.REDSTONE_BLOCKS -> {
                accept(ItemStack(ModItems.MAGNET_RAIL.get()))
                accept(ItemStack(ModItems.POS_TERMINAL.get()))
                accept(ItemStack(ModItems.MAGNET_DOOR.get()))
                accept(ItemStack(ModItems.MAGNET_CARD.get()))
            }
            CreativeModeTabs.INGREDIENTS -> {
                accept(ItemStack(ModItems.RAW_MAGNET.get()))
                accept(ItemStack(ModItems.MAGNET.get()))
                accept(ItemStack(ModItems.MAGNET_INGOT.get()))
            }
            CreativeModeTabs.TOOLS_AND_UTILITIES -> {
                accept(ItemStack(ModItems.MAGNET_BALL.get()))
                accept(ItemStack(ModItems.MAGNET_AXE.get()))
                accept(ItemStack(ModItems.MAGNET_PICKAXE.get()))
                accept(ItemStack(ModItems.MAGNET_SHOVEL.get()))
                accept(ItemStack(ModItems.MAGNET_HOE.get()))
            }
            CreativeModeTabs.COMBAT -> {
                accept(ItemStack(ModItems.MAGNET_SWORD.get()))
                accept(createPoweredStack(ModItems.MAGNET_SWORD.get()))
                accept(ItemStack(ModItems.MAGNET_WAND.get()))
                accept(createPoweredStack(ModItems.MAGNET_WAND.get()))
                accept(ItemStack(ModItems.MAGNET_HELMET.get()))
                accept(ItemStack(ModItems.MAGNET_CHESTPLATE.get()))
                accept(ItemStack(ModItems.MAGNET_LEGGINGS.get()))
                accept(ItemStack(ModItems.MAGNET_BOOTS.get()))
            }
        }
    }
}
