/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.tile;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Injects trains into MTC territory. Upstream {@code stationName} had no
 * consumers and is cut; the rest ports as GUI fields.
 */
public class TileInfoTransmitterMTC extends MtcTile {

    private int mtcInfo = 0;
    private int mtcType = 1;
    private boolean activated = false;
    private String serverUUID = "";
    private String signalBlock = "";
    private boolean enforceSpeedLimits = false;

    public TileInfoTransmitterMTC(BlockPos pos, BlockState state) {
        super(TCTiles.MTC_TRANSMITTER_MTC.get(), pos, state);
    }

    public int getMtcInfo() {
        return this.mtcInfo;
    }

    public int getMtcType() {
        return this.mtcType;
    }

    public boolean isActivated() {
        return this.activated;
    }

    public String getServerUUID() {
        return this.serverUUID;
    }

    public String getSignalBlock() {
        return this.signalBlock;
    }

    public boolean enforcesSpeedLimits() {
        return this.enforceSpeedLimits;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state,
                                  TileInfoTransmitterMTC tile) {
        if (!tile.activated) {
            return;
        }
         for (var loco : locosIn(level, pos)) {
             loco.setMtcStatus(tile.mtcInfo);
             loco.setSignalBlock(tile.signalBlock);
             loco.setMtcType(tile.mtcType);
             loco.setEnforceSpeedLimits(tile.enforceSpeedLimits);
             if ("end".equals(tile.serverUUID)) {
                 loco.disconnectMtc();
             } else if (tile.mtcType == 2 && !tile.serverUUID.isEmpty()
                     && !tile.serverUUID.equals(loco.getServerUUID())) {
                 loco.attemptConnection(tile.serverUUID);
             }
         }
     }

     @Override
     public boolean applyConfig(CompoundTag tag) {
         this.mtcInfo = Math.max(0, Math.min(2, tag.getInt("mtcInfo")));
         this.mtcType = tag.getInt("mtcType") == 2 ? 2 : 1;
         this.activated = tag.getBoolean("activated");
         if (tag.contains("serverUUID", 8)) {
             this.serverUUID = cap(tag.getString("serverUUID"), 64);
         }
         if (tag.contains("signalBlock", 8)) {
             this.signalBlock = cap(tag.getString("signalBlock"), 64);
         }
         this.enforceSpeedLimits = tag.getBoolean("enforceSpeedLimits");
         sync();
         return true;
     }

     private static String cap(String value, int max) {
         return value.length() <= max ? value : value.substring(0, max);
     }
    @Override
    protected void save(CompoundTag tag) {
        super.save(tag);
        tag.putInt("mtcInfo", this.mtcInfo);
        tag.putInt("mtcType", this.mtcType);
        tag.putBoolean("activated", this.activated);
        tag.putString("serverUUID", this.serverUUID);
        tag.putString("signalBlock", this.signalBlock);
        tag.putBoolean("enforceSpeedLimits", this.enforceSpeedLimits);
    }

    @Override
     protected void load(CompoundTag tag) {
         super.load(tag);
         this.mtcInfo = Math.max(0, Math.min(2, tag.getInt("mtcInfo")));
         this.mtcType = tag.getInt("mtcType") == 2 ? 2 : 1;
         this.activated = tag.getBoolean("activated");
         if (tag.contains("serverUUID", 8)) this.serverUUID = cap(tag.getString("serverUUID"), 64);
         if (tag.contains("signalBlock", 8)) this.signalBlock = cap(tag.getString("signalBlock"), 64);
         this.enforceSpeedLimits = tag.getBoolean("enforceSpeedLimits");
     }
}
