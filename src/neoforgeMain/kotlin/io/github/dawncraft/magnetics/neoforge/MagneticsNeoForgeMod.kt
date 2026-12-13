package io.github.dawncraft.magnetics.neoforge

import io.github.dawncraft.magnetics.MagneticsMod
import io.github.dawncraft.magnetics.block.ModBlocks
import io.github.dawncraft.magnetics.blockentity.ModBlockEntities
import io.github.dawncraft.magnetics.client.gui.container.LightningArresterScreen
import io.github.dawncraft.magnetics.client.gui.container.PosTerminalScreen
import io.github.dawncraft.magnetics.client.renderer.blockentity.MagnetChestRenderer
import io.github.dawncraft.magnetics.client.renderer.entity.MagnetBallRenderer
import io.github.dawncraft.magnetics.event.MagneticsEvents
import io.github.dawncraft.magnetics.item.ModCreativeTabs
import io.github.dawncraft.magnetics.neoforge.compat.MagneticsNeoForgeCcCompat
import io.github.dawncraft.magnetics.network.ServerboundWriteCardPayload
import io.github.dawncraft.magnetics.platform.MagneticsNeoForgeClientRecipes
import io.github.dawncraft.magnetics.platform.MagneticsNeoForgeConfig
import io.github.dawncraft.magnetics.potion.ModMobEffects
import io.github.dawncraft.magnetics.recipe.ModRecipeTypes
import io.github.dawncraft.magnetics.registry.RegistryGroup
import net.minecraft.client.core.registries.ClientRegistries
import net.minecraft.client.gui.screens.MenuScreens
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider
import net.minecraft.client.renderer.entity.EntityRendererProvider
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.entity.ai.village.poi.PoiTypeIds
import net.neoforged.bus.api.IEventBus
import net.neoforged.fml.ModContainer
import net.neoforged.fml.common.Mod
import net.neoforged.fml.config.ModConfig
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent
import net.neoforged.fml.loading.FMLEnvironment
import net.neoforged.neoforge.capabilities.Capabilities
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent
import net.neoforged.neoforge.client.event.RecipesReceivedEvent
import net.neoforged.neoforge.common.NeoForge
import net.neoforged.neoforge.common.world.poi.ExtendPoiTypesEvent
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent
import net.neoforged.neoforge.event.OnDatapackSyncEvent
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent
import net.neoforged.neoforge.event.tick.PlayerTickEvent
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent
import net.neoforged.neoforge.registries.DeferredRegister
import net.neoforged.neoforge.registries.RegisterEvent
import net.neoforged.neoforge.transfer.item.VanillaContainerWrapper
import net.neoforged.neoforge.transfer.item.WorldlyContainerWrapper
import java.util.function.Supplier

@Mod(MagneticsMod.MOD_ID)
class MagneticsNeoForgeMod(
    modEventBus: IEventBus,
    modContainer: ModContainer,
) {
    init {
        MagneticsMod.bootstrapRegistries()
        modContainer.registerConfig(
            ModConfig.Type.STARTUP,
            MagneticsNeoForgeConfig.SPEC,
            "${MagneticsMod.MOD_ID}-common.toml",
        )

        modEventBus.addListener(::onRegister)
        modEventBus.addListener(::onCommonSetup)
        modEventBus.addListener(::onExtendPoiTypes)
        modEventBus.addListener(::onRegisterPayloads)
        modEventBus.addListener(::onRegisterCapabilities)
        modEventBus.addListener(::onBuildCreativeTabs)

        if (FMLEnvironment.getDist().isClient) {
            MagneticsNeoForgeClient.init(modEventBus)
        }

        NeoForge.EVENT_BUS.addListener { event: OnDatapackSyncEvent ->
            event.sendRecipes(ModRecipeTypes.LIGHTNING_STRIKE.get())
        }
        NeoForge.EVENT_BUS.addListener { event: PlayerTickEvent.Post ->
            MagneticsEvents.onPlayerTick(event.entity)
        }
        NeoForge.EVENT_BUS.addListener { event: AttackEntityEvent ->
            if (ModMobEffects.shouldPreventAttack(event.entity)) {
                event.isCanceled = true
            }
        }
    }

    private fun onRegister(event: RegisterEvent) {
        for (group in MagneticsMod.ALL_REGISTRY_GROUPS) {
            if (event.registryKey == group.registryKey) {
                registerGroup(event, group)
            }
        }
    }

    private fun <R : Any> registerGroup(event: RegisterEvent, group: RegistryGroup<R>) {
        event.register(group.registryKey) { helper ->
            for (entry in group.entries) {
                helper.register(entry.id, entry.createAndBind())
            }
        }
    }

    private fun onCommonSetup(event: FMLCommonSetupEvent) {
        event.enqueueWork {
            MagneticsMod.commonSetup()
        }
    }

    private fun onExtendPoiTypes(event: ExtendPoiTypesEvent) {
        event.addBlockToPoi(PoiTypeIds.LIGHTNING_ROD, ModBlocks.LIGHTNING_ARRESTER.get())
    }

    private fun onRegisterPayloads(event: RegisterPayloadHandlersEvent) {
        event.registrar("1").playToServer(
            ServerboundWriteCardPayload.TYPE,
            ServerboundWriteCardPayload.STREAM_CODEC,
        ) { payload, context ->
            context.enqueueWork {
                val player = context.player() as? ServerPlayer ?: return@enqueueWork
                ServerboundWriteCardPayload.handle(payload, player)
            }
        }
    }

    private fun onRegisterCapabilities(event: RegisterCapabilitiesEvent) {
        event.registerBlockEntity(Capabilities.Item.BLOCK, ModBlockEntities.LIGHTNING_ARRESTER.get()) { blockEntity, side ->
            if (side != null) WorldlyContainerWrapper(blockEntity, side) else VanillaContainerWrapper.of(blockEntity)
        }
        event.registerBlockEntity(Capabilities.Item.BLOCK, ModBlockEntities.POS_TERMINAL.get()) { blockEntity, _ ->
            VanillaContainerWrapper.of(blockEntity)
        }
        if (MagneticsMod.isCcLoaded) {
            MagneticsNeoForgeCcCompat.registerCapabilities(event)
        }
    }

    private fun onBuildCreativeTabs(event: BuildCreativeModeTabContentsEvent) {
        ModCreativeTabs.populateVanillaTab(event.tabKey) { stack ->
            event.accept(stack)
        }
    }

    private object MagneticsNeoForgeClient {
        private val MENU_SCREENS = DeferredRegister.create(ClientRegistries.MENU_SCREEN, MagneticsMod.MOD_ID)
        private val ENTITY_RENDERERS = DeferredRegister.create(ClientRegistries.ENTITY_RENDERER, MagneticsMod.MOD_ID)
        private val BLOCK_ENTITY_RENDERERS =
            DeferredRegister.create(ClientRegistries.BLOCK_ENTITY_RENDERER, MagneticsMod.MOD_ID)

        init {
            MENU_SCREENS.register(
                "lightning_arrester",
                Supplier { MenuScreens.ScreenConstructor(::LightningArresterScreen) },
            )
            MENU_SCREENS.register(
                "pos_terminal",
                Supplier { MenuScreens.ScreenConstructor(::PosTerminalScreen) },
            )
            ENTITY_RENDERERS.register(
                "magnet_ball",
                Supplier { EntityRendererProvider(::MagnetBallRenderer) },
            )
            BLOCK_ENTITY_RENDERERS.register(
                "magnet_chest",
                Supplier { BlockEntityRendererProvider(::MagnetChestRenderer) },
            )
        }

        fun init(modEventBus: IEventBus) {
            MENU_SCREENS.register(modEventBus)
            ENTITY_RENDERERS.register(modEventBus)
            BLOCK_ENTITY_RENDERERS.register(modEventBus)
            NeoForge.EVENT_BUS.addListener { event: RecipesReceivedEvent ->
                val type = ModRecipeTypes.LIGHTNING_STRIKE.get()
                if (type in event.recipeTypes) {
                    MagneticsNeoForgeClientRecipes.syncedRecipes =
                        event.recipeMap.byType(type).map { it.value() }
                }
            }
            NeoForge.EVENT_BUS.addListener { _: ClientPlayerNetworkEvent.LoggingOut ->
                MagneticsNeoForgeClientRecipes.syncedRecipes = emptyList()
            }
        }
    }
}
