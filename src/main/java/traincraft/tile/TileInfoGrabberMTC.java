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
 * Read-only train sensor. Upstream only fed computers; un-gated it also
 * emits redstone while a train sits in the scan box (deviation).
 */
public class TileInfoGrabberMTC extends MtcTile {

    private boolean activated = false;
    private String trainLevel = "0";
    private String trainID = "";
    private String trainName = "";
    private String trainType = "";
    private boolean trainOverSensor = false;

    public TileInfoGrabberMTC(BlockPos pos, BlockState state) {
        super(TCTiles.MTC_RECEIVER.get(), pos, state);
    }

    public boolean isActivated() {
        return this.activated;
    }

    public String getTrainLevel() {
        return this.trainLevel;
    }

    public String getTrainID() {
        return this.trainID;
    }

    public String getTrainName() {
        return this.trainName;
    }

    public String getTrainType() {
        return this.trainType;
    }

    public boolean isTrainOverSensor() {
        return this.trainOverSensor;
    }

     public static void serverTick(Level level, BlockPos pos, BlockState state,
                                   TileInfoGrabberMTC tile) {
         if (!tile.activated) {
             tile.clearTrainData();
             tile.setOverSensor(level, pos, state, false);
             return;
         }
         var locos = locosIn(level, pos);
         if (locos.isEmpty()) {
             tile.clearTrainData();
             tile.setOverSensor(level, pos, state, false);
             return;
         }
         var loco = locos.get(0);
         tile.trainLevel = loco.getTrainLevel();
         tile.trainID = loco.getTrainID().isEmpty() ? loco.getUUID().toString() : loco.getTrainID();
         tile.trainName = loco.getDisplayName().getString();
         var typeKey = net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(loco.getType());
         tile.trainType = typeKey == null ? "" : typeKey.getPath();
         tile.setOverSensor(level, pos, state, true);
     }

     private void clearTrainData() {
         this.trainLevel = "0";
         this.trainID = "";
         this.trainName = "";
         this.trainType = "";
     }

     private void setOverSensor(Level level, BlockPos pos, BlockState state, boolean over) {
         boolean transitioned = this.trainOverSensor != over;
         if (transitioned) {
             this.trainOverSensor = over;
             setChanged();
             level.updateNeighborsAt(pos, state.getBlock());
         }
         if (over || transitioned) {
             level.sendBlockUpdated(pos, state, state, 3);
         }
     }

    @Override
    public boolean applyConfig(CompoundTag tag) {
        this.activated = tag.getBoolean("activated");
        sync();
        return true;
    }

    @Override
    protected void save(CompoundTag tag) {
        super.save(tag);
        tag.putBoolean("activated", this.activated);
        tag.putString("trainLevel", this.trainLevel);
        tag.putString("trainID", this.trainID);
        tag.putString("trainName", this.trainName);
        tag.putString("trainType", this.trainType);
        tag.putBoolean("trainOverSensor", this.trainOverSensor);
    }

    @Override
    protected void load(CompoundTag tag) {
        super.load(tag);
        this.activated = tag.getBoolean("activated");
        if (tag.contains("trainLevel", 8)) this.trainLevel = tag.getString("trainLevel");
        if (tag.contains("trainID", 8)) this.trainID = tag.getString("trainID");
        if (tag.contains("trainName", 8)) this.trainName = tag.getString("trainName");
        if (tag.contains("trainType", 8)) this.trainType = tag.getString("trainType");
        this.trainOverSensor = tag.getBoolean("trainOverSensor");
    }
}
