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
 * Read-only destination sensor. Like its MTC sibling it emits redstone
 * while a train sits in the scan box (deviation from lua-only upstream).
 */
public class TileInfoGrabberDestination extends MtcTile {

    private boolean activated = false;
    private String trainDestination = "";
    private boolean trainThere = false;

    public TileInfoGrabberDestination(BlockPos pos, BlockState state) {
        super(TCTiles.MTC_DESTINATION.get(), pos, state);
    }

    public boolean isActivated() {
        return this.activated;
    }

    public String getTrainDestination() {
        return this.trainDestination;
    }

    public boolean isTrainThere() {
        return this.trainThere;
    }

     public static void serverTick(Level level, BlockPos pos, BlockState state,
                                   TileInfoGrabberDestination tile) {
         if (!tile.activated) {
             tile.trainDestination = "";
             tile.setThere(level, pos, state, false);
             return;
         }
         var locos = locosIn(level, pos, true);
         if (locos.isEmpty()) {
             tile.trainDestination = "";
             tile.setThere(level, pos, state, false);
             return;
         }
         var dest = locos.get(0).getDestination();
         String next = dest == null ? "" : dest;
         boolean destChanged = !next.equals(tile.trainDestination);
         tile.trainDestination = next;
         tile.setThere(level, pos, state, true, destChanged);
     }

     private void setThere(Level level, BlockPos pos, BlockState state, boolean there) {
         setThere(level, pos, state, there, false);
     }

     private void setThere(Level level, BlockPos pos, BlockState state, boolean there, boolean destChanged) {
         boolean transitioned = this.trainThere != there;
         this.trainThere = there;
         if (!transitioned && !destChanged) {
             return;
         }
         setChanged();
         if (transitioned) {
             level.updateNeighborsAt(pos, state.getBlock());
         }
         level.sendBlockUpdated(pos, state, state, 2);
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
        tag.putString("trainDestination", this.trainDestination);
        tag.putBoolean("trainThere", this.trainThere);
    }

    @Override
    protected void load(CompoundTag tag) {
        super.load(tag);
        this.activated = tag.getBoolean("activated");
        if (tag.contains("trainDestination", 8)) {
            this.trainDestination = tag.getString("trainDestination");
        }
        this.trainThere = tag.getBoolean("trainThere");
    }
}
