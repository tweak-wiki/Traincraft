/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.tile;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/** Provides the ATO braking target to MTC trains in the scan box. */
public class TileATOTransmitterStopPoint extends MtcTile {

    private boolean activated = false;
    private double stopX = 0;
    private double stopY = 0;
    private double stopZ = 0;

    public TileATOTransmitterStopPoint(BlockPos pos, BlockState state) {
        super(TCTiles.ATO_STOP_TRANSMITTER.get(), pos, state);
    }

    public boolean isActivated() {
        return this.activated;
    }

    public double getStopX() {
        return this.stopX;
    }

    public double getStopY() {
        return this.stopY;
    }

    public double getStopZ() {
        return this.stopZ;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state,
                                  TileATOTransmitterStopPoint tile) {
        if (!tile.activated || tile.stopX == 0) {
            return;
        }
        for (var loco : locosIn(level, pos)) {
            if (loco.getMtcStatus() == 1 || loco.getMtcStatus() == 2) {
                loco.setStopPoint(tile.stopX, tile.stopY, tile.stopZ);
            }
        }
    }

    @Override
    public boolean applyConfig(CompoundTag tag) {
        this.activated = tag.getBoolean("activated");
        this.stopX = tag.getDouble("stopX");
        this.stopY = tag.getDouble("stopY");
        this.stopZ = tag.getDouble("stopZ");
        sync();
        return true;
    }

    @Override
    protected void save(CompoundTag tag) {
        super.save(tag);
        tag.putBoolean("activated", this.activated);
        tag.putDouble("stopX", this.stopX);
        tag.putDouble("stopY", this.stopY);
        tag.putDouble("stopZ", this.stopZ);
    }

    @Override
    protected void load(CompoundTag tag) {
        super.load(tag);
        this.activated = tag.getBoolean("activated");
        this.stopX = tag.getDouble("stopX");
        this.stopY = tag.getDouble("stopY");
        this.stopZ = tag.getDouble("stopZ");
    }
}
