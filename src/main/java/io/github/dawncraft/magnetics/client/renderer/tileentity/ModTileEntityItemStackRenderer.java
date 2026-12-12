package io.github.dawncraft.magnetics.client.renderer.tileentity;

import com.mojang.blaze3d.vertex.PoseStack;

import io.github.dawncraft.magnetics.block.ModBlocks;
import io.github.dawncraft.magnetics.tileentity.TileEntityMagnetChest;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * The mod's BlockEntityWithoutLevelRenderer
 *
 * @author QingChenW
 */
@OnlyIn(Dist.CLIENT)
public class ModTileEntityItemStackRenderer extends BlockEntityWithoutLevelRenderer
{
    private static ModTileEntityItemStackRenderer instance;
    private TileEntityMagnetChest chestMagnet;

    public ModTileEntityItemStackRenderer()
    {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
    }

    public static ModTileEntityItemStackRenderer getInstance()
    {
        if (instance == null)
        {
            instance = new ModTileEntityItemStackRenderer();
        }
        return instance;
    }

    private TileEntityMagnetChest getChestMagnet()
    {
        if (this.chestMagnet == null)
        {
            this.chestMagnet = new TileEntityMagnetChest(BlockPos.ZERO, ModBlocks.MAGNET_CHEST.get().defaultBlockState());
        }
        return this.chestMagnet;
    }

    @Override
    public void renderByItem(ItemStack itemStack, ItemDisplayContext displayContext, PoseStack poseStack,
            MultiBufferSource buffer, int combinedLight, int combinedOverlay)
    {
        Item item = itemStack.getItem();
        if (item == ModBlocks.MAGNET_CHEST.get().asItem())
        {
            Minecraft.getInstance().getBlockEntityRenderDispatcher().renderItem(this.getChestMagnet(), poseStack, buffer, combinedLight, combinedOverlay);
        }
    }
}
