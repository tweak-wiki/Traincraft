/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.tile;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.Nullable;
import traincraft.api.AbstractRollingStock;

/**
 * Shared MTC tile plumbing: the 2x2x2 scan box, MTC-capable loco lookup,
 * GUI config writes, and client sync. MTC tiles hold no inventory.
 */
public abstract class MtcTile extends BaseTile {

    protected MtcTile(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    /** Upstream render bounding box: (x,y,z) to (x+2,y+2,z+2). */
    public static AABB scanBox(BlockPos pos) {
        return new AABB(pos.getX(), pos.getY(), pos.getZ(),
                pos.getX() + 2, pos.getY() + 2, pos.getZ() + 2);
    }

    /**
     * MTC-capable stock in the scan box. Writer tiles exclude override-pressed
     * trains (they must not be commanded); read-only grabbers include them so a
     * train under override still reports presence/redstone truthfully.
     */
    public static List<AbstractRollingStock<?>> locosIn(Level level, BlockPos pos) {
        return locosIn(level, pos, false);
    }

    /** As {@link #locosIn(Level, BlockPos)}; includeOverride=true keeps override-pressed trains. */
    public static List<AbstractRollingStock<?>> locosIn(Level level, BlockPos pos, boolean includeOverride) {
        List<AbstractRollingStock<?>> out = new ArrayList<>();
        for (AbstractRollingStock stock
                : level.getEntitiesOfClass(AbstractRollingStock.class, scanBox(pos))) {
            if (stock.isMtcCapable() && (includeOverride || !stock.isMtcOverride())) {
                out.add(stock);
            }
        }
        return out;
    }

    /** Apply a GUI config write (already range-checked). Returns false when rejected. */
    public abstract boolean applyConfig(CompoundTag tag);

    protected void sync() {
        setChanged();
        if (this.level != null && !this.level.isClientSide) {
            this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(),
                    this.getBlockState(), 3);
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
    public ItemStack getItem(int slot) {
        return ItemStack.EMPTY;
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        return ItemStack.EMPTY;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        return ItemStack.EMPTY;
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
    }

    @Override
    public boolean stillValid(Player player) {
        return false;
    }

    @Override
    public void clearContent() {
    }
}
