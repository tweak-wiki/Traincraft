/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.blocks.assemblytable;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

public class ContainerAssemblyTable extends AbstractContainerMenu {

    final TileAssemblyTable tile;
    private final IItemHandler handler;
    public final ContainerData data;
    public static final int DATA_TIER = 0;

    public ContainerAssemblyTable(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, null);
    }

    public ContainerAssemblyTable(int containerId, Inventory playerInventory, TileAssemblyTable tile) {
        super(traincraft.network.TCMenus.ASSEMBLY_TABLE.get(), containerId);
        this.tile = tile;
        this.handler = tile != null ? tile.getItemHandler() : new ItemStackHandler(TileAssemblyTable.INVENTORY_SIZE);
        this.data = createData(tile);
        addDataSlots(this.data);

        // Crafting slots (0-9)
        addSlot(new AssemblySlot(handler, 0, 25, 27));
        addSlot(new AssemblySlot(handler, 1, 79, 27));
        addSlot(new AssemblySlot(handler, 2, 115, 27));
        addSlot(new AssemblySlot(handler, 3, 145, 27));
        addSlot(new AssemblySlot(handler, 4, 25, 61));
        addSlot(new AssemblySlot(handler, 5, 79, 61));
        addSlot(new AssemblySlot(handler, 6, 115, 61));
        addSlot(new AssemblySlot(handler, 7, 43, 93));
        addSlot(new AssemblySlot(handler, 8, 79, 93));
        addSlot(new AssemblySlot(handler, 9, 145, 93));

        // Storage slots (10-17)
        for (int i = 0; i < 2; i++) {
            for (int j = 0; j < 4; j++) {
                addSlot(new net.neoforged.neoforge.items.SlotItemHandler(handler, 10 + (j + i * 4), 8 + j * 18, 128 + i * 18));
            }
        }

        // Output slots (18-25)
        for (int i = 0; i < 2; i++) {
            for (int j = 0; j < 4; j++) {
                addSlot(new AssemblyOutputSlot(handler, 18 + (j + i * 4), 92 + j * 18, 128 + i * 18,
                    tile != null ? tile::onItemCrafted : () -> {}));
            }
        }

        // Player inventory
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 9; j++) {
                addSlot(new Slot(playerInventory, j + i * 9 + 9, 8 + j * 18, 174 + i * 18));
            }
        }

        // Player hotbar
        for (int i = 0; i < 9; i++) {
            addSlot(new Slot(playerInventory, i, 8 + i * 18, 232));
        }
    }

    private static ContainerData createData(@Nullable TileAssemblyTable tile) {
        return new ContainerData() {
            private final int[] clientValues = new int[1];
            @Override public int get(int index) {
                if (tile == null) return clientValues[index];
                return index == DATA_TIER ? tile.getTier() : 0;
            }
            @Override public void set(int index, int value) { clientValues[index] = value; }
            @Override public int getCount() { return 1; }
        };
    }

     public ItemStack quickMoveStack(Player player, int index) {
         ItemStack result = ItemStack.EMPTY;
         if (index < 0 || index >= this.slots.size()) {
             return ItemStack.EMPTY;
         }
         Slot slot = this.slots.get(index);
         if (slot.hasItem()) {
            ItemStack stack = slot.getItem();
            result = stack.copy();
            if (index >= 18 && index <= 25) {
                int before = stack.getCount();
                if (!this.moveItemStackTo(stack, 26, this.slots.size(), true)) {
                    return ItemStack.EMPTY;
                }
                slot.onQuickCraft(stack, result);
                if (stack.getCount() < before) {
                    // Any successful transfer (even partial) consumes one
                    // recipe, matching take semantics; return before the
                    // trailing cleanup wipes the repopulated preview.
                    slot.onTake(player, result);
                    return result;
                }
             } else if (index < 18) {
                 if (!this.moveItemStackTo(stack, 26, this.slots.size(), false)) {
                     return ItemStack.EMPTY;
                 }
             } else {
                 if (!this.moveItemStackTo(stack, 0, 18, false)) {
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
}
