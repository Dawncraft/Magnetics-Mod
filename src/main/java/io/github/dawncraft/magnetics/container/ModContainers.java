package io.github.dawncraft.magnetics.container;

import io.github.dawncraft.magnetics.MagneticsMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Mod's Menu Types
 *
 * @author QingChenW
 */
public class ModContainers
{
    public static final DeferredRegister<MenuType<?>> CONTAINERS = DeferredRegister.create(Registries.MENU, MagneticsMod.MODID);

    public static final DeferredHolder<MenuType<?>, MenuType<ContainerLightningArrester>> LIGHTNING_ARRESTER = CONTAINERS.register("lightning_arrester",
            () -> IMenuTypeExtension.create(ContainerLightningArrester::new));

    public static final DeferredHolder<MenuType<?>, MenuType<ContainerPosTerminal>> POS_TERMINAL = CONTAINERS.register("pos_terminal",
            () -> IMenuTypeExtension.create(ContainerPosTerminal::new));
}
