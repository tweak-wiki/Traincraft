/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.tile;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/** Injects speed limits into locos in the scan box (upstream lua as GUI fields). */
 public class TileInfoTransmitterSpeed extends MtcTile {

     private boolean activated = false;
     private int setSpeed = 0;
     private int nextSpeedLimit = 0;
     private double changeX = 0;
     private double changeY = 0;
     private double changeZ = 0;
     private boolean enforceSpeedLimits = false;
     private final java.util.Map<java.util.UUID, String> lastInjected = new java.util.HashMap<>();

    public TileInfoTransmitterSpeed(BlockPos pos, BlockState state) {
        super(TCTiles.MTC_TRANSMITTER_SPEED.get(), pos, state);
    }

    public boolean isActivated() {
        return this.activated;
    }

    public int getSetSpeed() {
        return this.setSpeed;
    }

    public int getNextSpeedLimit() {
        return this.nextSpeedLimit;
    }

    public double getChangeX() {
        return this.changeX;
    }

    public double getChangeY() {
        return this.changeY;
    }

    public double getChangeZ() {
        return this.changeZ;
    }

    public boolean enforcesSpeedLimits() {
        return this.enforceSpeedLimits;
    }

     public static void serverTick(Level level, BlockPos pos, BlockState state,
                                   TileInfoTransmitterSpeed tile) {
         if (!tile.activated) {
             return;
         }
         var locos = locosIn(level, pos);
         java.util.Set<java.util.UUID> seen = java.util.HashSet.newHashSet(locos.size() * 2 + 1);
         for (var loco : locos) {
             seen.add(loco.getUUID());
             String stamp = tile.setSpeed + "/" + tile.nextSpeedLimit + "/"
                     + tile.changeX + "/" + tile.changeY + "/" + tile.changeZ
                     + "/" + tile.enforceSpeedLimits;
             if (stamp.equals(tile.lastInjected.put(loco.getUUID(), stamp))) {
                 continue;
             }
             loco.setEnforceSpeedLimits(tile.enforceSpeedLimits);
             if (loco.getMtcStatus() == 0) {
                 loco.setMtcStatus(1);
             }
             if (!loco.getPassengers().isEmpty()) {
                 loco.mtcNotifySpeedChange();
             }
             loco.setSpeedLimit(tile.setSpeed);
             loco.setNextSpeedLimit(tile.nextSpeedLimit);
             if (tile.changeX != 0) {
                 loco.setSpeedChange(tile.changeX, tile.changeY, tile.changeZ);
             }
         }
         tile.lastInjected.keySet().retainAll(seen);
     }

     @Override
     public boolean applyConfig(CompoundTag tag) {
         if (!tag.contains("setSpeed", 3) || !tag.contains("nextSpeedLimit", 3)
                 || !tag.contains("changeX", 6) || !tag.contains("changeY", 6)
                 || !tag.contains("changeZ", 6)) {
             return false;
         }
         double cx = tag.getDouble("changeX");
         double cy = tag.getDouble("changeY");
         double cz = tag.getDouble("changeZ");
         if (!Double.isFinite(cx) || !Double.isFinite(cy) || !Double.isFinite(cz)) {
             return false;
         }
         this.activated = tag.getBoolean("activated");
         this.setSpeed = Math.max(0, tag.getInt("setSpeed"));
         this.nextSpeedLimit = Math.max(0, tag.getInt("nextSpeedLimit"));
         this.changeX = Math.max(-30_000_000, Math.min(30_000_000, cx));
         this.changeY = Math.max(-30_000_000, Math.min(30_000_000, cy));
         this.changeZ = Math.max(-30_000_000, Math.min(30_000_000, cz));
         this.enforceSpeedLimits = tag.getBoolean("enforceSpeedLimits");
         sync();
         return true;
     }

    @Override
    protected void save(CompoundTag tag) {
        super.save(tag);
        tag.putBoolean("activated", this.activated);
        tag.putInt("setSpeed", this.setSpeed);
        tag.putInt("nextSpeedLimit", this.nextSpeedLimit);
        tag.putDouble("changeX", this.changeX);
        tag.putDouble("changeY", this.changeY);
        tag.putDouble("changeZ", this.changeZ);
        tag.putBoolean("enforceSpeedLimits", this.enforceSpeedLimits);
    }

    @Override
     protected void load(CompoundTag tag) {
         super.load(tag);
         this.activated = tag.getBoolean("activated");
         this.setSpeed = Math.max(0, tag.getInt("setSpeed"));
         this.nextSpeedLimit = Math.max(0, tag.getInt("nextSpeedLimit"));
         this.changeX = finiteOrZero(tag.getDouble("changeX"));
         this.changeY = finiteOrZero(tag.getDouble("changeY"));
         this.changeZ = finiteOrZero(tag.getDouble("changeZ"));
         this.enforceSpeedLimits = tag.getBoolean("enforceSpeedLimits");
     }

     private static double finiteOrZero(double value) {
         return Double.isFinite(value) ? value : 0;
     }
}
