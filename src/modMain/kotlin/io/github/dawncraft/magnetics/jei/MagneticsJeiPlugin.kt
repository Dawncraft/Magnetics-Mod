package io.github.dawncraft.magnetics.jei

import io.github.dawncraft.magnetics.MagneticsMod
import io.github.dawncraft.magnetics.block.ModBlocks
import io.github.dawncraft.magnetics.client.ClientHooks
import io.github.dawncraft.magnetics.component.ModDataComponents
import io.github.dawncraft.magnetics.item.ModItems
import io.github.dawncraft.magnetics.platform.MagneticsPlatform
import io.github.dawncraft.magnetics.recipe.LightningStrikeRecipes
import mezz.jei.api.IModPlugin
import mezz.jei.api.JeiPlugin
import mezz.jei.api.constants.VanillaTypes
import mezz.jei.api.ingredients.subtypes.ISubtypeInterpreter
import mezz.jei.api.ingredients.subtypes.UidContext
import mezz.jei.api.registration.IRecipeCatalystRegistration
import mezz.jei.api.registration.IRecipeCategoryRegistration
import mezz.jei.api.registration.IRecipeRegistration
import mezz.jei.api.registration.ISubtypeRegistration
import net.minecraft.resources.Identifier
import net.minecraft.world.item.ItemStack

@JeiPlugin
class MagneticsJeiPlugin : IModPlugin {

    override fun getPluginUid(): Identifier = PLUGIN_UID

    override fun registerCategories(registration: IRecipeCategoryRegistration) {
        registration.addRecipeCategories(LightningStrikeRecipeCategory(registration.jeiHelpers.guiHelper))
    }

    override fun registerRecipes(registration: IRecipeRegistration) {
        val level = if (MagneticsPlatform.isClient()) ClientHooks.getClientLevel() else null
        registration.addRecipes(
            LightningStrikeRecipeCategory.RECIPE_TYPE,
            LightningStrikeRecipes.getClientRecipes(level),
        )
    }

    override fun registerRecipeCatalysts(registration: IRecipeCatalystRegistration) {
        registration.addCraftingStation(
            LightningStrikeRecipeCategory.RECIPE_TYPE,
            ItemStack(ModBlocks.LIGHTNING_ARRESTER.get()),
        )
    }

    override fun registerItemSubtypes(registration: ISubtypeRegistration) {
        val poweredInterpreter = ISubtypeInterpreter<ItemStack> { ingredient, _: UidContext ->
            if (ingredient.get(ModDataComponents.POWERED.get()) == true) java.lang.Boolean.TRUE else null
        }
        registration.registerSubtypeInterpreter(
            VanillaTypes.ITEM_STACK,
            ModItems.MAGNET_SWORD.get(),
            poweredInterpreter,
        )
        registration.registerSubtypeInterpreter(
            VanillaTypes.ITEM_STACK,
            ModItems.MAGNET_WAND.get(),
            poweredInterpreter,
        )
    }

    companion object {
        @JvmField
        val PLUGIN_UID: Identifier = MagneticsMod.id("jei_plugin")

        @JvmField
        val RECIPE_GUI: Identifier = MagneticsMod.id("textures/gui/jei.png")
    }
}
