package io.github.dawncraft.magnetics.client.gui.container;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.systems.RenderSystem;

import io.github.dawncraft.magnetics.MagneticsMod;
import io.github.dawncraft.magnetics.container.ContainerLightningArrester;
import net.minecraft.client.gui.screen.inventory.ContainerScreen;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.ITextComponent;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * Lightning arrester gui
 *
 * @author QingChenW
 */
@OnlyIn(Dist.CLIENT)
public class GuiLightningArrester extends ContainerScreen<ContainerLightningArrester>
{
    private static final ResourceLocation LIGHTNING_ARRESTER_GUI_TEXTURES = new ResourceLocation(MagneticsMod.MODID, "textures/gui/lightning_arrester.png");

    public GuiLightningArrester(ContainerLightningArrester container, PlayerInventory playerInv, ITextComponent title)
    {
        super(container, playerInv, title);
    }

    @Override
    public void render(MatrixStack matrixStack, int mouseX, int mouseY, float partialTicks)
    {
        this.renderBackground(matrixStack);
        super.render(matrixStack, mouseX, mouseY, partialTicks);
        this.renderTooltip(matrixStack, mouseX, mouseY);
    }

    @Override
    protected void renderLabels(MatrixStack matrixStack, int mouseX, int mouseY)
    {
        this.font.draw(matrixStack, this.title, (float) (this.imageWidth / 2 - this.font.width(this.title) / 2), 6.0F, 0x404040);
        this.font.draw(matrixStack, this.inventory.getDisplayName(), 8.0F, (float) (this.imageHeight - 96 + 2), 0x404040);
    }

    @Override
    protected void renderBg(MatrixStack matrixStack, float partialTicks, int mouseX, int mouseY)
    {
        RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.minecraft.getTextureManager().bind(LIGHTNING_ARRESTER_GUI_TEXTURES);
        int x = (this.width - this.imageWidth) / 2;
        int y = (this.height - this.imageHeight) / 2;
        this.blit(matrixStack, x, y, 0, 0, this.imageWidth, this.imageHeight);
    }
}
