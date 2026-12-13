package io.github.dawncraft.magnetics.fabric

import io.github.dawncraft.magnetics.MagneticsMod
import io.github.dawncraft.magnetics.block.ModBlocks
import io.github.dawncraft.magnetics.blockentity.ModBlockEntities
import io.github.dawncraft.magnetics.event.MagneticsEvents
import io.github.dawncraft.magnetics.fabric.compat.MagneticsFabricCcCompat
import io.github.dawncraft.magnetics.item.ModCreativeTabs
import io.github.dawncraft.magnetics.network.ServerboundWriteCardPayload
import io.github.dawncraft.magnetics.platform.MagneticsFabricConfig
import io.github.dawncraft.magnetics.potion.ModMobEffects
import io.github.dawncraft.magnetics.recipe.ModRecipeSerializers
import io.github.dawncraft.magnetics.registry.RegistryGroup
import net.fabricmc.api.ModInitializer
import net.fabricmc.fabric.api.biome.v1.BiomeModifications
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents
import net.fabricmc.fabric.api.event.player.AttackEntityCallback
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking
import net.fabricmc.fabric.api.recipe.v1.sync.RecipeSynchronization
import net.fabricmc.fabric.api.transfer.v1.item.ContainerStorage
import net.fabricmc.fabric.api.transfer.v1.item.ItemStorage
import net.minecraft.core.Registry
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.core.registries.Registries
import net.minecraft.resources.ResourceKey
import net.minecraft.world.InteractionResult
import net.minecraft.world.entity.ai.village.poi.PoiTypes
import net.minecraft.world.level.levelgen.GenerationStep

class MagneticsFabricMod : ModInitializer {
    override fun onInitialize() {
        MagneticsFabricConfig.ensureLoaded()
        MagneticsMod.bootstrapRegistries()

        for (group in MagneticsMod.ALL_REGISTRY_GROUPS) {
            registerGroup(group)
        }

        val arresterStates = LinkedHashSet(ModBlocks.LIGHTNING_ARRESTER.get().stateDefinition.possibleStates)
        PoiTypes.registerBlockStates(PoiTypes.LIGHTNING_ROD, arresterStates)

        MagneticsMod.commonSetup()
        if (MagneticsMod.isCcLoaded) {
            MagneticsFabricCcCompat.register()
        }
        RecipeSynchronization.synchronizeRecipeSerializer(ModRecipeSerializers.LIGHTNING_STRIKE.get())

        ItemStorage.SIDED.registerForBlockEntity(
            { blockEntity, side -> ContainerStorage.of(blockEntity, side) },
            ModBlockEntities.LIGHTNING_ARRESTER.get(),
        )
        ItemStorage.SIDED.registerForBlockEntity(
            { blockEntity, _ -> ContainerStorage.of(blockEntity, null) },
            ModBlockEntities.POS_TERMINAL.get(),
        )

        PayloadTypeRegistry.serverboundPlay().register(
            ServerboundWriteCardPayload.TYPE,
            ServerboundWriteCardPayload.STREAM_CODEC,
        )
        ServerPlayNetworking.registerGlobalReceiver(ServerboundWriteCardPayload.TYPE) { payload, context ->
            context.server().execute {
                ServerboundWriteCardPayload.handle(payload, context.player())
            }
        }

        ServerTickEvents.END_LEVEL_TICK.register { level ->
            for (player in level.players()) {
                MagneticsEvents.onPlayerTick(player)
            }
        }
        AttackEntityCallback.EVENT.register { player, _, _, _, _ ->
            if (!player.isSpectator && ModMobEffects.shouldPreventAttack(player)) {
                InteractionResult.FAIL
            } else {
                InteractionResult.PASS
            }
        }

        CreativeModeTabEvents.MODIFY_OUTPUT_ALL.register { tab, output ->
            val tabKey = BuiltInRegistries.CREATIVE_MODE_TAB.getResourceKey(tab).orElse(null)
            if (tabKey != null) {
                ModCreativeTabs.populateVanillaTab(tabKey) { stack ->
                    output.accept(stack)
                }
            }
        }

        BiomeModifications.addFeature(
            BiomeSelectors.foundInOverworld(),
            GenerationStep.Decoration.UNDERGROUND_ORES,
            ResourceKey.create(Registries.PLACED_FEATURE, MagneticsMod.id("magnet_ore")),
        )
    }

    @Suppress("UNCHECKED_CAST")
    private fun <R : Any> registerGroup(group: RegistryGroup<R>) {
        val registry = BuiltInRegistries.REGISTRY.getValue(group.registryKey.identifier()) as? Registry<R>
            ?: error("Missing built-in registry ${group.registryKey}")
        for (entry in group.entries) {
            Registry.register(registry, entry.id, entry.createAndBind())
        }
    }
}
