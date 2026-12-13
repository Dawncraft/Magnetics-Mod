package io.github.dawncraft.magnetics.blockentity

import io.github.dawncraft.magnetics.block.ModBlocks
import io.github.dawncraft.magnetics.registry.RegistryEntry
import io.github.dawncraft.magnetics.registry.RegistryGroup
import net.minecraft.core.registries.Registries
import net.minecraft.world.level.block.entity.BlockEntityType

object ModBlockEntities {
    val BLOCK_ENTITY_TYPES = RegistryGroup(Registries.BLOCK_ENTITY_TYPE)

    val MAGNET_CHEST: RegistryEntry<BlockEntityType<*>, BlockEntityType<MagnetChestBlockEntity>> =
        BLOCK_ENTITY_TYPES.register("magnet_chest") {
            BlockEntityType(::MagnetChestBlockEntity, setOf(ModBlocks.MAGNET_CHEST.get()))
        }

    val MAGNET_DOOR: RegistryEntry<BlockEntityType<*>, BlockEntityType<MagnetDoorBlockEntity>> =
        BLOCK_ENTITY_TYPES.register("magnet_door") {
            BlockEntityType(::MagnetDoorBlockEntity, setOf(ModBlocks.MAGNET_DOOR.get()))
        }

    val LIGHTNING_ARRESTER: RegistryEntry<BlockEntityType<*>, BlockEntityType<LightningArresterBlockEntity>> =
        BLOCK_ENTITY_TYPES.register("lightning_arrester") {
            BlockEntityType(::LightningArresterBlockEntity, setOf(ModBlocks.LIGHTNING_ARRESTER.get()))
        }

    val POS_TERMINAL: RegistryEntry<BlockEntityType<*>, BlockEntityType<PosTerminalBlockEntity>> =
        BLOCK_ENTITY_TYPES.register("pos_terminal") {
            BlockEntityType(::PosTerminalBlockEntity, setOf(ModBlocks.POS_TERMINAL.get()))
        }
}
