/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.gui;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.SlotItemHandler;
import traincraft.api.AbstractRollingStock;

/**
 * Shared vehicle-menu plumbing: stock-resolved slots plus the player
 * inventory at the upstream coords. Entity id travels in the menu open data.
 */
public abstract class ContainerStockMenu extends AbstractContainerMenu {

    protected final AbstractRollingStock<?> stock;

    protected ContainerStockMenu(MenuType<?> type, int containerId, Inventory playerInventory,
                                 AbstractRollingStock<?> stock) {
        super(type, containerId);
        this.stock = stock;
    }

    public AbstractRollingStock<?> stock() {
        return this.stock;
    }

    /** Null when the stock is missing (client opening race); menus show empty. */
    protected static IItemHandler handlerOf(
            @org.jetbrains.annotations.Nullable AbstractRollingStock<?> stock) {
        return stock == null ? null : stock.getInventory(null);
    }

    protected void addPlayerSlots(Inventory playerInventory, int x0, int y0) {
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(playerInventory, col + row * 9 + 9, x0 + col * 18, y0 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(playerInventory, col, x0 + col * 18, y0 + 58));
        }
    }

    protected void addHandlerSlots(IItemHandler handler, int[][] at) {
        java.util.Objects.requireNonNull(handler, "handler");
        java.util.Objects.requireNonNull(at, "at");
        if (handler.getSlots() < at.length) {
            throw new IllegalArgumentException(
                    "Handler has " + handler.getSlots() + " slots for " + at.length + " positions");
        }
        for (int i = 0; i < at.length; i++) {
            if (at[i] == null || at[i].length < 2) {
                throw new IllegalArgumentException("Bad slot position at row " + i);
            }
            addSlot(new SlotItemHandler(handler, i, at[i][0], at[i][1]));
        }
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack original = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (slot != null && slot.hasItem()) {
            ItemStack inSlot = slot.getItem();
            original = inSlot.copy();
            int stockSlots = stockSlotCount();
            if (index < stockSlots) {
                if (!moveItemStackTo(inSlot, stockSlots, this.slots.size(), true)) {
                    return ItemStack.EMPTY;
                }
            } else if (!moveItemStackTo(inSlot, 0, stockSlots, false)) {
                return ItemStack.EMPTY;
            }
            if (inSlot.isEmpty()) {
                slot.setByPlayer(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }
        }
        return original;
    }

    /** Vehicle slots come first; subclasses with data slots override. */
    protected int stockSlotCount() {
        return this.slots.size() - 36;
    }

    @Override
    public boolean stillValid(Player player) {
        return this.stock != null && this.stock.isAlive()
                && this.stock.canPlayerOpenGuiOrContainer(player);
    }
}
