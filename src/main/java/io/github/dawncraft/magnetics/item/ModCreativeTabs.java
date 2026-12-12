package io.github.dawncraft.magnetics.item;

import io.github.dawncraft.magnetics.MagneticsMod;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;

/**
 * Mod's creative tabs
 *
 * @author QingChenW
 */
public class ModCreativeTabs
{
    public static final ItemGroup MAGNETICS = new ItemGroup(MagneticsMod.MODID)
    {
        @Override
        public ItemStack makeIcon()
        {
            return new ItemStack(ModItems.MAGNET.get());
        }
    };
}
