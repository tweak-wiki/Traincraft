/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.blocks.openhearthfurnace;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.SlotItemHandler;
import org.jetbrains.annotations.Nullable;

public class ContainerOpenHearthFurnace extends AbstractContainerMenu {

    final TileOpenHearthFurnace tile;
    private final IItemHandler handler;
    public final ContainerData data;
    public static final int DATA_BURN = 0;
    public static final int DATA_MAX_BURN = 1;
    public static final int DATA_COOK = 2;
    public static final int DATA_MAX_COOK = 3;

    public ContainerOpenHearthFurnace(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, null);
    }

    public ContainerOpenHearthFurnace(int containerId, Inventory playerInventory, TileOpenHearthFurnace tile) {
        super(traincraft.network.TCMenus.OPEN_HEARTH_FURNACE.get(), containerId);
        this.tile = tile;
        this.handler = tile != null ? tile.getItemHandler() : new ItemStackHandler(TileOpenHearthFurnace.INVENTORY_SIZE);
        this.data = createData(tile);
        addDataSlots(this.data);

        addSlot(new SlotItemHandler(handler, TileOpenHearthFurnace.INPUT_SLOT, 56, 17));
        addSlot(new SlotItemHandler(handler, TileOpenHearthFurnace.FUEL_SLOT, 56, 53));
        addSlot(new OutputSlot(handler, TileOpenHearthFurnace.OUTPUT_SLOT, 116, 35));

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(playerInventory, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(playerInventory, col, 8 + col * 18, 142));
        }
    }

     private static ContainerData createData(@Nullable TileOpenHearthFurnace tile) {
         return new ContainerData() {
             private final int[] clientValues = new int[4];
             @Override public int get(int index) {
                 if (tile == null) return index >= 0 && index < clientValues.length ? clientValues[index] : 0;
                 return switch (index) {
                     case DATA_BURN -> tile.getBurnTime();
                     case DATA_MAX_BURN -> tile.getMaxBurnTime();
                     case DATA_COOK -> tile.getCookTime();
                     case DATA_MAX_COOK -> tile.getMaxCookTime();
                     default -> 0;
                 };
             }
             @Override public void set(int index, int value) { if (index >= 0 && index < clientValues.length) clientValues[index] = value; }
             @Override public int getCount() { return 4; }
         };
     }

     public ItemStack quickMoveStack(Player player, int index) {
         ItemStack result = ItemStack.EMPTY;
         if (index < 0 || index >= this.slots.size()) {
             return result;
         }
         Slot slot = this.slots.get(index);
         if (slot.hasItem()) {
             ItemStack stack = slot.getItem();
             result = stack.copy();
             if (index == TileOpenHearthFurnace.OUTPUT_SLOT) {
                 if (!this.moveItemStackTo(stack, 3, this.slots.size(), true)) {
                     return ItemStack.EMPTY;
                 }
                 slot.onQuickCraft(stack, result);
                 traincraft.advancement.TCAdvancements.fire(player, result);
             } else if (index < 3) {
                 if (!this.moveItemStackTo(stack, 3, this.slots.size(), true)) {
                     return ItemStack.EMPTY;
                 }
             } else {
                 if (stack.getBurnTime(null) > 0) {
                     if (!this.moveItemStackTo(stack, 1, 2, false)
                             && !this.moveItemStackTo(stack, 0, 1, false)) {
                         return ItemStack.EMPTY;
                     }
                 } else if (!this.moveItemStackTo(stack, 0, 1, false)) {
                     return ItemStack.EMPTY;
                 }
             }
             if (stack.isEmpty()) {
                 slot.set(ItemStack.EMPTY);
             } else {
                 slot.setChanged();
             }
         }
         return result;
     }

    @Override
    public boolean stillValid(Player player) {
        return tile != null && tile.getLevel() != null && tile.getLevel().getBlockEntity(tile.getBlockPos()) == tile
            && player.distanceToSqr(tile.getBlockPos().getX() + 0.5, tile.getBlockPos().getY() + 0.5, tile.getBlockPos().getZ() + 0.5) <= 64.0;
    }

     private static class OutputSlot extends SlotItemHandler {
         public OutputSlot(net.neoforged.neoforge.items.IItemHandler handler, int index, int x, int y) {
             super(handler, index, x, y);
         }

         @Override
         public boolean mayPlace(ItemStack stack) {
             return false;
         }
        @Override
        public void onTake(Player player, ItemStack stack) {
            traincraft.advancement.TCAdvancements.fire(player, stack);
            super.onTake(player, stack);
        }
    }
}
