/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.gui;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.neoforge.network.PacketDistributor;
import traincraft.Traincraft;
import traincraft.entity.stock.JukeBoxBase;
import traincraft.network.JukeboxUrlPayload;

/** Stream URL editor. Only .m3u and .pls radio streams, as upstream. */
public class JukeboxScreen extends AbstractContainerScreen<ContainerJukeboxMenu> {

    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(
            Traincraft.MOD_ID, "textures/gui/gui_jukebox.png");

    private EditBox field;

    public JukeboxScreen(ContainerJukeboxMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
    }

    @Override
    protected void init() {
        super.init();
        String draft = this.field == null ? null : this.field.getValue();
        this.field = new EditBox(this.font, this.leftPos + 10, this.topPos + 50,
                this.imageWidth - 16, 16, Component.translatable("screen.traincraft.jukebox.url"));
        this.field.setMaxLength(1000);
        if (draft != null) {
            this.field.setValue(draft);
        } else if (this.menu.stock() instanceof JukeBoxBase jukebox) {
            this.field.setValue(jukebox.getStreamURL());
        }
        this.addRenderableWidget(this.field);
        this.addRenderableWidget(Button.builder(Component.translatable("gui.done"), button -> {
            String url = this.field.getValue().trim();
            if (this.menu.stock() != null && (url.isEmpty() || isRemoteHttpUrl(url))) {
                PacketDistributor.sendToServer(
                        new JukeboxUrlPayload(this.menu.stock().getId(), url));
            }
            onClose();
        }).bounds(this.leftPos + 10, this.topPos + 72, 80, 20).build());
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        // No inventory slots in this menu: draw only the title, not the default
        // "Inventory" label that lands on the Done button row.
        graphics.drawString(this.font, this.title, this.titleLabelX, this.titleLabelY,
                4210752, false);
    }

    private static boolean isRemoteHttpUrl(String url) {
        try {
            var uri = new java.net.URI(url);
            String scheme = uri.getScheme();
            return ("http".equalsIgnoreCase(scheme) || "https".equalsIgnoreCase(scheme))
                    && uri.getHost() != null;
        } catch (Exception e) {
            return false;
        }
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.blit(TEXTURE, this.leftPos, this.topPos, 0, 0, this.imageWidth, this.imageHeight);
        graphics.drawString(this.font, "Paste the stream link below.",
                this.leftPos + 10, this.topPos + 20, 0x404040, false);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        this.renderTooltip(graphics, mouseX, mouseY);
    }
}
