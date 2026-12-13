package io.github.dawncraft.magnetics.fabric

import io.github.dawncraft.magnetics.blockentity.ModBlockEntities
import io.github.dawncraft.magnetics.client.gui.container.LightningArresterScreen
import io.github.dawncraft.magnetics.client.gui.container.PosTerminalScreen
import io.github.dawncraft.magnetics.client.renderer.blockentity.MagnetChestRenderer
import io.github.dawncraft.magnetics.client.renderer.entity.MagnetBallRenderer
import io.github.dawncraft.magnetics.container.ModMenuTypes
import io.github.dawncraft.magnetics.entity.ModEntityTypes
import net.fabricmc.api.ClientModInitializer
import net.minecraft.client.core.registries.BuiltInClientRegistries
import net.minecraft.client.gui.screens.MenuScreens
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider
import net.minecraft.client.renderer.entity.EntityRendererProvider
import net.minecraft.core.Registry

class MagneticsFabricClientMod : ClientModInitializer {
    override fun onInitializeClient() {
        Registry.register(
            BuiltInClientRegistries.MENU_SCREEN,
            ModMenuTypes.LIGHTNING_ARRESTER.id,
            MenuScreens.ScreenConstructor(::LightningArresterScreen),
        )
        Registry.register(
            BuiltInClientRegistries.MENU_SCREEN,
            ModMenuTypes.POS_TERMINAL.id,
            MenuScreens.ScreenConstructor(::PosTerminalScreen),
        )
        Registry.register(
            BuiltInClientRegistries.ENTITY_RENDERER,
            ModEntityTypes.MAGNET_BALL.id,
            EntityRendererProvider(::MagnetBallRenderer),
        )
        Registry.register(
            BuiltInClientRegistries.BLOCK_ENTITY_RENDERER,
            ModBlockEntities.MAGNET_CHEST.id,
            BlockEntityRendererProvider(::MagnetChestRenderer),
        )
    }
}
