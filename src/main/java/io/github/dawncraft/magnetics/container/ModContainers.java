package io.github.dawncraft.magnetics.container;

import io.github.dawncraft.magnetics.MagneticsMod;
import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * Mod's Menu Types
 *
 * @author QingChenW
 */
public class ModContainers
{
    public static final DeferredRegister<MenuType<?>> CONTAINERS = DeferredRegister.create(ForgeRegistries.MENU_TYPES, MagneticsMod.MODID);

    public static final RegistryObject<MenuType<ContainerLightningArrester>> LIGHTNING_ARRESTER = CONTAINERS.register("lightning_arrester",
            () -> IForgeMenuType.create(ContainerLightningArrester::new));

    public static final RegistryObject<MenuType<ContainerPosTerminal>> POS_TERMINAL = CONTAINERS.register("pos_terminal",
            () -> IForgeMenuType.create(ContainerPosTerminal::new));
}
