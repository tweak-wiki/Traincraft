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

/** Track-layer storage on the wide builder texture. */
public class BuilderScreen extends AbstractContainerScreen<ContainerBuilderMenu> {

    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(
            Traincraft.MOD_ID, "textures/gui/gui_builder.png");

    public BuilderScreen(ContainerBuilderMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        this.imageWidth = 255;
        this.imageHeight = 193;
        // Superclass derived inventoryLabelY from the default 166 height; re-sync it
        // so the "Inventory" label sits above the player slots instead of the stock slots.
        this.inventoryLabelY = this.imageHeight - 96;
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.blit(TEXTURE, this.leftPos, this.topPos, 0, 0, this.imageWidth, this.imageHeight);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        this.renderTooltip(graphics, mouseX, mouseY);
    }
}
