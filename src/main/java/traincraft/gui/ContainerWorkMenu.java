/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.gui;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.SlotItemHandler;
import traincraft.api.AbstractRollingStock;
import traincraft.entity.stock.WorkCartBase;
import traincraft.network.TCMenus;

/** Work cart furnace: input/fuel/output at upstream coords. */
public class ContainerWorkMenu extends ContainerStockMenu {

    private final net.minecraft.world.inventory.SimpleContainerData data =
            new net.minecraft.world.inventory.SimpleContainerData(2);

    public ContainerWorkMenu(MenuType<ContainerWorkMenu> type, int containerId,
                             Inventory playerInventory, AbstractRollingStock<?> stock) {
        super(type, containerId, playerInventory, stock);
        var handler = handlerOf(stock);
        if (handler != null) {
            addSlot(new SlotItemHandler(handler, WorkCartBase.INPUT_SLOT, 56, 17));
            addSlot(new SlotItemHandler(handler, WorkCartBase.FUEL_SLOT, 56, 53));
            addSlot(new SlotItemHandler(handler, WorkCartBase.OUTPUT_SLOT, 116, 35) {
                @Override
                public boolean mayPlace(ItemStack stack) {
                    return false;
                }
            });
        }
        addDataSlots(data);
        addPlayerSlots(playerInventory, 8, 84);
    }

    @Override
    public void broadcastChanges() {
        if (this.stock instanceof WorkCartBase work) {
            this.data.set(0, work.getBurnTime());
            this.data.set(1, work.getCookTime());
        }
        super.broadcastChanges();
    }

    public int burnTime() {
        return this.data.get(0);
    }

    public int cookTime() {
        return this.data.get(1);
    }

    public ContainerWorkMenu(int containerId, Inventory playerInventory,
                             AbstractRollingStock<?> stock) {
        this(TCMenus.WORK_MENU.get(), containerId, playerInventory, stock);
    }
}
