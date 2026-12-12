package io.github.dawncraft.magnetics.client.gui.container;

import java.util.List;

import org.lwjgl.glfw.GLFW;

import io.github.dawncraft.magnetics.MagneticsMod;
import io.github.dawncraft.magnetics.api.item.IItemCard;
import io.github.dawncraft.magnetics.container.ContainerPosTerminal;
import io.github.dawncraft.magnetics.network.MessageWriteCard;
import io.github.dawncraft.magnetics.network.ModNetworkManager;
import io.github.dawncraft.magnetics.tileentity.TileEntityPosTerminal;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * POS terminal gui
 *
 * @author QingChenW
 */
@OnlyIn(Dist.CLIENT)
public class GuiPosTerminal extends AbstractContainerScreen<ContainerPosTerminal>
{
    private static final ResourceLocation POS_TERMINAL_GUI_TEXTURES = new ResourceLocation(MagneticsMod.MODID, "textures/gui/pos_terminal.png");

    private final TileEntityPosTerminal tileEntityPosTerminal;
    private ItemStack lastCard = ItemStack.EMPTY;

    private String info = "Ready.";
    private EditBox keyField;
    private EditBox valueField;
    private Button readButton;
    private Button writeButton;
    private Button linkButton;

    public GuiPosTerminal(ContainerPosTerminal container, Inventory playerInv, Component title)
    {
        super(container, playerInv, title);
        this.tileEntityPosTerminal = container.getTileEntityPosTerminal();
    }

    @Override
    protected void init()
    {
        super.init();
        this.info = "Ready.";

        this.keyField = new EditBox(this.font, this.leftPos + 52, this.topPos + 16, 50, 12, Component.literal("Key"));
        this.valueField = new EditBox(this.font, this.leftPos + 112, this.topPos + 16, 50, 12, Component.literal("Value"));
        this.keyField.setMaxLength(32);
        this.valueField.setMaxLength(256);
        this.keyField.setResponder(text -> {
            boolean enabled = !text.trim().isEmpty();
            this.readButton.active = enabled;
            this.writeButton.active = enabled;
        });
        this.addRenderableWidget(this.keyField);
        this.addRenderableWidget(this.valueField);

        this.readButton = this.addRenderableWidget(Button.builder(Component.literal("Read"), button -> {
            String key = this.keyField.getValue();
            if (key.isEmpty() || this.tileEntityPosTerminal == null) return;
            this.valueField.setValue(MessageWriteCard.readCard(this.tileEntityPosTerminal, key));
            this.info = "read";
        }).bounds(this.leftPos + 52, this.topPos + 32, 50, 12).build());

        this.writeButton = this.addRenderableWidget(Button.builder(Component.literal("Write"), button -> {
            String key = this.keyField.getValue();
            String value = this.valueField.getValue();
            if (key.isEmpty() || this.tileEntityPosTerminal == null) return;
            try
            {
                ModNetworkManager.sendMessageToServer(MessageWriteCard.createWriteMessage(key, value));
                MessageWriteCard.writeCard(this.tileEntityPosTerminal, key, value);
                this.info = "write";
            }
            catch (IItemCard.WriteException e)
            {
                this.info = "Error: " + e.reason;
            }
        }).bounds(this.leftPos + 112, this.topPos + 32, 50, 12).build());

        this.linkButton = this.addRenderableWidget(Button.builder(Component.literal("Link"), button -> {
            if (this.tileEntityPosTerminal == null) return;
            List<String> list = this.tileEntityPosTerminal.getComputerList();
            if (!list.isEmpty())
            {
                String id = list.get(0);
                ModNetworkManager.sendMessageToServer(MessageWriteCard.createConnectMessage(id));
                this.info = "Try to connect to " + id;
            }
            else
            {
                this.info = "No computer connected!";
            }
        }).bounds(this.leftPos + 52, this.topPos + 48, 100, 20).build());

        this.readButton.active = false;
        this.writeButton.active = false;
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
        guiGraphics.drawString(this.font, this.title, 52, 6, 0x404040, false);
        guiGraphics.drawString(this.font, this.playerInventoryTitle, 8, this.imageHeight - 96 + 2, 0x404040, false);
        int infoX = Math.max(58, 8 + this.font.width(this.playerInventoryTitle) + 6);
        int maxInfoWidth = Math.max(0, this.imageWidth - 8 - infoX);
        String clippedInfo = this.font.plainSubstrByWidth(this.info, maxInfoWidth);
        guiGraphics.drawString(this.font, clippedInfo, infoX, this.imageHeight - 96 + 2, 0x404040, false);
    }

    @Override
    protected void renderBg(GuiGraphics guiGraphics, float partialTicks, int mouseX, int mouseY)
    {
        int x = (this.width - this.imageWidth) / 2;
        int y = (this.height - this.imageHeight) / 2;
        guiGraphics.blit(POS_TERMINAL_GUI_TEXTURES, x, y, 0, 0, this.imageWidth, this.imageHeight);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button)
    {
        this.keyField.setFocused(false);
        this.valueField.setFocused(false);
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers)
    {
        if (keyCode == GLFW.GLFW_KEY_ESCAPE)
        {
            if (this.minecraft != null && this.minecraft.player != null)
            {
                this.minecraft.player.closeContainer();
            }
            return true;
        }
        if (this.keyField.keyPressed(keyCode, scanCode, modifiers) || this.keyField.canConsumeInput())
        {
            return true;
        }
        if (this.valueField.keyPressed(keyCode, scanCode, modifiers) || this.valueField.canConsumeInput())
        {
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    protected void containerTick()
    {
        super.containerTick();
        if (this.tileEntityPosTerminal != null)
        {
            ItemStack currentLast = this.tileEntityPosTerminal.getLastCard();
            if (!ItemStack.matches(this.lastCard, currentLast))
            {
                this.lastCard = currentLast.copy();
                if (this.lastCard.getItem() instanceof IItemCard)
                {
                    IItemCard itemCard = (IItemCard) this.lastCard.getItem();
                    String owner = itemCard.getData(this.lastCard, "Owner");
                    String uuid = itemCard.getData(this.lastCard, "UUID");
                    String shortUuid = (uuid != null && uuid.length() >= 6) ? uuid.substring(0, 6) : (uuid != null ? uuid : "");
                    this.info = "Last: " + (owner != null ? owner : "") + "(" + shortUuid + "*)";
                }
            }
        }
        this.keyField.tick();
        this.valueField.tick();
    }
}
