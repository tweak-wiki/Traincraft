/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.blocks.distillery;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import traincraft.Traincraft;

public class ScreenDistillery extends AbstractContainerScreen<ContainerDistillery> {

    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(Traincraft.MOD_ID, "textures/gui/gui_distillation_tower2.png");

    public ScreenDistillery(ContainerDistillery menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        this.imageWidth = 176;
        this.imageHeight = 166;
    }

     @Override
     protected void renderBg(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY) {
        int x = (this.width - this.imageWidth) / 2;
        int y = (this.height - this.imageHeight) / 2;
        guiGraphics.blit(TEXTURE, x, y, 0, 0, this.imageWidth, this.imageHeight);

        int maxBurn = menu.data.get(ContainerDistillery.DATA_MAX_BURN);
        if (maxBurn > 0) {
            int burnHeight = (int) (13.0f * menu.data.get(ContainerDistillery.DATA_BURN) / maxBurn);
            guiGraphics.blit(TEXTURE, x + 58, y + 37 + (13 - burnHeight), 176, 13 - burnHeight, 13, burnHeight);
        }

         int maxRecipe = menu.data.get(ContainerDistillery.DATA_MAX_RECIPE_BURN);
         if (maxRecipe > 0) {
             int remaining = net.minecraft.util.Mth.clamp(menu.data.get(ContainerDistillery.DATA_RECIPE_BURN), 0, maxRecipe);
             int progress = (int) (24.0f * (maxRecipe - remaining) / maxRecipe);
             guiGraphics.blit(TEXTURE, x + 86, y + 35, 176, 0, progress, 38);
         }

        int fluidAmount = menu.data.get(ContainerDistillery.DATA_FLUID_AMOUNT);
        int fluidCapacity = TileDistillery.FLUID_TANK_CAPACITY;
        if (fluidCapacity > 0 && fluidAmount > 0) {
            int fluidHeight = (int) (52.0f * fluidAmount / fluidCapacity);
            guiGraphics.blit(TEXTURE, x + 144, y + 6 + (52 - fluidHeight), 189, 52 - fluidHeight, 20, fluidHeight);
        }
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(guiGraphics, mouseX, mouseY, partialTick);
        super.render(guiGraphics, mouseX, mouseY, partialTick);
        renderTooltip(guiGraphics, mouseX, mouseY);

        int fluidId = menu.data.get(ContainerDistillery.DATA_FLUID_ID);
        int x = (this.width - this.imageWidth) / 2;
        int y = (this.height - this.imageHeight) / 2;

        if (mouseX >= x + 144 && mouseX < x + 164 && mouseY >= y + 6 && mouseY < y + 58) {
            int amount = menu.data.get(ContainerDistillery.DATA_FLUID_AMOUNT);
            if (amount > 0 && fluidId >= 0) {
                 var fluid = net.minecraft.core.registries.BuiltInRegistries.FLUID.byId(fluidId);
                 if (fluid != net.minecraft.world.level.material.Fluids.EMPTY) {
                    int fluidCapacity = TileDistillery.FLUID_TANK_CAPACITY;
                    guiGraphics.renderTooltip(this.font, fluid.getFluidType().getDescription().copy()
                        .append(Component.literal(String.format(" (%d / %d mB)", amount, fluidCapacity))), mouseX, mouseY);
                }
            }
        }
    }
}
