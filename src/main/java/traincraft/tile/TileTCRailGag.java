/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.tile;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.state.BlockState;

/** tcRail filler cell: points at its master and mirrors its type. */
public class TileTCRailGag extends MtcTile {

    private BlockPos origin = BlockPos.ZERO;
    private String type = traincraft.blocks.rail.TrackType.SMALL_STRAIGHT.label();

    public TileTCRailGag(BlockPos pos, BlockState state) {
        super(TCTiles.TC_RAIL_GAG.get(), pos, state);
    }

    public BlockPos origin() {
        return this.origin;
    }

    public void setOrigin(BlockPos origin, String type) {
        this.origin = origin.immutable();
        this.type = type;
        setChanged();
    }

    public String railType() {
        return this.type;
    }
    @Override
    public boolean applyConfig(CompoundTag tag) {
        return false;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putLong("origin", this.origin.asLong());
        tag.putString("tcType", this.type);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.origin = BlockPos.of(tag.getLong("origin"));
        this.type = tag.getString("tcType");
    }
}
