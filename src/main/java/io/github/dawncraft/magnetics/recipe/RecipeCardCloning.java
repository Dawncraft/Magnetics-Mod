package io.github.dawncraft.magnetics.recipe;

import java.util.UUID;

import io.github.dawncraft.magnetics.item.ItemMagnetCard;
import io.github.dawncraft.magnetics.item.ModItems;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

public class RecipeCardCloning extends CustomRecipe
{
    public RecipeCardCloning(ResourceLocation id, CraftingBookCategory category)
    {
        super(id, category);
    }

    @Override
    public boolean canCraftInDimensions(int width, int height)
    {
        return width * height >= 2;
    }

    @Override
    public boolean matches(CraftingContainer inv, Level level)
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
    public ItemStack assemble(CraftingContainer inv, RegistryAccess registryAccess)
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
            CompoundTag nbt = source.getTag().copy();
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
    public NonNullList<ItemStack> getRemainingItems(CraftingContainer inv)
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
    public RecipeSerializer<?> getSerializer()
    {
        return ModRecipes.CARD_CLONING.get();
    }
}
