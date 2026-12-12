package io.github.dawncraft.magnetics.client.renderer.tileentity;

import io.github.dawncraft.magnetics.MagneticsMod;
import io.github.dawncraft.magnetics.tileentity.TileEntityMagnetChest;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.ChestRenderer;
import net.minecraft.client.resources.model.Material;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * Magnet chest renderer
 *
 * @author QingChenW
 */
@OnlyIn(Dist.CLIENT)
public class TileEntityRendererChest extends ChestRenderer<TileEntityMagnetChest>
{
    public static final ResourceLocation TEXTURE_SINGLE = new ResourceLocation(MagneticsMod.MODID, "entity/chest/magnetic");
    public static final ResourceLocation TEXTURE_LEFT = new ResourceLocation(MagneticsMod.MODID, "entity/chest/magnetic_left");
    public static final ResourceLocation TEXTURE_RIGHT = new ResourceLocation(MagneticsMod.MODID, "entity/chest/magnetic_right");

    private static final Material MATERIAL_SINGLE = new Material(Sheets.CHEST_SHEET, TEXTURE_SINGLE);
    private static final Material MATERIAL_LEFT = new Material(Sheets.CHEST_SHEET, TEXTURE_LEFT);
    private static final Material MATERIAL_RIGHT = new Material(Sheets.CHEST_SHEET, TEXTURE_RIGHT);

    public TileEntityRendererChest(BlockEntityRendererProvider.Context context)
    {
        super(context);
    }

    @Override
    protected Material getMaterial(TileEntityMagnetChest blockEntity, ChestType chestType)
    {
        switch (chestType)
        {
            case LEFT:
                return MATERIAL_LEFT;
            case RIGHT:
                return MATERIAL_RIGHT;
            case SINGLE:
            default:
                return MATERIAL_SINGLE;
        }
    }
}
