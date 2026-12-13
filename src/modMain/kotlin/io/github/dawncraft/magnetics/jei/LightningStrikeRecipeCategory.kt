package io.github.dawncraft.magnetics.jei

import io.github.dawncraft.magnetics.MagneticsMod
import io.github.dawncraft.magnetics.block.ModBlocks
import io.github.dawncraft.magnetics.recipe.LightningStrikeRecipe
import mezz.jei.api.constants.VanillaTypes
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder
import mezz.jei.api.gui.drawable.IDrawable
import mezz.jei.api.gui.ingredient.IRecipeSlotsView
import mezz.jei.api.helpers.IGuiHelper
import mezz.jei.api.recipe.IFocusGroup
import mezz.jei.api.recipe.RecipeIngredientRole
import mezz.jei.api.recipe.category.IRecipeCategory
import mezz.jei.api.recipe.types.IRecipeType
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.network.chat.Component
import net.minecraft.world.item.ItemStack

class LightningStrikeRecipeCategory(
    guiHelper: IGuiHelper,
) : IRecipeCategory<LightningStrikeRecipe> {

    private val icon: IDrawable =
        guiHelper.createDrawableIngredient(VanillaTypes.ITEM_STACK, ItemStack(ModBlocks.LIGHTNING_ARRESTER.get()))
    private val background: IDrawable =
        guiHelper.createDrawable(MagneticsJeiPlugin.RECIPE_GUI, 0, 0, 78, 44)

    override fun getRecipeType(): IRecipeType<LightningStrikeRecipe> = RECIPE_TYPE

    override fun getTitle(): Component =
        Component.translatable("gui.magnetics.jei.category.lightingStrike")

    override fun getWidth(): Int = background.width

    override fun getHeight(): Int = background.height

    override fun getIcon(): IDrawable = icon

    override fun setRecipe(builder: IRecipeLayoutBuilder, recipe: LightningStrikeRecipe, focuses: IFocusGroup) {
        builder.addSlot(RecipeIngredientRole.INPUT, 1, 27).add(recipe.input())
        builder.addSlot(RecipeIngredientRole.OUTPUT, 61, 27).add(recipe.resultTemplate)
    }

    override fun draw(
        recipe: LightningStrikeRecipe,
        recipeSlotsView: IRecipeSlotsView,
        guiGraphics: GuiGraphicsExtractor,
        mouseX: Double,
        mouseY: Double,
    ) {
        background.draw(guiGraphics, 0, 0)
    }

    companion object {
        @JvmField
        val RECIPE_TYPE: IRecipeType<LightningStrikeRecipe> =
            IRecipeType.create(MagneticsMod.MOD_ID, "lightning_strike", LightningStrikeRecipe::class.java)
    }
}
