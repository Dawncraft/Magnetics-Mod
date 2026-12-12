package io.github.dawncraft.magnetics.recipe;

import io.github.dawncraft.magnetics.MagneticsMod;
import io.github.dawncraft.magnetics.api.recipe.LightningStrikeRecipeManager;
import io.github.dawncraft.magnetics.item.ModItems;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.event.furnace.FurnaceFuelBurnTimeEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * Register mod recipes.
 *
 * @author QingChenW
 */
@Mod.EventBusSubscriber(modid = MagneticsMod.MODID)
public class ModRecipes
{
    public static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS = DeferredRegister.create(ForgeRegistries.RECIPE_SERIALIZERS, MagneticsMod.MODID);

    public static final RegistryObject<RecipeSerializer<RecipeCardCloning>> CARD_CLONING = RECIPE_SERIALIZERS.register("card_cloning",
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
            output.getOrCreateTag().putBoolean("isPowered", true);
            return output;
        }
    }
}
