package io.github.dawncraft.magnetics.client.renderer.tileentity;

import com.mojang.blaze3d.matrix.MatrixStack;

import io.github.dawncraft.magnetics.block.ModBlocks;
import io.github.dawncraft.magnetics.tileentity.TileEntityMagnetChest;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.renderer.model.ItemCameraTransforms;
import net.minecraft.client.renderer.tileentity.ItemStackTileEntityRenderer;
import net.minecraft.client.renderer.tileentity.TileEntityRendererDispatcher;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * The mod's ItemStackTileEntityRenderer
 *
 * @author QingChenW
 */
@OnlyIn(Dist.CLIENT)
public class ModTileEntityItemStackRenderer extends ItemStackTileEntityRenderer
{
    private TileEntityMagnetChest chestMagnet;

    private TileEntityMagnetChest getChestMagnet()
    {
        if (this.chestMagnet == null)
        {
            this.chestMagnet = new TileEntityMagnetChest();
        }
        return this.chestMagnet;
    }

    @Override
    public void renderByItem(ItemStack itemStack, ItemCameraTransforms.TransformType transformType, MatrixStack matrixStack,
            IRenderTypeBuffer buffer, int combinedLight, int combinedOverlay)
    {
        Item item = itemStack.getItem();
        if (item == ModBlocks.MAGNET_CHEST.get().asItem())
        {
            TileEntityRendererDispatcher.instance.renderItem(this.getChestMagnet(), matrixStack, buffer, combinedLight, combinedOverlay);
        }
    }
}
