package io.github.dawncraft.magnetics.recipe

import io.github.dawncraft.magnetics.registry.RegistryEntry
import io.github.dawncraft.magnetics.registry.RegistryGroup
import net.minecraft.core.registries.Registries
import net.minecraft.world.item.crafting.RecipeSerializer

object ModRecipeSerializers {
    val RECIPE_SERIALIZERS = RegistryGroup(Registries.RECIPE_SERIALIZER)

    val CARD_CLONING: RegistryEntry<RecipeSerializer<*>, RecipeSerializer<CardCloningRecipe>> =
        RECIPE_SERIALIZERS.register("card_cloning") { CardCloningRecipe.SERIALIZER }

    val LIGHTNING_STRIKE: RegistryEntry<RecipeSerializer<*>, RecipeSerializer<LightningStrikeRecipe>> =
        RECIPE_SERIALIZERS.register("lightning_strike") { LightningStrikeRecipe.SERIALIZER }
}
