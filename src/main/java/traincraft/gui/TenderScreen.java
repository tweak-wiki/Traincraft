/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.gui;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import traincraft.Traincraft;

/** Tender inventory with a water gauge, upstream coords. */
public class TenderScreen extends AbstractContainerScreen<ContainerTenderMenu> {

    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(
            Traincraft.MOD_ID, "textures/gui/gui_tender.png");

    public TenderScreen(ContainerTenderMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.blit(TEXTURE, this.leftPos, this.topPos, 0, 0, this.imageWidth, this.imageHeight);
        int capacity = this.menu.fluidCapacity();
        if (capacity > 0) {
            int level = net.minecraft.util.Mth.clamp(
                    (int) (this.menu.fluidAmount() * 50L / capacity), 0, 50);
            if (level > 0) {
                graphics.blit(TEXTURE, this.leftPos + 143, this.topPos + 69 - level,
                        190, 69 - level, 18, level);
            }
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        this.renderTooltip(graphics, mouseX, mouseY);
    }
}
