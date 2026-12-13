package io.github.dawncraft.magnetics.client.gui.container

import io.github.dawncraft.magnetics.MagneticsMod
import io.github.dawncraft.magnetics.container.LightningArresterMenu
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.GuiPipeline
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen
import net.minecraft.network.chat.Component
import net.minecraft.resources.Identifier
import net.minecraft.world.entity.player.Inventory

class LightningArresterScreen(
    menu: LightningArresterMenu,
    playerInventory: Inventory,
    title: Component,
) : AbstractContainerScreen<LightningArresterMenu>(menu, playerInventory, title) {

    override fun init() {
        super.init()
        titleLabelX = (imageWidth - font.width(title)) / 2
    }

    override fun extractBackground(graphics: GuiGraphicsExtractor) {
        super.extractBackground(graphics)
        val x = (width - imageWidth) / 2
        val y = (height - imageHeight) / 2
        graphics.blit(GuiPipeline.TEXTURED, CONTAINER_LOCATION, x, y, 0.0f, 0.0f, imageWidth, imageHeight, 256, 256)
    }

    companion object {
        private val CONTAINER_LOCATION: Identifier = MagneticsMod.id("textures/gui/lightning_arrester.png")
    }
}
