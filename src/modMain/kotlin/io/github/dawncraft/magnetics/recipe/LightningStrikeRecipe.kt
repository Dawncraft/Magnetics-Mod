package io.github.dawncraft.magnetics.recipe

import com.mojang.serialization.MapCodec
import io.github.dawncraft.magnetics.component.ModDataComponents
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.StreamCodec
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.ItemStackTemplate
import net.minecraft.world.item.crafting.Ingredient
import net.minecraft.world.item.crafting.Recipe
import net.minecraft.world.item.crafting.RecipeBookCategories
import net.minecraft.world.item.crafting.RecipeBookCategory
import net.minecraft.world.item.crafting.RecipeSerializer
import net.minecraft.world.item.crafting.RecipeType
import net.minecraft.world.item.crafting.SingleItemRecipe
import net.minecraft.world.item.crafting.SingleRecipeInput
import net.minecraft.world.level.Level

class LightningStrikeRecipe(
    commonInfo: Recipe.CommonInfo,
    input: Ingredient,
    result: ItemStackTemplate,
) : SingleItemRecipe(commonInfo, input, result) {

    val resultTemplate: ItemStackTemplate
        get() = result()

    override fun getSerializer(): RecipeSerializer<LightningStrikeRecipe> =
        ModRecipeSerializers.LIGHTNING_STRIKE.get()

    override fun getType(): RecipeType<LightningStrikeRecipe> =
        ModRecipeTypes.LIGHTNING_STRIKE.get()

    override fun group(): String = ""

    override fun isSpecial(): Boolean = true

    override fun recipeBookCategory(): RecipeBookCategory =
        RecipeBookCategories.CRAFTING_MISC

    fun matchesStack(stack: ItemStack): Boolean {
        if (stack.isEmpty || !input().test(stack)) return false
        if (result().typeHolder() == stack.typeHolder() &&
            result().get(ModDataComponents.POWERED.get()) == true &&
            stack.get(ModDataComponents.POWERED.get()) == true
        ) {
            return false
        }
        return true
    }

    override fun matches(input: SingleRecipeInput, level: Level): Boolean =
        matchesStack(input.item())

    override fun assemble(input: SingleRecipeInput): ItemStack {
        val stack = input.item()
        return if (result().typeHolder() == stack.typeHolder()) {
            result().apply(1, stack.componentsPatch)
        } else {
            super.assemble(input)
        }
    }

    companion object {
        val MAP_CODEC: MapCodec<LightningStrikeRecipe> = simpleMapCodec(::LightningStrikeRecipe)
        val STREAM_CODEC: StreamCodec<RegistryFriendlyByteBuf, LightningStrikeRecipe> =
            simpleStreamCodec(::LightningStrikeRecipe)
        val SERIALIZER: RecipeSerializer<LightningStrikeRecipe> = RecipeSerializer(MAP_CODEC, STREAM_CODEC)
    }
}
