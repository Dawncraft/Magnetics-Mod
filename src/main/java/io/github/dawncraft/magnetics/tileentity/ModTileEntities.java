package io.github.dawncraft.magnetics.tileentity;

import io.github.dawncraft.magnetics.MagneticsMod;
import io.github.dawncraft.magnetics.block.ModBlocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * Register some block entities
 *
 * @author QingChenW
 */
public class ModTileEntities
{
    public static final DeferredRegister<BlockEntityType<?>> TILE_ENTITIES = DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, MagneticsMod.MODID);

    public static final RegistryObject<BlockEntityType<TileEntityMagnetChest>> MAGNET_CHEST = TILE_ENTITIES.register("magnet_chest",
            () -> BlockEntityType.Builder.of(TileEntityMagnetChest::new, ModBlocks.MAGNET_CHEST.get()).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityMagnetDoor>> MAGNET_DOOR = TILE_ENTITIES.register("magnet_door",
            () -> BlockEntityType.Builder.of(TileEntityMagnetDoor::new, ModBlocks.MAGNET_DOOR.get()).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityLightningArrester>> LIGHTNING_ARRESTER = TILE_ENTITIES.register("lightning_arrester",
            () -> BlockEntityType.Builder.of(TileEntityLightningArrester::new, ModBlocks.LIGHTNING_ARRESTER.get()).build(null));

    public static final RegistryObject<BlockEntityType<TileEntityPosTerminal>> POS_TERMINAL = TILE_ENTITIES.register("pos_terminal",
            () -> BlockEntityType.Builder.of(TileEntityPosTerminal::new, ModBlocks.POS_TERMINAL.get()).build(null));
}
