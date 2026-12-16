/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.tile;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/** Colored signal lamp. Upstream emits no light; the color tints the model. */
public class TileLantern extends BaseTile {

     private int color = 0xFFFFFF;

     public TileLantern(BlockPos pos, BlockState state) {
         super(TCTiles.LANTERN.get(), pos, state);
         this.color = pos.hashCode() & 0xFFFFFF;
     }

     public int getColor() {
         return this.color & 0xFFFFFF;
     }

     public String getColorHex() {
         return String.format("#%06X", 0xFFFFFF & this.color);
     }

     public void setColor(int color) {
         int masked = color & 0xFFFFFF;
         if (masked == this.color) {
             return;
         }
         this.color = masked;
         setChanged();
         if (this.level != null && !this.level.isClientSide) {
             this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), 3);
         }
     }

     @Override
     protected void save(net.minecraft.nbt.CompoundTag tag) {
        super.save(tag);
        tag.putInt("color", this.color);
    }

    @Override
     protected void load(net.minecraft.nbt.CompoundTag tag) {
         super.load(tag);
         if (tag.contains("color")) {
             this.color = tag.getInt("color") & 0xFFFFFF;
         }
     }

    @Nullable
    @Override
    protected AbstractContainerMenu createMenu(int windowId, Inventory playerInventory) {
        return null;
    }

    @Override
    public int getContainerSize() {
        return 0;
    }

    @Override
    public boolean isEmpty() {
        return true;
    }

    @Override
    public net.minecraft.world.item.ItemStack getItem(int slot) {
        return net.minecraft.world.item.ItemStack.EMPTY;
    }

    @Override
    public net.minecraft.world.item.ItemStack removeItem(int slot, int amount) {
        return net.minecraft.world.item.ItemStack.EMPTY;
    }

    @Override
    public net.minecraft.world.item.ItemStack removeItemNoUpdate(int slot) {
        return net.minecraft.world.item.ItemStack.EMPTY;
    }

    @Override
    public void setItem(int slot, net.minecraft.world.item.ItemStack stack) {
    }

    @Override
    public boolean stillValid(net.minecraft.world.entity.player.Player player) {
        return false;
    }

    @Override
    public void clearContent() {
    }
}
