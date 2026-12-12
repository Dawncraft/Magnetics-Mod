package io.github.dawncraft.magnetics.block;

import io.github.dawncraft.magnetics.MagneticsMod;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Register mod blocks.
 *
 * @author QingChenW
 */
public class ModBlocks
{
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(MagneticsMod.MODID);

    public static final DeferredBlock<Block> MAGNET_ORE = BLOCKS.register("magnet_ore",
            () -> new DropExperienceBlock(ConstantInt.of(0), BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .instrument(NoteBlockInstrument.BASEDRUM)
                    .requiresCorrectToolForDrops()
                    .strength(3.0F, 5.0F)
                    .sound(SoundType.STONE)));

    public static final DeferredBlock<Block> MAGNET_BLOCK = BLOCKS.register("magnet_block",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .instrument(NoteBlockInstrument.IRON_XYLOPHONE)
                    .requiresCorrectToolForDrops()
                    .strength(5.0F, 10.0F)
                    .sound(SoundType.METAL)));

    public static final DeferredBlock<BlockMagnetChest> MAGNET_CHEST = BLOCKS.register("magnet_chest",
            BlockMagnetChest::new);

    public static final DeferredBlock<BlockMagnetDoor> MAGNET_DOOR = BLOCKS.register("magnet_door",
            BlockMagnetDoor::new);

    public static final DeferredBlock<BlockMagnetRail> MAGNET_RAIL = BLOCKS.register("magnet_rail",
            BlockMagnetRail::new);

    public static final DeferredBlock<BlockLightningArrester> LIGHTNING_ARRESTER = BLOCKS.register("lightning_arrester",
            BlockLightningArrester::new);

    public static final DeferredBlock<BlockPosTerminal> POS_TERMINAL = BLOCKS.register("pos_terminal",
            BlockPosTerminal::new);
}
