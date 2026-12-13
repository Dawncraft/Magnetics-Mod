package io.github.dawncraft.magnetics.container

import io.github.dawncraft.magnetics.platform.MagneticsPlatform
import io.github.dawncraft.magnetics.registry.RegistryEntry
import io.github.dawncraft.magnetics.registry.RegistryGroup
import net.minecraft.core.registries.Registries
import net.minecraft.world.flag.FeatureFlags
import net.minecraft.world.inventory.MenuType

object ModMenuTypes {
    val MENU_TYPES = RegistryGroup(Registries.MENU)

    val LIGHTNING_ARRESTER: RegistryEntry<MenuType<*>, MenuType<LightningArresterMenu>> =
        MENU_TYPES.register("lightning_arrester") {
            MenuType(::LightningArresterMenu, FeatureFlags.DEFAULT_FLAGS)
        }

    val POS_TERMINAL: RegistryEntry<MenuType<*>, MenuType<PosTerminalMenu>> =
        MENU_TYPES.register("pos_terminal") {
            MagneticsPlatform.createBlockPosMenuType(::PosTerminalMenu)
        }
}
