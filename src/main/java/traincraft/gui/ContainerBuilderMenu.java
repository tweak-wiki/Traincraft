/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.gui;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.MenuType;
import traincraft.api.AbstractRollingStock;
import traincraft.network.TCMenus;

/**
 * Track-layer storage: fuel/rail/tunnel/ballast/roof slots at upstream coords.
 * Slot type restrictions arrive with the auto-laying behavior.
 */
public class ContainerBuilderMenu extends ContainerStockMenu {

    private static final int[][] SLOTS = {
            {8, 53}, {8, 73}, {64, 63}, {64, 45}, {46, 8}, {64, 8}, {82, 8}, {84, 32},
    };

    public ContainerBuilderMenu(MenuType<ContainerBuilderMenu> type, int containerId,
                                Inventory playerInventory, AbstractRollingStock<?> stock) {
        super(type, containerId, playerInventory, stock);
        var handler = handlerOf(stock);
        if (handler == null) {
            // Client stock-resolution race: keep SLOTS.length slots so client/server
            // slot indices stay aligned; stillValid() already rejects null stock.
            handler = new net.neoforged.neoforge.items.ItemStackHandler(SLOTS.length);
        }
        addHandlerSlots(handler, SLOTS);
        addPlayerSlots(playerInventory, 90, 112);
    }

    public ContainerBuilderMenu(int containerId, Inventory playerInventory,
                                AbstractRollingStock<?> stock) {
        this(TCMenus.BUILDER_MENU.get(), containerId, playerInventory, stock);
    }
}
