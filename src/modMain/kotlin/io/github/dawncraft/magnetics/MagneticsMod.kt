package io.github.dawncraft.magnetics

import io.github.dawncraft.magnetics.block.ModBlocks
import io.github.dawncraft.magnetics.blockentity.ModBlockEntities
import io.github.dawncraft.magnetics.component.ModDataComponents
import io.github.dawncraft.magnetics.container.ModMenuTypes
import io.github.dawncraft.magnetics.entity.ModEntityTypes
import io.github.dawncraft.magnetics.item.ModCreativeTabs
import io.github.dawncraft.magnetics.item.ModItems
import io.github.dawncraft.magnetics.platform.MagneticsPlatform
import io.github.dawncraft.magnetics.potion.ModMobEffects
import io.github.dawncraft.magnetics.recipe.ModRecipeSerializers
import io.github.dawncraft.magnetics.recipe.ModRecipeTypes
import io.github.dawncraft.magnetics.registry.RegistryGroup
import io.github.dawncraft.magnetics.sound.ModSoundEvents
import io.github.dawncraft.magnetics.stats.ModStats
import net.minecraft.resources.Identifier
import org.slf4j.Logger
import org.slf4j.LoggerFactory

object MagneticsMod {
    const val MOD_ID = "magnetics"
    const val JEI_MOD_ID = "jei"
    const val CC_MOD_ID = "computercraft"

    @JvmField
    val LOGGER: Logger = LoggerFactory.getLogger(MOD_ID)

    val isJeiLoaded: Boolean by lazy { MagneticsPlatform.isModLoaded(JEI_MOD_ID) }
    val isCcLoaded: Boolean by lazy { MagneticsPlatform.isModLoaded(CC_MOD_ID) }

    fun id(path: String): Identifier = Identifier.fromNamespaceAndPath(MOD_ID, path)

    val ALL_REGISTRY_GROUPS: List<RegistryGroup<*>> by lazy {
        listOf(
            ModDataComponents.DATA_COMPONENT_TYPES,
            ModBlocks.BLOCKS,
            ModItems.ITEMS,
            ModCreativeTabs.CREATIVE_MODE_TABS,
            ModBlockEntities.BLOCK_ENTITY_TYPES,
            ModMenuTypes.MENU_TYPES,
            ModEntityTypes.ENTITY_TYPES,
            ModMobEffects.MOB_EFFECTS,
            ModSoundEvents.SOUND_EVENTS,
            ModStats.CUSTOM_STATS,
            ModRecipeTypes.RECIPE_TYPES,
            ModRecipeSerializers.RECIPE_SERIALIZERS,
        )
    }

    fun bootstrapRegistries() {
        ALL_REGISTRY_GROUPS.forEach { it.entries.size }
    }

    fun commonSetup() {
        logModCompat(JEI_MOD_ID, isJeiLoaded)
        logModCompat(CC_MOD_ID, isCcLoaded)
        ModStats.bootstrap()
    }

    private fun logModCompat(modId: String, loaded: Boolean) {
        if (loaded) {
            LOGGER.info("{} was detected, enabling compatibility feature.", modId)
        }
    }
}
