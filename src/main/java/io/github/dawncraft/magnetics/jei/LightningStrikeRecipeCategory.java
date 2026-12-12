package io.github.dawncraft.magnetics.jei;

import io.github.dawncraft.magnetics.MagneticsMod;
import io.github.dawncraft.magnetics.block.ModBlocks;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.IRecipeLayout;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IGuiItemStackGroup;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.ingredients.IIngredients;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.client.resources.I18n;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

public class LightningStrikeRecipeCategory implements IRecipeCategory<LightningStrikeRecipe>
{
    public static final ResourceLocation UID = new ResourceLocation(MagneticsMod.MODID, "lightning_strike");
    protected static final int INPUT_SLOT = 0;
    protected static final int OUTPUT_SLOT = 1;

    private final IDrawable icon;
    private final IDrawable background;

    public LightningStrikeRecipeCategory(IGuiHelper guiHelper)
    {
        this.icon = guiHelper.createDrawableIngredient(new ItemStack(ModBlocks.LIGHTNING_ARRESTER.get()));
        this.background = guiHelper.createDrawable(MagneticsJEIPlugin.RECIPE_GUI, 0, 0, 78, 44);
    }

    @Override
    public ResourceLocation getUid()
    {
        return UID;
    }

    @Override
    public Class<? extends LightningStrikeRecipe> getRecipeClass()
    {
        return LightningStrikeRecipe.class;
    }

    @Override
    public String getTitle()
    {
        return I18n.get("gui.magnetics.jei.category.lightingStrike");
    }

    @Override
    public IDrawable getBackground()
    {
        return this.background;
    }

    @Override
    public IDrawable getIcon()
    {
        return this.icon;
    }

    @Override
    public void setIngredients(LightningStrikeRecipe recipe, IIngredients ingredients)
    {
        ingredients.setInput(VanillaTypes.ITEM, recipe.getInput());
        ingredients.setOutput(VanillaTypes.ITEM, recipe.getOutput());
    }

    @Override
    public void setRecipe(IRecipeLayout recipeLayout, LightningStrikeRecipe recipe, IIngredients ingredients)
    {
        IGuiItemStackGroup guiItemStacks = recipeLayout.getItemStacks();

        guiItemStacks.init(INPUT_SLOT, true, 0, 26);
        guiItemStacks.init(OUTPUT_SLOT, false, 60, 26);

        guiItemStacks.set(ingredients);
    }
}
