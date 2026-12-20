/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.tile;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
 import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.Nullable;
import traincraft.api.AbstractRollingStock;
import traincraft.blocks.signal.BlockSignal;
import traincraft.tile.TCTiles;

public class TileSignal extends BaseTile {
    
    /** Aspect: 0 = red (brake), 1 = green (restore). Mirrors POWERED. */
    private int state = 0;
    /** Per-cart pre-brake velocity snapshot {x,z} by cart UUID; persisted so a held cart survives reload. */
    private final java.util.Map<java.util.UUID, double[]> snapshots = new java.util.HashMap<>();

    public TileSignal(BlockPos pos, BlockState state) {
        super(TCTiles.SIGNAL.get(), pos, state);
         this.state = state.getValue(BlockSignal.POWERED) ? 1 : 0;
     }
     public void setAspect(int state) {
         int aspect = state == 0 ? 0 : 1;
         if (aspect == this.state) {
             return;
         }
         this.state = aspect;
         setChanged();
     }

    public int getAspect() {
        return this.state;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, TileSignal tile) {
        if (level.isClientSide) {
            return;
        }
        // Staggered area scan (spec: perf budgets): each signal scans every
        // 10th tick (offset by position), with the brake factor compounded
        // (0.85^10) so per-second braking matches the upstream per-tick scan.
        if ((level.getGameTime() + pos.asLong()) % 10 != 0) {
            return;
        }
        // Per-cart velocity snapshots: each held cart restores its own speed on green.
        java.util.Set<java.util.UUID> seen = new java.util.HashSet<>();
        for (AbstractRollingStock<?> cart : level.getEntitiesOfClass(AbstractRollingStock.class,
                brakeBox(pos, state))) {
            seen.add(cart.getUUID());
            if (tile.state == 0) {
                tile.snapshots.putIfAbsent(cart.getUUID(),
                        new double[] {cart.getDeltaMovement().x, cart.getDeltaMovement().z});
                cart.setDeltaMovement(cart.getDeltaMovement().multiply(0.1969D, 1.0D, 0.1969D));
            } else {
                double[] snap = tile.snapshots.remove(cart.getUUID());
                if (snap != null) {
                    cart.setDeltaMovement(snap[0], cart.getDeltaMovement().y, snap[1]);
                }
            }
        }
        // Drop snapshots for carts no longer in the box (departed/despawned while held).
        if (tile.snapshots.keySet().removeIf(id -> !seen.contains(id))) {
            tile.setChanged();
        }
    }

    /** Upstream facing-dependent brake box (rot 2/3/4/5 = N/S/W/E), expanded by 1. */
    static AABB brakeBox(BlockPos pos, BlockState state) {
        int x = pos.getX();
        int y = pos.getY();
        int z = pos.getZ();
        int x1 = 1;
        int x3 = 1;
        int x4 = 1;
        int x5 = 1;
        switch (state.getValue(BlockSignal.FACING)) {
            case NORTH -> { x4 = -1; x5 = -9; }
            case SOUTH -> { x3 = 9; x4 = -1; }
            case WEST -> { x4 = -9; x5 = -1; }
            case EAST -> { x1 = 9; x5 = -1; }
            default -> { }
        }
        return new AABB(x + x4, y, z + x5, x + x1, y + 1, z + x3).inflate(1.0D);
    }
    
    @Override
    protected void save(net.minecraft.nbt.CompoundTag tag) {
        super.save(tag);
        tag.putInt("state", this.state);
        net.minecraft.nbt.CompoundTag snaps = new net.minecraft.nbt.CompoundTag();
        this.snapshots.forEach((id, v) -> {
            net.minecraft.nbt.CompoundTag entry = new net.minecraft.nbt.CompoundTag();
            entry.putDouble("x", v[0]);
            entry.putDouble("z", v[1]);
            snaps.put(id.toString(), entry);
        });
        tag.put("snapshots", snaps);
    }

    @Override
    protected void load(net.minecraft.nbt.CompoundTag tag) {
        super.load(tag);
        this.state = tag.contains("state") ? tag.getInt("state") : 0;
        this.snapshots.clear();
        if (tag.contains("snapshots", 10)) {
            net.minecraft.nbt.CompoundTag snaps = tag.getCompound("snapshots");
            for (String key : snaps.getAllKeys()) {
                try {
                    var entry = snaps.getCompound(key);
                    double x = entry.getDouble("x"), z = entry.getDouble("z");
                    if (Double.isFinite(x) && Double.isFinite(z)) {
                        this.snapshots.put(java.util.UUID.fromString(key), new double[] {x, z});
                    }
                } catch (IllegalArgumentException ignored) {
                    // Malformed snapshot key: skip that entry.
                }
            }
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
