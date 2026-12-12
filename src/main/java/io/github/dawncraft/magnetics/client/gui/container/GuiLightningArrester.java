package io.github.dawncraft.magnetics.client.gui.container;

import io.github.dawncraft.magnetics.MagneticsMod;
import io.github.dawncraft.magnetics.container.ContainerLightningArrester;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * Lightning arrester gui
 *
 * @author QingChenW
 */
@OnlyIn(Dist.CLIENT)
public class GuiLightningArrester extends AbstractContainerScreen<ContainerLightningArrester>
{
    private static final ResourceLocation LIGHTNING_ARRESTER_GUI_TEXTURES = new ResourceLocation(MagneticsMod.MODID, "textures/gui/lightning_arrester.png");

    public GuiLightningArrester(ContainerLightningArrester container, Inventory playerInv, Component title)
    {
        super(container, playerInv, title);
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTicks)
    {
        this.renderBackground(guiGraphics);
        super.render(guiGraphics, mouseX, mouseY, partialTicks);
        this.renderTooltip(guiGraphics, mouseX, mouseY);
    }

    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY)
    {
        guiGraphics.drawString(this.font, this.title, this.imageWidth / 2 - this.font.width(this.title) / 2, 6, 0x404040, false);
        guiGraphics.drawString(this.font, this.playerInventoryTitle, 8, this.imageHeight - 96 + 2, 0x404040, false);
    }

    @Override
    protected void renderBg(GuiGraphics guiGraphics, float partialTicks, int mouseX, int mouseY)
    {
        int x = (this.width - this.imageWidth) / 2;
        int y = (this.height - this.imageHeight) / 2;
        guiGraphics.blit(LIGHTNING_ARRESTER_GUI_TEXTURES, x, y, 0, 0, this.imageWidth, this.imageHeight);
    }
}
