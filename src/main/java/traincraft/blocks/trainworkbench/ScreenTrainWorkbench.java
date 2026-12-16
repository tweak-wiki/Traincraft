/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.blocks.trainworkbench;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import traincraft.Traincraft;
import traincraft.recipe.TCRecipes;
import traincraft.recipe.TrainWorkbenchRecipe;

import java.util.ArrayList;
import java.util.List;

public class ScreenTrainWorkbench extends AbstractContainerScreen<ContainerTrainWorkbench> {

    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(Traincraft.MOD_ID, "textures/gui/gui_builder.png");

    private static final int PANEL_W = 120;
    private static final int ROW_H = 18;
    private static final int ROWS = 9;

    private final List<ItemStack> entries = new ArrayList<>();
    private int offset;

    public ScreenTrainWorkbench(ContainerTrainWorkbench menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        this.imageWidth = 176;
        this.imageHeight = 166;
    }

     @Override
     protected void init() {
         super.init();
         rebuildEntries();
         int selected = menu.getSelectedIndex();
         if (selected >= 0) {
             offset = Math.max(0, Math.min(selected, Math.max(0, entries.size() - ROWS)));
         }
     }

     private void rebuildEntries() {
         entries.clear();
         if (minecraft == null || minecraft.level == null) return;
         var recipes = minecraft.level.getRecipeManager().getAllRecipesFor(TCRecipes.TRAIN_WORKBENCH_TYPE.get()).stream()
             .sorted(java.util.Comparator.comparing(h -> h.id().toString()))
             .toList();
         for (var holder : recipes) {
             if (holder.value() instanceof TrainWorkbenchRecipe recipe) {
                 entries.add(recipe.getResultItem(minecraft.level.registryAccess()).copy());
             }
         }
         offset = Math.max(0, Math.min(offset, Math.max(0, entries.size() - ROWS)));
     }

    private int panelX() {
        return leftPos + imageWidth + 4;
    }

    private int panelY() {
        return topPos - 2;
    }

    @Override
     protected void renderBg(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY) {
         guiGraphics.blit(TEXTURE, leftPos, topPos, 0, 0, this.imageWidth, this.imageHeight);
         if (minecraft != null && minecraft.level != null
                 && entries.size() != minecraft.level.getRecipeManager().getAllRecipesFor(TCRecipes.TRAIN_WORKBENCH_TYPE.get()).size()) {
             rebuildEntries();
         }
        int px = panelX();
        int py = panelY();
        guiGraphics.fill(px - 1, py - 1, px + PANEL_W + 1, py + ROWS * ROW_H + 1, 0xFF000000);
        guiGraphics.fill(px, py, px + PANEL_W, py + ROWS * ROW_H, 0xFF383838);
        int selected = menu.getSelectedIndex();
        for (int row = 0; row < ROWS; row++) {
            int idx = offset + row;
            if (idx >= entries.size()) break;
            int ry = py + row * ROW_H;
            if (idx == selected) {
                guiGraphics.fill(px, ry, px + PANEL_W, ry + ROW_H, 0xFF606060);
            }
             ItemStack stack = entries.get(idx);
             guiGraphics.renderItem(stack, px + 1, ry + 1);
             guiGraphics.drawString(font, font.plainSubstrByWidth(stack.getHoverName().getString(), PANEL_W - 24), px + 20, ry + 5, 0xFFFFFF, false);
         }
     }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(guiGraphics, mouseX, mouseY, partialTick);
        super.render(guiGraphics, mouseX, mouseY, partialTick);
        int row = rowAt(mouseX, mouseY);
        if (row >= 0) {
            guiGraphics.renderTooltip(font, entries.get(offset + row), mouseX, mouseY);
        } else {
            renderTooltip(guiGraphics, mouseX, mouseY);
        }
    }

    private int rowAt(double mouseX, double mouseY) {
        int px = panelX();
        int py = panelY();
        if (mouseX < px || mouseX >= px + PANEL_W || mouseY < py || mouseY >= py + ROWS * ROW_H) {
            return -1;
        }
        int row = (int) ((mouseY - py) / ROW_H);
        return offset + row < entries.size() ? row : -1;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int row = rowAt(mouseX, mouseY);
        if (row >= 0 && button == 0 && minecraft != null && minecraft.gameMode != null) {
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, offset + row);
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (mouseX >= panelX() && mouseX < panelX() + PANEL_W) {
            offset = Math.max(0, Math.min(Math.max(0, entries.size() - ROWS), offset - (int) Math.signum(scrollY)));
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }
}
