package io.github.dawncraft.magnetics.container;

import io.github.dawncraft.magnetics.MagneticsMod;
import net.minecraft.inventory.container.ContainerType;
import net.minecraftforge.common.extensions.IForgeContainerType;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Mod's Container Types
 *
 * @author QingChenW
 */
public class ModContainers
{
    public static final DeferredRegister<ContainerType<?>> CONTAINERS = DeferredRegister.create(ForgeRegistries.CONTAINERS, MagneticsMod.MODID);

    public static final RegistryObject<ContainerType<ContainerLightningArrester>> LIGHTNING_ARRESTER = CONTAINERS.register("lightning_arrester",
            () -> IForgeContainerType.create(ContainerLightningArrester::new));

    public static final RegistryObject<ContainerType<ContainerPosTerminal>> POS_TERMINAL = CONTAINERS.register("pos_terminal",
            () -> IForgeContainerType.create(ContainerPosTerminal::new));
}
