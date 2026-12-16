/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.gui;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.MenuType;
import traincraft.api.AbstractRollingStock;
import traincraft.network.TCMenus;

/** Locomotive inventory: fuel + liquid slots plus 3x3 storage, upstream coords. */
public class ContainerLocoMenu extends ContainerStockMenu {

    private static final int[][] STANDARD = {
            {8, 53}, {32, 53},
            {80, 18}, {98, 18}, {116, 18},
            {80, 36}, {98, 36}, {116, 36},
            {80, 54}, {98, 54}, {116, 54},
    };
    private static final int[][] FORNEY = {
            {8, 34}, {8, 53},
            {44, 18}, {62, 18}, {80, 18},
            {44, 36}, {62, 36}, {80, 36},
            {44, 54}, {62, 54}, {80, 54},
    };

    public ContainerLocoMenu(MenuType<ContainerLocoMenu> type, int containerId,
                             Inventory playerInventory, AbstractRollingStock<?> stock,
                             boolean forney) {
        super(type, containerId, playerInventory, stock);
        var handler = handlerOf(stock);
        if (handler == null) {
            // Client stock-resolution race: keep 11 stock slots so client/server
            // slot indices stay aligned; stillValid() already rejects null stock.
            handler = new net.neoforged.neoforge.items.ItemStackHandler(STANDARD.length);
        }
        addHandlerSlots(handler, forney ? FORNEY : STANDARD);
        addPlayerSlots(playerInventory, 8, 84);
    }

    public ContainerLocoMenu(int containerId, Inventory playerInventory,
                             AbstractRollingStock<?> stock, boolean forney) {
        this(TCMenus.LOCO_MENU.get(), containerId, playerInventory, stock, forney);
    }
}
