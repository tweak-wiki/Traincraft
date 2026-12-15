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

/** Zeppelin/digger inventory with the fuel bar, on the shared GUI texture. */
public class FlyerScreen extends AbstractContainerScreen<ContainerFlyerMenu> {

    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(
            Traincraft.MOD_ID, "textures/gui/gui_zeppelin.png");

    public FlyerScreen(ContainerFlyerMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.blit(TEXTURE, this.leftPos, this.topPos, 0, 0, this.imageWidth, this.imageHeight);
        int fuel = Math.max(0, Math.min(1000, this.menu.fuel()));
        if (fuel > 0) {
            int height = fuel * 14 / 1000;
            graphics.blit(TEXTURE, this.leftPos + 8, this.topPos + 36 + 14 - height,
                    176, 14 - height, 14, height + 2);
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        this.renderTooltip(graphics, mouseX, mouseY);
    }
}
