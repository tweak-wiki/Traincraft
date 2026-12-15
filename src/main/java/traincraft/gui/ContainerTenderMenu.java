/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.gui;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.MenuType;
import traincraft.api.AbstractRollingStock;
import traincraft.network.TCMenus;

/** Tender inventory: single slot plus 3x3 storage, upstream coords. */
public class ContainerTenderMenu extends ContainerStockMenu {

    private static final int[][] SLOTS = {
            {8, 53},
            {44, 18}, {62, 18}, {80, 18},
            {44, 36}, {62, 36}, {80, 36},
            {44, 54}, {62, 54}, {80, 54},
    };

    private final net.minecraft.world.inventory.SimpleContainerData data =
            new net.minecraft.world.inventory.SimpleContainerData(2);
    public ContainerTenderMenu(MenuType<ContainerTenderMenu> type, int containerId,
                               Inventory playerInventory, AbstractRollingStock<?> stock) {
        super(type, containerId, playerInventory, stock);
        var handler = handlerOf(stock);
        if (handler != null) {
            addHandlerSlots(handler, SLOTS);
        }
        addDataSlots(data);
        addPlayerSlots(playerInventory, 8, 84);
    }

    @Override
    public void broadcastChanges() {
        if (this.stock != null) {
            var tank = this.stock.getFluidTank(null);
            if (tank != null) {
                this.data.set(0, tank.getFluidInTank(0).getAmount());
                this.data.set(1, tank.getTankCapacity(0));
            }
        }
        super.broadcastChanges();
    }

    public int fluidAmount() {
        return this.data.get(0);
    }

    public int fluidCapacity() {
        return this.data.get(1);
    }

    public ContainerTenderMenu(int containerId, Inventory playerInventory,
                               AbstractRollingStock<?> stock) {
        this(TCMenus.TENDER_MENU.get(), containerId, playerInventory, stock);
    }
}
