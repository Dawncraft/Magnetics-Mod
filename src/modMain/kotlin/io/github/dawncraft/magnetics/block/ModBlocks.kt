package io.github.dawncraft.magnetics.block

import io.github.dawncraft.magnetics.registry.RegistryEntry
import io.github.dawncraft.magnetics.registry.RegistryGroup
import net.minecraft.core.registries.Registries
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.sounds.BlockSoundSets
import net.minecraft.world.level.block.state.BlockBehaviour
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument
import net.minecraft.world.level.material.MapColor

object ModBlocks {
    val BLOCKS = RegistryGroup(Registries.BLOCK)

    val MAGNET_ORE: RegistryEntry<Block, Block> =
        BLOCKS.register("magnet_ore") { key ->
            Block(
                BlockBehaviour.Properties.of()
                    .setId(key)
                    .mapColor(MapColor.STONE)
                    .instrument(NoteBlockInstrument.BASEDRUM)
                    .requiresCorrectToolForDrops()
                    .strength(3.0f, 3.0f)
                    .sound(BlockSoundSets.STONE),
            )
        }

    val DEEPSLATE_MAGNET_ORE: RegistryEntry<Block, Block> =
        BLOCKS.register("deepslate_magnet_ore") { key ->
            Block(
                BlockBehaviour.Properties.of()
                    .setId(key)
                    .mapColor(MapColor.DEEPSLATE)
                    .instrument(NoteBlockInstrument.BASEDRUM)
                    .requiresCorrectToolForDrops()
                    .strength(4.5f, 3.0f)
                    .sound(BlockSoundSets.DEEPSLATE),
            )
        }

    val RAW_MAGNET_BLOCK: RegistryEntry<Block, Block> =
        BLOCKS.register("raw_magnet_block") { key ->
            Block(
                BlockBehaviour.Properties.of()
                    .setId(key)
                    .mapColor(MapColor.COLOR_GRAY)
                    .instrument(NoteBlockInstrument.BASEDRUM)
                    .requiresCorrectToolForDrops()
                    .strength(5.0f, 6.0f)
                    .sound(BlockSoundSets.STONE),
            )
        }

    val MAGNET_BLOCK: RegistryEntry<Block, Block> =
        BLOCKS.register("magnet_block") { key ->
            Block(
                BlockBehaviour.Properties.of()
                    .setId(key)
                    .mapColor(MapColor.METAL)
                    .instrument(NoteBlockInstrument.IRON_XYLOPHONE)
                    .requiresCorrectToolForDrops()
                    .strength(5.0f, 10.0f)
                    .sound(BlockSoundSets.METAL),
            )
        }

    val MAGNET_CHEST: RegistryEntry<Block, MagnetChestBlock> =
        BLOCKS.register("magnet_chest", ::MagnetChestBlock)

    val MAGNET_DOOR: RegistryEntry<Block, MagnetDoorBlock> =
        BLOCKS.register("magnet_door", ::MagnetDoorBlock)

    val MAGNET_RAIL: RegistryEntry<Block, MagnetRailBlock> =
        BLOCKS.register("magnet_rail", ::MagnetRailBlock)

    val LIGHTNING_ARRESTER: RegistryEntry<Block, LightningArresterBlock> =
        BLOCKS.register("lightning_arrester", ::LightningArresterBlock)

    val POS_TERMINAL: RegistryEntry<Block, PosTerminalBlock> =
        BLOCKS.register("pos_terminal", ::PosTerminalBlock)
}
