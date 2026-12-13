package io.github.dawncraft.magnetics.recipe

import io.github.dawncraft.magnetics.registry.RegistryEntry
import io.github.dawncraft.magnetics.registry.RegistryGroup
import net.minecraft.core.registries.Registries
import net.minecraft.world.item.crafting.RecipeType

object ModRecipeTypes {
    val RECIPE_TYPES = RegistryGroup(Registries.RECIPE_TYPE)

    val LIGHTNING_STRIKE: RegistryEntry<RecipeType<*>, RecipeType<LightningStrikeRecipe>> =
        RECIPE_TYPES.register("lightning_strike") { key ->
            object : RecipeType<LightningStrikeRecipe> {
                override fun toString(): String = key.identifier().toString()
            }
        }
}
