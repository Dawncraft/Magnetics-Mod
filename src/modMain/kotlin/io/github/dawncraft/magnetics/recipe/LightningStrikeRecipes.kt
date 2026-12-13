package io.github.dawncraft.magnetics.recipe

import io.github.dawncraft.magnetics.item.ModCreativeTabs
import io.github.dawncraft.magnetics.item.ModItems
import io.github.dawncraft.magnetics.platform.MagneticsPlatform
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.core.registries.Registries
import net.minecraft.resources.Identifier
import net.minecraft.server.level.ServerLevel
import net.minecraft.tags.TagKey
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.ItemStackTemplate
import net.minecraft.world.item.Items
import net.minecraft.world.item.crafting.Ingredient
import net.minecraft.world.item.crafting.Recipe
import net.minecraft.world.item.crafting.RecipeManager
import net.minecraft.world.item.crafting.SingleRecipeInput
import net.minecraft.world.level.Level

object LightningStrikeRecipes {
    private val IRON_INGOTS_TAG: TagKey<Item> =
        TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("c", "ingots/iron"))

    private val cachedCheck: RecipeManager.CachedCheck<SingleRecipeInput, LightningStrikeRecipe> by lazy {
        RecipeManager.createCheck(ModRecipeTypes.LIGHTNING_STRIKE.get())
    }

    fun matches(level: Level?, stack: ItemStack): Boolean {
        if (stack.isEmpty) return false
        if (level is ServerLevel) {
            return cachedCheck.getRecipeFor(SingleRecipeInput(stack), level).isPresent
        }
        return getClientRecipes(level).any { it.matchesStack(stack) }
    }

    fun assemble(level: ServerLevel, stack: ItemStack): ItemStack {
        if (stack.isEmpty) return ItemStack.EMPTY
        val input = SingleRecipeInput(stack)
        val holder = cachedCheck.getRecipeFor(input, level).orElse(null) ?: return ItemStack.EMPTY
        return holder.value().assemble(input)
    }

    fun getClientRecipes(level: Level?): List<LightningStrikeRecipe> {
        val synced = MagneticsPlatform.getSyncedLightningStrikeRecipes(level)
        if (synced.isNotEmpty()) {
            return synced.toList()
        }
        return createFallbackRecipes()
    }

    private fun createFallbackRecipes(): List<LightningStrikeRecipe> {
        val commonInfo = Recipe.CommonInfo(false)
        val ironIngredient = BuiltInRegistries.ITEM.get(IRON_INGOTS_TAG)
            .map { Ingredient.of(it) }
            .orElseGet { Ingredient.of(Items.IRON_INGOT) }
        return listOf(
            LightningStrikeRecipe(
                commonInfo,
                ironIngredient,
                ItemStackTemplate(ModItems.MAGNET_INGOT.get()),
            ),
            LightningStrikeRecipe(
                commonInfo,
                Ingredient.of(ModItems.MAGNET_SWORD.get()),
                ItemStackTemplate.fromNonEmptyStack(ModCreativeTabs.createPoweredStack(ModItems.MAGNET_SWORD.get())),
            ),
            LightningStrikeRecipe(
                commonInfo,
                Ingredient.of(ModItems.MAGNET_WAND.get()),
                ItemStackTemplate.fromNonEmptyStack(ModCreativeTabs.createPoweredStack(ModItems.MAGNET_WAND.get())),
            ),
        )
    }
}
