/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.gui;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.neoforged.neoforge.items.SlotItemHandler;
import traincraft.network.TCMenus;

/**
 * Zeppelin/digger inventory: fuel slot plus 3x3 cargo at upstream coords
 * (slots 10-13 of the 14-slot store stay hidden, as upstream).
 */
public class ContainerFlyerMenu extends AbstractContainerMenu {

    private final net.minecraft.world.entity.Entity flyer;
    private final net.minecraft.world.inventory.SimpleContainerData data =
            new net.minecraft.world.inventory.SimpleContainerData(1);

    public ContainerFlyerMenu(MenuType<ContainerFlyerMenu> type, int containerId,
                              Inventory playerInventory, net.minecraft.world.entity.Entity flyer) {
        super(type, containerId);
        this.flyer = flyer;
        if (flyer instanceof FlyerInventory inv) {
            var handler = inv.flyerInventory();
            addSlot(new SlotItemHandler(handler, 0, 8, 53));
            int slot = 1;
            for (int row = 0; row < 3; row++) {
                for (int col = 0; col < 3; col++) {
                    addSlot(new SlotItemHandler(handler, slot++, 80 + col * 18, 18 + row * 18));
                }
            }
        }
        addDataSlots(this.data);
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(playerInventory, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(playerInventory, col, 8 + col * 18, 142));
        }
    }

    @Override
    public void broadcastChanges() {
        if (this.flyer instanceof FlyerInventory inv) {
            this.data.set(0, inv.flyerFuel());
        }
        super.broadcastChanges();
    }

    public int fuel() {
        return this.data.get(0);
    }

    @Override
    public net.minecraft.world.item.ItemStack quickMoveStack(Player player, int index) {
        net.minecraft.world.item.ItemStack result = net.minecraft.world.item.ItemStack.EMPTY;
        Slot slot = index >= 0 && index < this.slots.size() ? this.slots.get(index) : null;
        if (slot != null && slot.hasItem()) {
            net.minecraft.world.item.ItemStack stack = slot.getItem();
            result = stack.copy();
            if (index < 10) {
                if (!this.moveItemStackTo(stack, 10, this.slots.size(), true)) {
                    return net.minecraft.world.item.ItemStack.EMPTY;
                }
            } else if (!this.moveItemStackTo(stack, 0, 10, false)) {
                return net.minecraft.world.item.ItemStack.EMPTY;
            }
            if (stack.isEmpty()) {
                slot.set(net.minecraft.world.item.ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }
        }
        return result;
    }

    public static ContainerFlyerMenu zeppelin(int containerId, Inventory playerInventory,
                                              RegistryFriendlyByteBuf buf) {
        return new ContainerFlyerMenu(TCMenus.ZEPPELIN_MENU.get(), containerId, playerInventory,
                traincraft.client.ClientMenus.entity(buf));
    }

    public static ContainerFlyerMenu digger(int containerId, Inventory playerInventory,
                                            RegistryFriendlyByteBuf buf) {
        return new ContainerFlyerMenu(TCMenus.DIGGER_MENU.get(), containerId, playerInventory,
                traincraft.client.ClientMenus.entity(buf));
    }

    @Override
    public boolean stillValid(Player player) {
        return this.flyer != null && this.flyer.isAlive()
                && player.distanceToSqr(this.flyer) <= 64.0;
    }
}
