package io.github.dawncraft.magnetics.recipe

import com.mojang.serialization.MapCodec
import io.github.dawncraft.magnetics.component.ModDataComponents
import io.github.dawncraft.magnetics.item.MagnetCardItem
import io.github.dawncraft.magnetics.item.ModItems
import net.minecraft.core.NonNullList
import net.minecraft.core.component.DataComponents
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.StreamCodec
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.crafting.CraftingInput
import net.minecraft.world.item.crafting.CustomRecipe
import net.minecraft.world.item.crafting.RecipeSerializer
import net.minecraft.world.level.Level
import java.util.UUID

class CardCloningRecipe : CustomRecipe() {
    override fun matches(input: CraftingInput, level: Level): Boolean {
        var hasSourceCard = false
        var blankCardCount = 0

        for (slot in 0 until input.size()) {
            val stack = input.getItem(slot)
            if (stack.isEmpty) continue
            if (!stack.`is`(ModItems.MAGNET_CARD.get())) {
                return false
            }
            if (MagnetCardItem.hasCardData(stack)) {
                if (hasSourceCard) {
                    return false
                }
                hasSourceCard = true
            } else {
                blankCardCount++
            }
        }

        return hasSourceCard && blankCardCount == 1
    }

    override fun assemble(input: CraftingInput): ItemStack {
        var sourceStack = ItemStack.EMPTY
        var blankCardCount = 0

        for (slot in 0 until input.size()) {
            val stack = input.getItem(slot)
            if (stack.isEmpty) continue
            if (!stack.`is`(ModItems.MAGNET_CARD.get())) {
                return ItemStack.EMPTY
            }
            if (MagnetCardItem.hasCardData(stack)) {
                if (!sourceStack.isEmpty) {
                    return ItemStack.EMPTY
                }
                sourceStack = stack
            } else {
                blankCardCount++
            }
        }

        if (!sourceStack.isEmpty && blankCardCount == 1) {
            val sourceData = sourceStack.get(ModDataComponents.CARD_DATA.get()) ?: return ItemStack.EMPTY
            val clonedStack = ItemStack(ModItems.MAGNET_CARD.get(), 1)
            clonedStack.set(ModDataComponents.CARD_DATA.get(), sourceData.withUuid(UUID.randomUUID().toString()))
            clonedStack.set(DataComponents.MAX_STACK_SIZE, 1)
            return clonedStack
        }
        return ItemStack.EMPTY
    }

    override fun getRemainingItems(input: CraftingInput): NonNullList<ItemStack> {
        val remainingItems = NonNullList.withSize(input.size(), ItemStack.EMPTY)
        for (slot in 0 until remainingItems.size) {
            val stack = input.getItem(slot)
            if (stack.item is MagnetCardItem && MagnetCardItem.hasCardData(stack)) {
                remainingItems[slot] = stack.copyWithCount(1)
                break
            }
        }
        return remainingItems
    }

    override fun getSerializer(): RecipeSerializer<CardCloningRecipe> = ModRecipeSerializers.CARD_CLONING.get()

    companion object {
        val MAP_CODEC: MapCodec<CardCloningRecipe> = MapCodec.unit(::CardCloningRecipe)
        val STREAM_CODEC: StreamCodec<RegistryFriendlyByteBuf, CardCloningRecipe> =
            StreamCodec.unit(CardCloningRecipe())
        val SERIALIZER: RecipeSerializer<CardCloningRecipe> = RecipeSerializer(MAP_CODEC, STREAM_CODEC)
    }
}
