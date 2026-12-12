package io.github.dawncraft.magnetics.jei;

import net.minecraft.world.item.ItemStack;

public class LightningStrikeRecipe
{
    private final ItemStack input;
    private final ItemStack output;

    public LightningStrikeRecipe(ItemStack input, ItemStack output)
    {
        this.input = input;
        this.output = output;
    }

    public ItemStack getInput()
    {
        return this.input;
    }

    public ItemStack getOutput()
    {
        return this.output;
    }
}
