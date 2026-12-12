package io.github.dawncraft.magnetics.jei;

import java.util.ArrayList;
import java.util.List;

import io.github.dawncraft.magnetics.MagneticsMod;
import io.github.dawncraft.magnetics.api.recipe.LightningStrikeRecipeManager;
import io.github.dawncraft.magnetics.block.ModBlocks;
import io.github.dawncraft.magnetics.item.ModItems;
import io.github.dawncraft.magnetics.recipe.LightningStrikeRecipeManagerImpl;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.ingredients.subtypes.IIngredientSubtypeInterpreter;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.registration.ISubtypeRegistration;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

@JeiPlugin
public class MagneticsJEIPlugin implements IModPlugin
{
    public static final ResourceLocation PLUGIN_UID = new ResourceLocation(MagneticsMod.MODID, "jei_plugin");
    public static final ResourceLocation RECIPE_GUI = new ResourceLocation(MagneticsMod.MODID, "textures/gui/jei.png");

    @Override
    public ResourceLocation getPluginUid()
    {
        return PLUGIN_UID;
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration)
    {
        registration.addRecipeCategories(new LightningStrikeRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration)
    {
        List<LightningStrikeRecipe> recipes = new ArrayList<>();
        for (LightningStrikeRecipeManager.IRecipe recipe : LightningStrikeRecipeManagerImpl.INSTANCE.getRecipes().values())
        {
            ItemStack input = recipe.getInputDelegate();
            recipes.add(new LightningStrikeRecipe(input, recipe.getResult(input)));
        }
        registration.addRecipes(recipes, LightningStrikeRecipeCategory.UID);
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration)
    {
        registration.addRecipeCatalyst(new ItemStack(ModBlocks.LIGHTNING_ARRESTER.get()), LightningStrikeRecipeCategory.UID);
    }

    @Override
    public void registerItemSubtypes(ISubtypeRegistration registration)
    {
        registration.registerSubtypeInterpreter(ModItems.MAGNET_SWORD.get(), (stack, context) -> IIngredientSubtypeInterpreter.NONE);
        registration.registerSubtypeInterpreter(ModItems.MAGNET_WAND.get(), (stack, context) -> IIngredientSubtypeInterpreter.NONE);
    }
}
