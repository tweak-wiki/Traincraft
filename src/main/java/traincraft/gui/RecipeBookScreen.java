/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.gui;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import traincraft.items.ItemRecipeBook;
import traincraft.recipe.TCRecipes;
import traincraft.recipe.TrainWorkbenchRecipe;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Paged browser over the train workbench recipes. Page persists on the book. */
public class RecipeBookScreen extends AbstractContainerScreen<ContainerRecipeBook> {

    private static final int PER_PAGE = 8;

    private final List<RecipeHolder<TrainWorkbenchRecipe>> recipes = new ArrayList<>();
    private int page;
    private Button prev;
    private Button next;

    public RecipeBookScreen(ContainerRecipeBook menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        this.imageWidth = 256;
        this.imageHeight = 224; // header + PER_PAGE rows (22px each) + button/footer strip
    }

    @Override
    protected void init() {
        super.init();
        this.recipes.clear();
        if (this.minecraft != null && this.minecraft.level != null) {
            this.recipes.addAll(this.minecraft.level.getRecipeManager()
                    .getAllRecipesFor(TCRecipes.TRAIN_WORKBENCH_TYPE.get()));
            this.recipes.sort(Comparator.comparing(
                    h -> h.value().getResultItem(this.minecraft.level.registryAccess())
                            .getHoverName().getString()));
        }
        ItemStack held = findRecipeBook();
        this.page = held.getItem() instanceof traincraft.items.ItemRecipeBook
                ? ItemRecipeBook.getPage(held) : 0;
        clampPage();
        int pages = pageCount();
        this.prev = this.addRenderableWidget(Button.builder(Component.literal("<"), b -> turn(-1))
                .bounds(this.leftPos + 10, this.topPos + this.imageHeight - 24, 20, 20).build());
        this.next = this.addRenderableWidget(Button.builder(Component.literal(">"), b -> turn(1))
                .bounds(this.leftPos + this.imageWidth - 30, this.topPos + this.imageHeight - 24, 20, 20)
                .build());
        this.prev.active = this.page > 0;
        this.next.active = this.page < pages - 1;
    }

    private ItemStack findRecipeBook() {
        if (this.minecraft == null || this.minecraft.player == null) {
            return ItemStack.EMPTY;
        }
        ItemStack main = this.minecraft.player.getMainHandItem();
        if (main.getItem() instanceof ItemRecipeBook) {
            return main;
        }
        ItemStack off = this.minecraft.player.getOffhandItem();
        return off.getItem() instanceof ItemRecipeBook ? off : main;
    }

    private void turn(int delta) {
        this.page += delta;
        clampPage();
        ItemStack held = findRecipeBook();
        if (held.getItem() instanceof ItemRecipeBook) {
            ItemRecipeBook.setPage(held, this.page);
            net.neoforged.neoforge.network.PacketDistributor.sendToServer(
                    new traincraft.network.RecipeBookPagePayload(this.page));
        }
        this.prev.active = this.page > 0;
        this.next.active = this.page < pageCount() - 1;
    }

    private int pageCount() {
        return Math.max(1, (this.recipes.size() + PER_PAGE - 1) / PER_PAGE);
    }

    private void clampPage() {
        this.page = Math.max(0, Math.min(this.page, pageCount() - 1));
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        if (this.minecraft == null || this.minecraft.level == null) {
            return;
        }
        int y = this.topPos + 20;
        int from = this.page * PER_PAGE;
        for (int i = from; i < Math.min(from + PER_PAGE, this.recipes.size()); i++) {
            var recipe = this.recipes.get(i).value();
            ItemStack result = recipe.getResultItem(this.minecraft.level.registryAccess());
            graphics.drawString(this.font, result.getHoverName(), this.leftPos + 12, y, 0x404040, false);
            y += 10;
            graphics.drawString(this.font, summarize(recipe), this.leftPos + 18, y, 0x707070, false);
            y += 12;
        }
        String count = (this.page + 1) + "/" + pageCount();
        graphics.drawString(this.font, count,
                this.leftPos + (this.imageWidth - this.font.width(count)) / 2,
                this.topPos + this.imageHeight - 18, 0x404040, false);
    }

    private String summarize(TrainWorkbenchRecipe recipe) {
        Map<String, Integer> parts = new LinkedHashMap<>();
        var ingredients = recipe.getIngredients();
        var counts = recipe.getSlotCounts();
        for (int i = 0; i < ingredients.size(); i++) {
            Ingredient ingredient = ingredients.get(i);
            if (ingredient.isEmpty()) {
                continue;
            }
            // One representative alternative per slot; charging every alternative
            // the full count implies all of them are consumed.
            ItemStack[] alternatives = ingredient.getItems();
            if (alternatives.length > 0) {
                String label = alternatives[0].getHoverName().getString()
                        + (alternatives.length > 1 ? " (+" + (alternatives.length - 1) + " more)" : "");
                parts.merge(label, counts.get(i), Integer::sum);
            }
        }
        StringBuilder sb = new StringBuilder();
        for (var entry : parts.entrySet()) {
            if (sb.length() > 0) {
                sb.append(", ");
            }
            sb.append(entry.getValue()).append("x ").append(entry.getKey());
            if (this.font.width(sb.toString()) > this.imageWidth - 30) {
                return this.font.plainSubstrByWidth(sb.toString(), this.imageWidth - 36) + "…";
            }
        }
        return sb.toString();
    }

    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        // Uses the default dimmed container background.
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        // No inventory slots in this menu: draw only the title, not the default
        // "Inventory" label that would land in the middle of the recipe rows.
        graphics.drawString(this.font, this.title, this.titleLabelX, this.titleLabelY, 0x404040, false);
    }
}
