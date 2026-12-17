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
        if (handler == null) {
            // Client stock-resolution race: keep 3 slots so client/server
            // slot indices stay aligned; stillValid() already rejects null stock.
            handler = new net.neoforged.neoforge.items.ItemStackHandler(3);
        }
        addSlot(new SlotItemHandler(handler, WorkCartBase.INPUT_SLOT, 56, 17));
        addSlot(new SlotItemHandler(handler, WorkCartBase.FUEL_SLOT, 56, 53) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return stack.getBurnTime(null) > 0;
            }
        });
        addSlot(new SlotItemHandler(handler, WorkCartBase.OUTPUT_SLOT, 116, 35) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }

            @Override
            public void onTake(net.minecraft.world.entity.player.Player player, ItemStack stack) {
                traincraft.advancement.TCAdvancements.fire(player, stack);
                super.onTake(player, stack);
            }
        });
        addDataSlots(data);
        addPlayerSlots(playerInventory, 8, 84);
    }
    @Override
    public ItemStack quickMoveStack(net.minecraft.world.entity.player.Player player, int index) {
        if (index < 0 || index >= this.slots.size()) {
            return ItemStack.EMPTY;
        }
        net.minecraft.world.inventory.Slot slot = this.slots.get(index);
        // Shift-clicking fuel from the player inventory must land in the fuel
        // slot, not the input slot the generic stock routing fills first.
        if (slot != null && slot.hasItem() && index >= stockSlotCount()
                && slot.getItem().getBurnTime(null) > 0) {
            ItemStack stack = slot.getItem();
            ItemStack original = stack.copy();
            if (!moveItemStackTo(stack, WorkCartBase.FUEL_SLOT, WorkCartBase.FUEL_SLOT + 1, false)) {
                return ItemStack.EMPTY;
            }
            if (stack.isEmpty()) {
                slot.setByPlayer(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }
            return original;
        }
        return super.quickMoveStack(player, index);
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
