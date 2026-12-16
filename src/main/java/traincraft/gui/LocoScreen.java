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
import traincraft.api.LocomotiveDiesel;
import traincraft.api.LocomotiveElectric;
import traincraft.api.LocomotiveSteam;

/** Locomotive inventory. Texture follows the traction kind. */
public class LocoScreen extends AbstractContainerScreen<ContainerLocoMenu> {

    private static final ResourceLocation STEAM = texture("gui_loco_steam.png");
    private static final ResourceLocation FORNEY = texture("gui_forney.png");
    private static final ResourceLocation DIESEL = texture("gui_loco_diesel.png");
    private static final ResourceLocation ELECTRIC = texture("gui_tram.png");
    private static final ResourceLocation FALLBACK = texture("gui_loco.png");

    public LocoScreen(ContainerLocoMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
    }

    private ResourceLocation texture() {
        var stock = this.menu.stock();
        if (stock instanceof LocomotiveSteam) {
            return stock.isForney() ? FORNEY : STEAM;
        }
        if (stock instanceof LocomotiveDiesel) {
            return DIESEL;
        }
        if (stock instanceof LocomotiveElectric) {
            return ELECTRIC;
        }
        return FALLBACK;
    }

    private static ResourceLocation texture(String file) {
        return ResourceLocation.fromNamespaceAndPath(Traincraft.MOD_ID, "textures/gui/" + file);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.blit(texture(), this.leftPos, this.topPos, 0, 0, this.imageWidth, this.imageHeight);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        this.renderTooltip(graphics, mouseX, mouseY);
    }
}
