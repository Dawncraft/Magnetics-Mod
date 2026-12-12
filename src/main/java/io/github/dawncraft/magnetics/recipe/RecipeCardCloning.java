package io.github.dawncraft.magnetics.recipe;

import java.util.UUID;

import io.github.dawncraft.magnetics.component.MagnetCardData;
import io.github.dawncraft.magnetics.component.ModDataComponents;
import io.github.dawncraft.magnetics.item.ItemMagnetCard;
import io.github.dawncraft.magnetics.item.ModItems;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

public class RecipeCardCloning extends CustomRecipe
{
    public RecipeCardCloning(CraftingBookCategory category)
    {
        super(category);
    }

    @Override
    public boolean canCraftInDimensions(int width, int height)
    {
        return width * height >= 2;
    }

    @Override
    public boolean matches(CraftingInput inv, Level level)
    {
        ItemStack source = ItemStack.EMPTY;
        int targetCount = 0;

        for (int j = 0; j < inv.size(); ++j)
        {
            ItemStack stack = inv.getItem(j);
            if (!stack.isEmpty())
            {
                if (stack.is(ModItems.MAGNET_CARD.get()))
                {
                    if (ItemMagnetCard.hasCardData(stack))
                    {
                        if (!source.isEmpty())
                        {
                            return false;
                        }
                        source = stack;
                    }
                    else
                    {
                        ++targetCount;
                    }
                }
                else
                {
                    return false;
                }
            }
        }

        return !source.isEmpty() && targetCount > 0;
    }

    @Override
    public ItemStack assemble(CraftingInput inv, HolderLookup.Provider registries)
    {
        ItemStack source = ItemStack.EMPTY;
        int targetCount = 0;

        for (int j = 0; j < inv.size(); ++j)
        {
            ItemStack stack = inv.getItem(j);
            if (!stack.isEmpty())
            {
                if (stack.is(ModItems.MAGNET_CARD.get()))
                {
                    if (ItemMagnetCard.hasCardData(stack))
                    {
                        if (!source.isEmpty())
                        {
                            return ItemStack.EMPTY;
                        }
                        source = stack;
                    }
                    else
                    {
                        ++targetCount;
                    }
                }
                else
                {
                    return ItemStack.EMPTY;
                }
            }
        }

        if (!source.isEmpty() && targetCount >= 1)
        {
            MagnetCardData sourceData = source.get(ModDataComponents.CARD_DATA.get());
            if (sourceData == null)
            {
                return ItemStack.EMPTY;
            }
            ItemStack target = new ItemStack(ModItems.MAGNET_CARD.get(), targetCount);
            target.set(ModDataComponents.CARD_DATA.get(), sourceData.withUuid(UUID.randomUUID().toString()));
            return target;
        }
        else
        {
            return ItemStack.EMPTY;
        }
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(CraftingInput inv)
    {
        NonNullList<ItemStack> nonnulllist = NonNullList.withSize(inv.size(), ItemStack.EMPTY);
        for (int i = 0; i < nonnulllist.size(); ++i)
        {
            ItemStack stack = inv.getItem(i);
            if (stack.getItem() instanceof ItemMagnetCard && ItemMagnetCard.hasCardData(stack))
            {
                ItemStack oldstack = stack.copy();
                oldstack.setCount(1);
                nonnulllist.set(i, oldstack);
                break;
            }
        }
        return nonnulllist;
    }

    @Override
    public RecipeSerializer<?> getSerializer()
    {
        return ModRecipes.CARD_CLONING.get();
    }
}
