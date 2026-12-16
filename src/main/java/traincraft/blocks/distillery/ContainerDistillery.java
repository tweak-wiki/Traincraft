/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.blocks.distillery;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;
import traincraft.Traincraft;

public class ContainerDistillery extends AbstractContainerMenu {

    final TileDistillery tile;
    private final IItemHandler handler;
    public final ContainerData data;
    public static final int DATA_BURN = 0;
    public static final int DATA_MAX_BURN = 1;
    public static final int DATA_RECIPE_BURN = 2;
    public static final int DATA_MAX_RECIPE_BURN = 3;
    public static final int DATA_FLUID_AMOUNT = 4;
    public static final int DATA_FLUID_ID = 5;

    public ContainerDistillery(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, null);
    }

    public ContainerDistillery(int containerId, Inventory playerInventory, TileDistillery tile) {
        super(traincraft.network.TCMenus.DISTILLERY.get(), containerId);
        this.tile = tile;
        this.handler = tile != null ? tile.getItemHandler() : new ItemStackHandler(TileDistillery.INVENTORY_SIZE);
        this.data = createData(tile);
        addDataSlots(this.data);

        addSlot(new SlotItemHandlerRestricted(handler, TileDistillery.INPUT_SLOT, 56, 17));
        addSlot(new SlotItemHandlerRestricted(handler, TileDistillery.BURN_SLOT, 56, 53));
        addSlot(new SlotItemHandlerRestricted(handler, TileDistillery.OUTPUT_SLOT, 116, 60, true));
        addSlot(new SlotItemHandlerRestricted(handler, TileDistillery.CONTAINER_INPUT_SLOT, 123, 8));
        addSlot(new SlotItemHandlerRestricted(handler, TileDistillery.CONTAINER_OUTPUT_SLOT, 123, 33, true));

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(playerInventory, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(playerInventory, col, 8 + col * 18, 142));
        }
    }

    private static ContainerData createData(@Nullable TileDistillery tile) {
        return new ContainerData() {
            private final int[] clientValues = new int[6];
             @Override public int get(int index) {
                 if (tile == null) return index >= 0 && index < clientValues.length ? clientValues[index] : 0;
                return switch (index) {
                    case DATA_BURN -> tile.getBurnTime();
                    case DATA_MAX_BURN -> tile.getMaxBurnTime();
                    case DATA_RECIPE_BURN -> tile.getRecipeBurnTime();
                    case DATA_MAX_RECIPE_BURN -> tile.getMaxRecipeBurnTime();
                    case DATA_FLUID_AMOUNT -> tile.getFluidTank().getFluidAmount();
                    case DATA_FLUID_ID -> tile.getFluidTank().isEmpty() ? -1
                        : net.minecraft.core.registries.BuiltInRegistries.FLUID.getId(
                            tile.getFluidTank().getFluid().getFluid());
                    default -> 0;
                };
            }
             @Override public void set(int index, int value) { if (index >= 0 && index < clientValues.length) clientValues[index] = value; }
            @Override public int getCount() { return 6; }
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
             if (index < 5) {
                 if (!this.moveItemStackTo(stack, 5, this.slots.size(), true)) {
                     return ItemStack.EMPTY;
                 }
                 if (index == TileDistillery.OUTPUT_SLOT || index == TileDistillery.CONTAINER_OUTPUT_SLOT) {
                     slot.onQuickCraft(stack, result);
                 }
             } else {
                 boolean moved;
                 if (stack.getBurnTime(null) > 0) {
                     moved = this.moveItemStackTo(stack, TileDistillery.BURN_SLOT, TileDistillery.BURN_SLOT + 1, false);
                 } else if (stack.getItem() instanceof traincraft.items.ItemCanister
                         || net.neoforged.neoforge.fluids.FluidUtil.getFluidHandler(stack).isPresent()) {
                     moved = this.moveItemStackTo(stack, TileDistillery.CONTAINER_INPUT_SLOT, TileDistillery.CONTAINER_INPUT_SLOT + 1, false);
                 } else {
                     moved = this.moveItemStackTo(stack, TileDistillery.INPUT_SLOT, TileDistillery.INPUT_SLOT + 1, false);
                 }
                 if (!moved) {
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
