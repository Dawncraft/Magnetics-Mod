package io.github.dawncraft.magnetics.client.gui.container

import com.mojang.blaze3d.platform.InputConstants
import io.github.dawncraft.magnetics.MagneticsMod
import io.github.dawncraft.magnetics.api.item.MagneticCard
import io.github.dawncraft.magnetics.container.PosTerminalMenu
import io.github.dawncraft.magnetics.item.MagnetCardItem
import io.github.dawncraft.magnetics.network.ServerboundWriteCardPayload
import io.github.dawncraft.magnetics.platform.MagneticsPlatform
import io.github.dawncraft.magnetics.blockentity.PosTerminalBlockEntity
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.GuiPipeline
import net.minecraft.client.gui.components.Button
import net.minecraft.client.gui.components.EditBox
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen
import net.minecraft.client.input.KeyEvent
import net.minecraft.client.input.MouseButtonEvent
import net.minecraft.network.chat.Component
import net.minecraft.resources.Identifier
import net.minecraft.world.entity.player.Inventory
import net.minecraft.world.item.ItemStack
import kotlin.math.max

class PosTerminalScreen(
    menu: PosTerminalMenu,
    playerInventory: Inventory,
    title: Component,
) : AbstractContainerScreen<PosTerminalMenu>(menu, playerInventory, title) {

    private val blockEntity: PosTerminalBlockEntity? = menu.blockEntity
    private var lastSwipedCard: ItemStack = ItemStack.EMPTY
    private var statusText: String = "Ready."

    private lateinit var keyBox: EditBox
    private lateinit var valueBox: EditBox
    private lateinit var readButton: Button
    private lateinit var writeButton: Button
    private lateinit var connectButton: Button

    override fun init() {
        super.init()
        titleLabelX = 52
        titleLabelY = 6
        statusText = "Ready."

        keyBox = EditBox(font, leftPos + 52, topPos + 16, 50, 12, Component.literal("Key"))
        valueBox = EditBox(font, leftPos + 112, topPos + 16, 50, 12, Component.literal("Value"))
        keyBox.setMaxLength(32)
        valueBox.setMaxLength(256)
        keyBox.setResponder { text ->
            val hasKey = text.trim().isNotEmpty()
            readButton.active = hasKey
            writeButton.active = hasKey
        }
        addRenderableWidget(keyBox)
        addRenderableWidget(valueBox)

        readButton = addRenderableWidget(
            Button.builder(Component.literal("Read")) {
                val key = keyBox.value
                val terminal = blockEntity
                if (key.isEmpty() || terminal == null) return@builder
                valueBox.value = ServerboundWriteCardPayload.readFromTerminal(terminal, key)
                statusText = "read"
            }.bounds(leftPos + 52, topPos + 32, 50, 12).build(),
        )

        writeButton = addRenderableWidget(
            Button.builder(Component.literal("Write")) {
                val key = keyBox.value
                val value = valueBox.value
                val terminal = blockEntity
                if (key.isEmpty() || terminal == null) return@builder
                try {
                    MagneticsPlatform.sendToServer(ServerboundWriteCardPayload.createWrite(key, value))
                    ServerboundWriteCardPayload.writeToTerminal(terminal, key, value)
                    statusText = "write"
                } catch (e: MagneticCard.WriteException) {
                    statusText = "Error: ${e.reason}"
                }
            }.bounds(leftPos + 112, topPos + 32, 50, 12).build(),
        )

        connectButton = addRenderableWidget(
            Button.builder(Component.literal("Link")) {
                val terminal = blockEntity ?: return@builder
                val computerIds = terminal.getComputerIds()
                if (computerIds.isNotEmpty()) {
                    val targetId = computerIds[0]
                    MagneticsPlatform.sendToServer(ServerboundWriteCardPayload.createConnect(targetId))
                    statusText = "Try to connect to $targetId"
                } else {
                    statusText = "No computer connected!"
                }
            }.bounds(leftPos + 52, topPos + 48, 100, 20).build(),
        )

        readButton.active = false
        writeButton.active = false
    }

    override fun extractLabels(graphics: GuiGraphicsExtractor) {
        super.extractLabels(graphics)
        val statusX = max(58, 8 + font.width(playerInventoryTitle) + 6)
        val maxStatusWidth = max(0, imageWidth - 8 - statusX)
        val clippedStatus = font.plainSubstrByWidth(statusText, maxStatusWidth)
        graphics.text(font, clippedStatus, statusX, imageHeight - 96 + 2, LABEL_COLOR, false)
    }

    override fun extractBackground(graphics: GuiGraphicsExtractor) {
        super.extractBackground(graphics)
        val x = (width - imageWidth) / 2
        val y = (height - imageHeight) / 2
        graphics.blit(GuiPipeline.TEXTURED, CONTAINER_LOCATION, x, y, 0.0f, 0.0f, imageWidth, imageHeight, 256, 256)
    }

    override fun mouseClicked(event: MouseButtonEvent, doubleClick: Boolean): Boolean {
        keyBox.isFocused = false
        valueBox.isFocused = false
        return super.mouseClicked(event, doubleClick)
    }

    override fun keyPressed(event: KeyEvent): Boolean {
        if (event.key() == InputConstants.KEY_ESCAPE) {
            minecraft.player?.closeContainer()
            return true
        }
        if (keyBox.keyPressed(event) || keyBox.canConsumeInput()) {
            return true
        }
        if (valueBox.keyPressed(event) || valueBox.canConsumeInput()) {
            return true
        }
        return super.keyPressed(event)
    }

    override fun containerTick() {
        super.containerTick()
        val terminal = blockEntity ?: return
        val currentSwiped = terminal.lastSwipedCard
        if (!ItemStack.matches(lastSwipedCard, currentSwiped)) {
            lastSwipedCard = currentSwiped.copy()
            val card = lastSwipedCard.item as? MagneticCard
            if (card != null) {
                val owner = card.getCardData(lastSwipedCard, MagnetCardItem.KEY_OWNER).orEmpty()
                val uuid = card.getCardData(lastSwipedCard, MagnetCardItem.KEY_UUID).orEmpty()
                val shortUuid = if (uuid.length >= 6) uuid.substring(0, 6) else uuid
                statusText = "Last: $owner($shortUuid*)"
            }
        }
    }

    companion object {
        private const val LABEL_COLOR = 0xFF404040.toInt()
        private val CONTAINER_LOCATION: Identifier = MagneticsMod.id("textures/gui/pos_terminal.png")
    }
}
