package io.github.dawncraft.magnetics;

import io.github.dawncraft.magnetics.compat.CCCompat;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/**
 * Common mod compatibility helper.
 *
 * @author QingChenW
 */
public class CommonProxy
{
    public static final String JEI_MODID = "jei";
    public static final String CC_MODID = "computercraft";

    public static boolean isJEILoaded;
    public static boolean isCCLoaded;

    public static void init()
    {
        isJEILoaded = checkModExist(JEI_MODID);
        isCCLoaded = checkModExist(CC_MODID);
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event)
    {
        if (ModList.get().isLoaded(CC_MODID))
        {
            CCCompat.registerCapabilities(event);
        }
    }

    private static boolean checkModExist(String modid)
    {
        boolean isLoaded = ModList.get().isLoaded(modid);
        if (isLoaded)
        {
            String name = ModList.get().getModContainerById(modid)
                    .map(container -> container.getModInfo().getDisplayName())
                    .orElse(modid);
            MagneticsMod.logger().info(name + " was detected, enabling the feature.");
        }
        return isLoaded;
    }
}
