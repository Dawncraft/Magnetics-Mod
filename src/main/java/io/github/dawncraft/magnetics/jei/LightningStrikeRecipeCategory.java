package io.github.dawncraft.magnetics.jei;

import io.github.dawncraft.magnetics.MagneticsMod;
import io.github.dawncraft.magnetics.block.ModBlocks;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

public class LightningStrikeRecipeCategory implements IRecipeCategory<LightningStrikeRecipe>
{
    public static final RecipeType<LightningStrikeRecipe> RECIPE_TYPE = RecipeType.create(MagneticsMod.MODID, "lightning_strike", LightningStrikeRecipe.class);

    private final IDrawable icon;
    private final IDrawable background;

    public LightningStrikeRecipeCategory(IGuiHelper guiHelper)
    {
        this.icon = guiHelper.createDrawableIngredient(VanillaTypes.ITEM_STACK, new ItemStack(ModBlocks.LIGHTNING_ARRESTER.get()));
        this.background = guiHelper.createDrawable(MagneticsJEIPlugin.RECIPE_GUI, 0, 0, 78, 44);
    }

    @Override
    public RecipeType<LightningStrikeRecipe> getRecipeType()
    {
        return RECIPE_TYPE;
    }

    @Override
    public Component getTitle()
    {
        return Component.translatable("gui.magnetics.jei.category.lightingStrike");
    }

    @Override
    public int getWidth()
    {
        return this.background.getWidth();
    }

    @Override
    public int getHeight()
    {
        return this.background.getHeight();
    }

    @Override
    public IDrawable getIcon()
    {
        return this.icon;
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, LightningStrikeRecipe recipe, IFocusGroup focuses)
    {
        builder.addSlot(RecipeIngredientRole.INPUT, 1, 27).addItemStack(recipe.getInput());
        builder.addSlot(RecipeIngredientRole.OUTPUT, 61, 27).addItemStack(recipe.getOutput());
    }

    @Override
    public void draw(LightningStrikeRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics guiGraphics, double mouseX, double mouseY)
    {
        this.background.draw(guiGraphics, 0, 0);
    }
}
