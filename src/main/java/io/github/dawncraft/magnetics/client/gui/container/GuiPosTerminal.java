package io.github.dawncraft.magnetics.client.gui.container;

import java.util.List;

import org.lwjgl.glfw.GLFW;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.systems.RenderSystem;

import io.github.dawncraft.magnetics.MagneticsMod;
import io.github.dawncraft.magnetics.api.item.IItemCard;
import io.github.dawncraft.magnetics.container.ContainerPosTerminal;
import io.github.dawncraft.magnetics.network.MessageWriteCard;
import io.github.dawncraft.magnetics.network.ModNetworkManager;
import io.github.dawncraft.magnetics.tileentity.TileEntityPosTerminal;
import net.minecraft.client.gui.screen.inventory.ContainerScreen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.gui.widget.button.Button;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.StringTextComponent;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * POS terminal gui
 *
 * @author QingChenW
 */
@OnlyIn(Dist.CLIENT)
public class GuiPosTerminal extends ContainerScreen<ContainerPosTerminal>
{
    private static final ResourceLocation POS_TERMINAL_GUI_TEXTURES = new ResourceLocation(MagneticsMod.MODID, "textures/gui/pos_terminal.png");

    private final TileEntityPosTerminal tileEntityPosTerminal;
    private ItemStack lastCard = ItemStack.EMPTY;

    private String info = "Ready.";
    private TextFieldWidget keyField;
    private TextFieldWidget valueField;
    private Button readButton;
    private Button writeButton;
    private Button linkButton;

    public GuiPosTerminal(ContainerPosTerminal container, PlayerInventory playerInv, ITextComponent title)
    {
        super(container, playerInv, title);
        this.tileEntityPosTerminal = container.getTileEntityPosTerminal();
    }

    @Override
    protected void init()
    {
        super.init();
        this.minecraft.keyboardHandler.setSendRepeatsToGui(true);
        this.info = "Ready.";

        this.keyField = new TextFieldWidget(this.font, this.leftPos + 52, this.topPos + 16, 50, 12, new StringTextComponent("Key"));
        this.valueField = new TextFieldWidget(this.font, this.leftPos + 112, this.topPos + 16, 50, 12, new StringTextComponent("Value"));
        this.keyField.setMaxLength(32);
        this.valueField.setMaxLength(256);
        this.keyField.setResponder(text -> {
            boolean enabled = !text.trim().isEmpty();
            this.readButton.active = enabled;
            this.writeButton.active = enabled;
        });
        this.addWidget(this.keyField);
        this.addWidget(this.valueField);

        this.readButton = this.addButton(new Button(this.leftPos + 52, this.topPos + 32, 50, 12, new StringTextComponent("Read"), button -> {
            String key = this.keyField.getValue();
            if (key.isEmpty() || this.tileEntityPosTerminal == null) return;
            this.valueField.setValue(MessageWriteCard.readCard(this.tileEntityPosTerminal, key));
            this.info = "read";
        }));
        this.writeButton = this.addButton(new Button(this.leftPos + 112, this.topPos + 32, 50, 12, new StringTextComponent("Write"), button -> {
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
        }));
        this.linkButton = this.addButton(new Button(this.leftPos + 52, this.topPos + 48, 100, 20, new StringTextComponent("Link"), button -> {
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
        }));
        this.readButton.active = false;
        this.writeButton.active = false;
    }

    @Override
    public void render(MatrixStack matrixStack, int mouseX, int mouseY, float partialTicks)
    {
        this.renderBackground(matrixStack);
        super.render(matrixStack, mouseX, mouseY, partialTicks);
        this.keyField.render(matrixStack, mouseX, mouseY, partialTicks);
        this.valueField.render(matrixStack, mouseX, mouseY, partialTicks);
        this.renderTooltip(matrixStack, mouseX, mouseY);
    }

    @Override
    protected void renderLabels(MatrixStack matrixStack, int mouseX, int mouseY)
    {
        this.font.draw(matrixStack, this.title, 52.0F, 6.0F, 0x404040);
        this.font.draw(matrixStack, this.inventory.getDisplayName(), 8.0F, (float) (this.imageHeight - 96 + 2), 0x404040);
        int infoX = Math.max(58, 8 + this.font.width(this.inventory.getDisplayName()) + 6);
        int maxInfoWidth = Math.max(0, this.imageWidth - 8 - infoX);
        String clippedInfo = this.font.plainSubstrByWidth(this.info, maxInfoWidth);
        this.font.draw(matrixStack, clippedInfo, (float) infoX, (float) (this.imageHeight - 96 + 2), 0x404040);
    }

    @Override
    protected void renderBg(MatrixStack matrixStack, float partialTicks, int mouseX, int mouseY)
    {
        RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.minecraft.getTextureManager().bind(POS_TERMINAL_GUI_TEXTURES);
        int x = (this.width - this.imageWidth) / 2;
        int y = (this.height - this.imageHeight) / 2;
        this.blit(matrixStack, x, y, 0, 0, this.imageWidth, this.imageHeight);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button)
    {
        this.keyField.setFocus(false);
        this.valueField.setFocus(false);
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers)
    {
        if (keyCode == GLFW.GLFW_KEY_ESCAPE)
        {
            this.minecraft.player.closeContainer();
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
    public void tick()
    {
        super.tick();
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

    @Override
    public void removed()
    {
        super.removed();
        this.minecraft.keyboardHandler.setSendRepeatsToGui(false);
    }
}
