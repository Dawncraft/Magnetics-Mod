package io.github.dawncraft.magnetics.recipe;

import java.util.UUID;

import io.github.dawncraft.magnetics.item.ItemMagnetCard;
import io.github.dawncraft.magnetics.item.ModItems;
import net.minecraft.inventory.CraftingInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipeSerializer;
import net.minecraft.item.crafting.SpecialRecipe;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.util.NonNullList;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

public class RecipeCardCloning extends SpecialRecipe
{
    public RecipeCardCloning(ResourceLocation id)
    {
        super(id);
    }

    @Override
    public boolean canCraftInDimensions(int width, int height)
    {
        return width * height >= 2;
    }

    @Override
    public boolean matches(CraftingInventory inv, World world)
    {
        ItemStack source = ItemStack.EMPTY;
        int targetCount = 0;

        for (int j = 0; j < inv.getContainerSize(); ++j)
        {
            ItemStack stack = inv.getItem(j);
            if (!stack.isEmpty())
            {
                if (stack.getItem() == ModItems.MAGNET_CARD.get())
                {
                    if (stack.hasTag())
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
    public ItemStack assemble(CraftingInventory inv)
    {
        ItemStack source = ItemStack.EMPTY;
        int targetCount = 0;

        for (int j = 0; j < inv.getContainerSize(); ++j)
        {
            ItemStack stack = inv.getItem(j);
            if (!stack.isEmpty())
            {
                if (stack.getItem() == ModItems.MAGNET_CARD.get())
                {
                    if (stack.hasTag())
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
            ItemStack target = new ItemStack(ModItems.MAGNET_CARD.get(), targetCount);
            CompoundNBT nbt = source.getTag().copy();
            nbt.putString("UUID", UUID.randomUUID().toString());
            target.setTag(nbt);
            return target;
        }
        else
        {
            return ItemStack.EMPTY;
        }
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(CraftingInventory inv)
    {
        NonNullList<ItemStack> nonnulllist = NonNullList.withSize(inv.getContainerSize(), ItemStack.EMPTY);
        for (int i = 0; i < nonnulllist.size(); ++i)
        {
            ItemStack stack = inv.getItem(i);
            if (stack.getItem() instanceof ItemMagnetCard && stack.hasTag())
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
    public IRecipeSerializer<?> getSerializer()
    {
        return ModRecipes.CARD_CLONING.get();
    }
}
