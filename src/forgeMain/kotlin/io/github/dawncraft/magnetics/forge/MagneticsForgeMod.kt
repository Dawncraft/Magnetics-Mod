package io.github.dawncraft.magnetics.forge

import io.github.dawncraft.magnetics.MagneticsMod
import io.github.dawncraft.magnetics.block.ModBlocks
import io.github.dawncraft.magnetics.blockentity.LightningArresterBlockEntity
import io.github.dawncraft.magnetics.blockentity.PosTerminalBlockEntity
import io.github.dawncraft.magnetics.client.gui.container.LightningArresterScreen
import io.github.dawncraft.magnetics.client.gui.container.PosTerminalScreen
import io.github.dawncraft.magnetics.client.renderer.blockentity.MagnetChestRenderer
import io.github.dawncraft.magnetics.client.renderer.entity.MagnetBallRenderer
import io.github.dawncraft.magnetics.event.MagneticsEvents
import io.github.dawncraft.magnetics.item.ModCreativeTabs
import io.github.dawncraft.magnetics.platform.MagneticsForgeConfig
import io.github.dawncraft.magnetics.platform.MagneticsForgeNetwork
import io.github.dawncraft.magnetics.potion.ModMobEffects
import io.github.dawncraft.magnetics.registry.RegistryGroup
import net.minecraft.client.core.registries.ClientRegistries
import net.minecraft.client.gui.screens.MenuScreens
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider
import net.minecraft.client.renderer.entity.EntityRendererProvider
import net.minecraft.core.Direction
import net.minecraft.world.entity.ai.village.poi.PoiTypes
import net.minecraftforge.common.capabilities.Capability
import net.minecraftforge.common.capabilities.ForgeCapabilities
import net.minecraftforge.common.capabilities.ICapabilityProvider
import net.minecraftforge.common.util.LazyOptional
import net.minecraftforge.event.AttachCapabilitiesEvent
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent
import net.minecraftforge.event.TickEvent
import net.minecraftforge.event.entity.player.AttackEntityEvent
import net.minecraftforge.eventbus.api.bus.BusGroup
import net.minecraftforge.fml.common.Mod
import net.minecraftforge.fml.config.ModConfig
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext
import net.minecraftforge.fml.loading.FMLEnvironment
import net.minecraftforge.items.IItemHandler
import net.minecraftforge.items.wrapper.InvWrapper
import net.minecraftforge.items.wrapper.SidedInvWrapper
import net.minecraftforge.registries.DeferredRegister
import net.minecraftforge.registries.GameData
import net.minecraftforge.registries.IdMappingEvent
import net.minecraftforge.registries.RegisterEvent
import java.util.EnumMap
import java.util.function.Predicate
import java.util.function.Supplier

@Mod(MagneticsMod.MOD_ID)
class MagneticsForgeMod(context: FMLJavaModLoadingContext) {
    init {
        MagneticsMod.bootstrapRegistries()
        context.registerConfig(
            ModConfig.Type.COMMON,
            MagneticsForgeConfig.SPEC,
            "${MagneticsMod.MOD_ID}-common.toml",
        )
        MagneticsForgeNetwork.init()

        val modBusGroup = context.modBusGroup
        RegisterEvent.getBus(modBusGroup).addListener(::onRegister)
        FMLCommonSetupEvent.getBus(modBusGroup).addListener(::onCommonSetup)
        IdMappingEvent.BUS.addListener { registerLightningArresterPoi() }
        BuildCreativeModeTabContentsEvent.BUS.addListener(::onBuildCreativeTabs)

        if (FMLEnvironment.dist.isClient) {
            MagneticsForgeClient.init(modBusGroup)
        }

        AttachCapabilitiesEvent.BlockEntities.BUS.addListener(::onAttachBlockEntityCapabilities)

        TickEvent.PlayerTickEvent.Post.BUS.addListener { event ->
            MagneticsEvents.onPlayerTick(event.player())
        }
        AttackEntityEvent.BUS.addListener(
            Predicate { event ->
                ModMobEffects.shouldPreventAttack(event.entity)
            },
        )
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
            registerLightningArresterPoi()
            MagneticsMod.commonSetup()
        }
    }

    private fun registerLightningArresterPoi() {
        if (!ModBlocks.LIGHTNING_ARRESTER.isBound()) return
        val stateToPoi = GameData.PoiTypeCallbacks.getStateToPoi()
        for (state in ModBlocks.LIGHTNING_ARRESTER.get().stateDefinition.possibleStates) {
            stateToPoi.putIfAbsent(state, PoiTypes.LIGHTNING_ROD)
        }
    }

    private fun onBuildCreativeTabs(event: BuildCreativeModeTabContentsEvent) {
        ModCreativeTabs.populateVanillaTab(event.tabKey) { stack ->
            event.accept(stack)
        }
    }

    private fun onAttachBlockEntityCapabilities(event: AttachCapabilitiesEvent.BlockEntities) {
        when (val blockEntity = event.`object`) {
            is LightningArresterBlockEntity -> {
                val sidedHandlers = EnumMap<Direction, LazyOptional<IItemHandler>>(Direction::class.java)
                for (direction in Direction.entries) {
                    sidedHandlers[direction] = LazyOptional.of { SidedInvWrapper(blockEntity, direction) }
                }
                val unsidedHandler = LazyOptional.of<IItemHandler> { InvWrapper(blockEntity) }

                event.addCapability(
                    ITEM_HANDLER_CAPABILITY_ID,
                    object : ICapabilityProvider {
                        override fun <T : Any> getCapability(capability: Capability<T>, side: Direction?): LazyOptional<T> {
                            if (capability === ForgeCapabilities.ITEM_HANDLER) {
                                val target = if (side != null) sidedHandlers[side]!! else unsidedHandler
                                return target.cast()
                            }
                            return LazyOptional.empty()
                        }
                    },
                )
                event.addListener {
                    sidedHandlers.values.forEach(LazyOptional<*>::invalidate)
                    unsidedHandler.invalidate()
                }
            }
            is PosTerminalBlockEntity -> {
                val handler = LazyOptional.of<IItemHandler> { InvWrapper(blockEntity) }
                event.addCapability(
                    ITEM_HANDLER_CAPABILITY_ID,
                    object : ICapabilityProvider {
                        override fun <T : Any> getCapability(capability: Capability<T>, side: Direction?): LazyOptional<T> {
                            if (capability === ForgeCapabilities.ITEM_HANDLER) {
                                return handler.cast()
                            }
                            return LazyOptional.empty()
                        }
                    },
                )
                event.addListener(handler::invalidate)
            }
        }
    }

    private object MagneticsForgeClient {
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

        fun init(modBusGroup: BusGroup) {
            MENU_SCREENS.register(modBusGroup)
            ENTITY_RENDERERS.register(modBusGroup)
            BLOCK_ENTITY_RENDERERS.register(modBusGroup)
        }
    }

    companion object {
        private val ITEM_HANDLER_CAPABILITY_ID = MagneticsMod.id("item_handler")
    }
}
