package io.github.dawncraft.magnetics.block;

import io.github.dawncraft.magnetics.MagneticsMod;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * Register mod blocks.
 *
 * @author QingChenW
 */
public class ModBlocks
{
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, MagneticsMod.MODID);

    public static final RegistryObject<Block> MAGNET_ORE = BLOCKS.register("magnet_ore",
            () -> new DropExperienceBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .instrument(NoteBlockInstrument.BASEDRUM)
                    .requiresCorrectToolForDrops()
                    .strength(3.0F, 5.0F)
                    .sound(SoundType.STONE)));

    public static final RegistryObject<Block> MAGNET_BLOCK = BLOCKS.register("magnet_block",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .instrument(NoteBlockInstrument.IRON_XYLOPHONE)
                    .requiresCorrectToolForDrops()
                    .strength(5.0F, 10.0F)
                    .sound(SoundType.METAL)));

    public static final RegistryObject<BlockMagnetChest> MAGNET_CHEST = BLOCKS.register("magnet_chest",
            BlockMagnetChest::new);

    public static final RegistryObject<BlockMagnetDoor> MAGNET_DOOR = BLOCKS.register("magnet_door",
            BlockMagnetDoor::new);

    public static final RegistryObject<BlockMagnetRail> MAGNET_RAIL = BLOCKS.register("magnet_rail",
            BlockMagnetRail::new);

    public static final RegistryObject<BlockLightningArrester> LIGHTNING_ARRESTER = BLOCKS.register("lightning_arrester",
            BlockLightningArrester::new);

    public static final RegistryObject<BlockPosTerminal> POS_TERMINAL = BLOCKS.register("pos_terminal",
            BlockPosTerminal::new);
}
