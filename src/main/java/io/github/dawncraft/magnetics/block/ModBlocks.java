package io.github.dawncraft.magnetics.block;

import io.github.dawncraft.magnetics.MagneticsMod;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.OreBlock;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraftforge.common.ToolType;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Register mod blocks.
 *
 * @author QingChenW
 */
public class ModBlocks
{
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, MagneticsMod.MODID);

    public static final RegistryObject<Block> MAGNET_ORE = BLOCKS.register("magnet_ore",
            () -> new OreBlock(AbstractBlock.Properties.of(Material.STONE)
                    .requiresCorrectToolForDrops()
                    .strength(3.0F, 5.0F)
                    .sound(SoundType.STONE)
                    .harvestTool(ToolType.PICKAXE)
                    .harvestLevel(1)));

    public static final RegistryObject<Block> MAGNET_BLOCK = BLOCKS.register("magnet_block",
            () -> new Block(AbstractBlock.Properties.of(Material.METAL)
                    .requiresCorrectToolForDrops()
                    .strength(5.0F, 10.0F)
                    .sound(SoundType.METAL)
                    .harvestTool(ToolType.PICKAXE)
                    .harvestLevel(1)));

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
