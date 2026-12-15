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

/** Work cart furnace with lit flame and cook arrow. */
public class WorkScreen extends AbstractContainerScreen<ContainerWorkMenu> {

    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(
            Traincraft.MOD_ID, "textures/gui/furnace.png");

    public WorkScreen(ContainerWorkMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.blit(TEXTURE, this.leftPos, this.topPos, 0, 0, this.imageWidth, this.imageHeight);
        if (this.menu.burnTime() > 0) {
            graphics.blit(TEXTURE, this.leftPos + 56, this.topPos + 36, 176, 0, 14, 14);
        }
        int cook = this.menu.cookTime();
        if (cook > 0) {
            int width = Math.min(24, cook * 24 / 200);
            graphics.blit(TEXTURE, this.leftPos + 79, this.topPos + 34, 176, 14, width, 17);
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        this.renderTooltip(graphics, mouseX, mouseY);
    }
}
