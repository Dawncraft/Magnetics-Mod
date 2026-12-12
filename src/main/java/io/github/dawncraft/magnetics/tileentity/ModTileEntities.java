package io.github.dawncraft.magnetics.tileentity;

import io.github.dawncraft.magnetics.MagneticsMod;
import io.github.dawncraft.magnetics.block.ModBlocks;
import net.minecraft.tileentity.TileEntityType;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Register some block entities
 *
 * @author QingChenW
 */
public class ModTileEntities
{
    public static final DeferredRegister<TileEntityType<?>> TILE_ENTITIES = DeferredRegister.create(ForgeRegistries.TILE_ENTITIES, MagneticsMod.MODID);

    public static final RegistryObject<TileEntityType<TileEntityMagnetChest>> MAGNET_CHEST = TILE_ENTITIES.register("magnet_chest",
            () -> TileEntityType.Builder.of(TileEntityMagnetChest::new, ModBlocks.MAGNET_CHEST.get()).build(null));

    public static final RegistryObject<TileEntityType<TileEntityMagnetDoor>> MAGNET_DOOR = TILE_ENTITIES.register("magnet_door",
            () -> TileEntityType.Builder.of(TileEntityMagnetDoor::new, ModBlocks.MAGNET_DOOR.get()).build(null));

    public static final RegistryObject<TileEntityType<TileEntityLightningArrester>> LIGHTNING_ARRESTER = TILE_ENTITIES.register("lightning_arrester",
            () -> TileEntityType.Builder.of(TileEntityLightningArrester::new, ModBlocks.LIGHTNING_ARRESTER.get()).build(null));

    public static final RegistryObject<TileEntityType<TileEntityPosTerminal>> POS_TERMINAL = TILE_ENTITIES.register("pos_terminal",
            () -> TileEntityType.Builder.of(TileEntityPosTerminal::new, ModBlocks.POS_TERMINAL.get()).build(null));
}
