package io.github.dawncraft.magnetics.client.renderer.tileentity;

import io.github.dawncraft.magnetics.MagneticsMod;
import io.github.dawncraft.magnetics.tileentity.TileEntityMagnetChest;
import net.minecraft.client.renderer.Atlases;
import net.minecraft.client.renderer.model.RenderMaterial;
import net.minecraft.client.renderer.tileentity.ChestTileEntityRenderer;
import net.minecraft.client.renderer.tileentity.TileEntityRendererDispatcher;
import net.minecraft.state.properties.ChestType;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * Magnet chest renderer
 *
 * @author QingChenW
 */
@OnlyIn(Dist.CLIENT)
public class TileEntityRendererChest extends ChestTileEntityRenderer<TileEntityMagnetChest>
{
    public static final ResourceLocation TEXTURE_SINGLE = new ResourceLocation(MagneticsMod.MODID, "entity/chest/magnetic");
    public static final ResourceLocation TEXTURE_LEFT = new ResourceLocation(MagneticsMod.MODID, "entity/chest/magnetic_left");
    public static final ResourceLocation TEXTURE_RIGHT = new ResourceLocation(MagneticsMod.MODID, "entity/chest/magnetic_right");

    private static final RenderMaterial MATERIAL_SINGLE = new RenderMaterial(Atlases.CHEST_SHEET, TEXTURE_SINGLE);
    private static final RenderMaterial MATERIAL_LEFT = new RenderMaterial(Atlases.CHEST_SHEET, TEXTURE_LEFT);
    private static final RenderMaterial MATERIAL_RIGHT = new RenderMaterial(Atlases.CHEST_SHEET, TEXTURE_RIGHT);

    public TileEntityRendererChest(TileEntityRendererDispatcher dispatcher)
    {
        super(dispatcher);
    }

    @Override
    protected RenderMaterial getMaterial(TileEntityMagnetChest tileEntity, ChestType chestType)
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
