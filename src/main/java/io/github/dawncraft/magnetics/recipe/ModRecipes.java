package io.github.dawncraft.magnetics.recipe;

import io.github.dawncraft.magnetics.MagneticsMod;
import io.github.dawncraft.magnetics.api.recipe.LightningStrikeRecipeManager;
import io.github.dawncraft.magnetics.item.ModCreativeTabs;
import io.github.dawncraft.magnetics.item.ModItems;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;
import net.minecraft.world.level.block.Block;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.furnace.FurnaceFuelBurnTimeEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Register mod recipes.
 *
 * @author QingChenW
 */
@EventBusSubscriber(modid = MagneticsMod.MODID)
public class ModRecipes
{
    public static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS = DeferredRegister.create(Registries.RECIPE_SERIALIZER, MagneticsMod.MODID);

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<RecipeCardCloning>> CARD_CLONING = RECIPE_SERIALIZERS.register("card_cloning",
            () -> new SimpleCraftingRecipeSerializer<>(RecipeCardCloning::new));

    public static void init()
    {
        registerLightningStrikeRecipe(Items.IRON_INGOT, new ItemStack(ModItems.MAGNET_INGOT.get()));
        registerLightningStrikeRecipe(ModItems.MAGNET_SWORD.get(), new MagnetWeaponRecipe()
        {
            @Override
            public ItemStack getInputDelegate()
            {
                return new ItemStack(ModItems.MAGNET_SWORD.get());
            }
        });
        registerLightningStrikeRecipe(ModItems.MAGNET_WAND.get(), new MagnetWeaponRecipe()
        {
            @Override
            public ItemStack getInputDelegate()
            {
                return new ItemStack(ModItems.MAGNET_WAND.get());
            }
        });
    }

    @SubscribeEvent
    public static void getFurnaceFuelValue(FurnaceFuelBurnTimeEvent event)
    {
        if (event.getItemStack().getItem() == ModItems.MAGNET_DOOR.get())
        {
            event.setBurnTime(0);
        }
    }

    private static void registerLightningStrikeRecipe(Item input, ItemStack output)
    {
        registerLightningStrikeRecipe(input, new LightningStrikeRecipeManager.ItemRecipe(input, output));
    }

    private static void registerLightningStrikeRecipe(Block input, ItemStack output)
    {
        registerLightningStrikeRecipe(input.asItem(), output);
    }

    private static void registerLightningStrikeRecipe(Item input, LightningStrikeRecipeManager.IRecipe recipe)
    {
        LightningStrikeRecipeManager.getInstance().addRecipe(input, recipe);
    }

    private static void registerLightningStrikeRecipe(Block input, LightningStrikeRecipeManager.IRecipe recipe)
    {
        registerLightningStrikeRecipe(input.asItem(), recipe);
    }

    private static abstract class MagnetWeaponRecipe implements LightningStrikeRecipeManager.IRecipe
    {
        @Override
        public ItemStack getResult(ItemStack input)
        {
            ItemStack output = input.copy();
            ModCreativeTabs.setPowered(output, true);
            return output;
        }
    }
}
