/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.blocks.rail;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import net.minecraft.world.phys.Vec3;
import traincraft.curves.CurveData;

import java.util.UUID;

/**
 * Block entity attached to every {@link BlockTCCurvedRail}. Stores the curve definition the
 * block belongs to plus the {@code [tStart, tEnd]} range of the curve that runs through this
 * block. A single curve produces many such tiles, all sharing the same {@code curveId} and
 * {@code curve} but each holding a different t-range.
 */
public class TileTCCurvedRail extends BlockEntity {

    @Nullable
    private CurveData curve;
    private double tStart = 0.0;
    private double tEnd = 1.0;
    @Nullable
    private UUID curveId;
    private double @Nullable [] stripCache = null;
    /** Curve NBT that failed to parse (partial/corrupt); kept verbatim so saves preserve it and incremental edits can complete it. */
    @Nullable
    private CompoundTag rawCurve;

    public TileTCCurvedRail(BlockPos pos, BlockState state) {
        super(traincraft.tile.TCTiles.CURVED_RAIL.get(), pos, state);
    }

    public void setCurve(CurveData curve, double tStart, double tEnd, UUID curveId) {
        this.curve = curve;
        this.tStart = tStart;
        this.tEnd = tEnd;
        this.curveId = curveId;
        this.stripCache = null;
        this.rawCurve = null;
        setChanged();
    }

    /**
     * Flattened strip points (7 x xyz) across this block's t-range for the renderer.
     * Computed once per curve assignment; the renderer reads it with zero allocation.
     */
    public double[] stripPoints() {
        if (stripCache == null) {
            double[] pts = new double[21];
            if (curve != null) {
                for (int i = 0; i <= 6; i++) {
                    double t = tStart + (tEnd - tStart) * i / 6.0;
                    Vec3 p = curve.evaluate(t);
                    pts[i * 3] = p.x;
                    pts[i * 3 + 1] = p.y;
                    pts[i * 3 + 2] = p.z;
                }
            }
            stripCache = pts;
        }
        return stripCache;
    }

    @Nullable
    public CurveData getCurve() {
        return curve;
    }

    public double getTStart() {
        return tStart;
    }

    public double getTEnd() {
        return tEnd;
    }

    @Nullable
    public UUID getCurveId() {
        return curveId;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (curve != null) {
            tag.put("curve", curve.toNbt());
            tag.putDouble("t_start", tStart);
            tag.putDouble("t_end", tEnd);
            if (curveId != null) tag.putUUID("curve_id", curveId);
        } else if (rawCurve != null) {
            tag.put("curve", rawCurve.copy());
        }
    }

     @Override
     protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
         super.loadAdditional(tag, registries);
         this.stripCache = null;
        if (tag.contains("curve", 10)) {
            try {
                this.curve = CurveData.fromNbt(tag.getCompound("curve"));
                this.rawCurve = null;
            } catch (IllegalArgumentException e) {
                // Partial/corrupt curve data (e.g. built incrementally via /data): stay inert instead of throwing through chunk/BE load.
                this.curve = null;
                this.rawCurve = tag.getCompound("curve");
            }
            this.tStart = tag.getDouble("t_start");
            this.tEnd = tag.getDouble("t_end");
            this.curveId = tag.hasUUID("curve_id") ? tag.getUUID("curve_id") : null;
         } else {
             this.curve = null;
             this.curveId = null;
             this.tStart = 0.0;
             this.tEnd = 0.0;
         }
     }

     @Nullable
     @Override
     public net.minecraft.network.protocol.Packet<net.minecraft.network.protocol.game.ClientGamePacketListener> getUpdatePacket() {
         return net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket.create(this);
     }
 }
