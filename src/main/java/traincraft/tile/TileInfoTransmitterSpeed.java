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
        for (var loco : locosIn(level, pos)) {
            loco.setEnforceSpeedLimits(tile.enforceSpeedLimits);
            if (loco.getMtcStatus() == 0) {
                loco.setMtcStatus(1);
            }
            if (loco.getSpeedLimit() != tile.setSpeed && !loco.getPassengers().isEmpty()) {
                loco.mtcNotifySpeedChange();
            }
            loco.setSpeedLimit(tile.setSpeed);
            loco.setNextSpeedLimit(tile.nextSpeedLimit);
            loco.setSpeedChange(tile.changeX, tile.changeY, tile.changeZ);
        }
    }

    @Override
    public boolean applyConfig(CompoundTag tag) {
        this.activated = tag.getBoolean("activated");
        this.setSpeed = Math.max(0, tag.getInt("setSpeed"));
        this.nextSpeedLimit = Math.max(0, tag.getInt("nextSpeedLimit"));
        this.changeX = tag.getDouble("changeX");
        this.changeY = tag.getDouble("changeY");
        this.changeZ = tag.getDouble("changeZ");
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
        this.setSpeed = tag.getInt("setSpeed");
        this.nextSpeedLimit = tag.getInt("nextSpeedLimit");
        this.changeX = tag.getDouble("changeX");
        this.changeY = tag.getDouble("changeY");
        this.changeZ = tag.getDouble("changeZ");
        this.enforceSpeedLimits = tag.getBoolean("enforceSpeedLimits");
    }
}
