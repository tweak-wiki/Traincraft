/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.tile;

import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import traincraft.api.AbstractRollingStock;

/**
 * Shared state for energy/holding/station tracks: charge, timers, and the
 * held cart. Stateless tracks (detectors, boarding, speed, coupler, snowy)
 * never create this tile.
 */
public class TileSpecialTrack extends MtcTile {

    private int energy = 0;
    private int ticks = 0;
    private UUID lockedCart = null;
    private double lockedSpeedX = 0;
    private double lockedSpeedZ = 0;

    public TileSpecialTrack(BlockPos pos, BlockState state) {
        // Type resolved per block; the registry holds one tile type for all.
        super(TCTiles.SPECIAL_TRACK.get(), pos, state);
    }

    public int getEnergy() {
        return this.energy;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state,
                                  TileSpecialTrack tile) {
        if (!(state.getBlock() instanceof traincraft.blocks.rail.BlockSpecialTrack track)) {
            return;
        }
        tile.ticks++;
        switch (track.kind()) {
            case ENERGY -> tickEnergy(level, pos, tile);
            case HOLDING -> tickHolding(level, pos, state, tile);
            case STATION -> tickStation(level, pos, state, tile);
            default -> {
            }
        }
    }

    private static AbstractRollingStock<?> cartAt(Level level, BlockPos pos) {
        var box = new AABB(pos).inflate(0.5, 1.0, 0.5);
        for (AbstractRollingStock stock
                : level.getEntitiesOfClass(AbstractRollingStock.class, box)) {
            return stock;
        }
        return null;
    }

    private static void tickEnergy(Level level, BlockPos pos, TileSpecialTrack tile) {
        if (traincraft.config.TCConfig.ENERGYTRACK_USES_RF.get()) {
            if (tile.ticks % 10 == 0 && tile.energy < 2000) {
                // Pull from the energy network below or adjacent.
                for (var direction : net.minecraft.core.Direction.values()) {
                    var storage = level.getCapability(
                            net.neoforged.neoforge.capabilities.Capabilities.EnergyStorage.BLOCK,
                            pos.relative(direction), direction.getOpposite());
                    if (storage != null && storage.canExtract()) {
                        int pulled = storage.extractEnergy(
                                Math.min(100, 2000 - tile.energy), false);
                        if (pulled > 0) {
                            tile.energy += pulled;
                            tile.setChanged();
                            break;
                        }
                    }
                }
            }
        } else if (level.getBestNeighborSignal(pos) > 0 && tile.ticks % 2 == 0
                && tile.energy < 2000) {
            tile.energy++;
            tile.setChanged();
        }
        if (tile.energy <= 0) return;
        var cart = cartAt(level, pos);
        if (cart instanceof traincraft.api.LocomotiveElectric<?> electric && tile.energy > 0) {
            var storage = electric.getEnergyStorage();
            int moved = storage.receiveEnergy((int) (tile.energy * 0.05), false);
            if (moved > 0) {
                tile.energy -= moved;
                tile.setChanged();
            }
        }
    }

    private static void tickHolding(Level level, BlockPos pos, BlockState state,
                                    TileSpecialTrack tile) {
        var cart = cartAt(level, pos);
        if (cart == null) {
            tile.lockedCart = null;
            return;
        }
        boolean powered = level.getBestNeighborSignal(pos) > 0;
        if (!powered) {
            if (tile.lockedCart == null) {
                tile.lockedCart = cart.getUUID();
                tile.lockedSpeedX = cart.getDeltaMovement().x;
                tile.lockedSpeedZ = cart.getDeltaMovement().z;
                tile.setChanged();
            }
            if (cart.getUUID().equals(tile.lockedCart)) {
                var motion = cart.getDeltaMovement();
                cart.setDeltaMovement(0, motion.y, 0);
            }
        } else if (cart.getUUID().equals(tile.lockedCart)) {
            var motion = cart.getDeltaMovement();
            cart.setDeltaMovement(tile.lockedSpeedX, motion.y, tile.lockedSpeedZ);
            tile.lockedCart = null;
            tile.setChanged();
        }
    }

    private static final int[][] STATION_MODES = {{300, 100}, {600, 300}, {1200, 600}, {6000, 600}};

    private static void tickStation(Level level, BlockPos pos, BlockState state,
                                    TileSpecialTrack tile) {
        var cart = cartAt(level, pos);
        if (cart == null) {
            tile.lockedCart = null;
            return;
        }
        int mode = state.getValue(traincraft.blocks.rail.BlockSpecialTrack.MODE) % 4;
        int period = STATION_MODES[mode][0];
        int window = STATION_MODES[mode][1];
        boolean release = tile.ticks % period < window;
        if (release) {
            if (cart.getUUID().equals(tile.lockedCart)) {
                var shape = state.getValue(net.minecraft.world.level.block.state.properties
                        .BlockStateProperties.RAIL_SHAPE);
                cart.setDeltaMovement(boost(shape, cart.getDeltaMovement(),
                        tile.lockedSpeedX, tile.lockedSpeedZ));
                tile.lockedCart = null;
                tile.setChanged();
            }
        } else {
            if (tile.lockedCart == null) {
                tile.lockedCart = cart.getUUID();
                tile.lockedSpeedX = cart.getDeltaMovement().x;
                tile.lockedSpeedZ = cart.getDeltaMovement().z;
                tile.setChanged();
            }
            if (cart.getUUID().equals(tile.lockedCart)) {
                var motion = cart.getDeltaMovement();
                cart.setDeltaMovement(0, motion.y, 0);
                cart.setPos(Math.floor(cart.getX()) + 0.5, cart.getY(), Math.floor(cart.getZ()) + 0.5);
            }
        }
    }

    private static net.minecraft.world.phys.Vec3 boost(
            net.minecraft.world.level.block.state.properties.RailShape shape,
            net.minecraft.world.phys.Vec3 motion, double savedX, double savedZ) {
        double dx = 0;
        double dz = 0;
        switch (shape) {
            case NORTH_SOUTH, ASCENDING_NORTH, ASCENDING_SOUTH ->
                dz = savedZ != 0 ? Math.signum(savedZ) : Math.signum(motion.z);
            case EAST_WEST, ASCENDING_EAST, ASCENDING_WEST ->
                dx = savedX != 0 ? Math.signum(savedX) : Math.signum(motion.x);
            default -> {
                if (Math.abs(motion.x) >= Math.abs(motion.z)) {
                    dx = Math.signum(motion.x);
                } else {
                    dz = Math.signum(motion.z);
                }
            }
        }
        if (dx == 0 && dz == 0) {
            dz = 1;
        }
        double speed = Math.max(motion.horizontalDistance(), 0.4);
        return new net.minecraft.world.phys.Vec3(dx * speed, motion.y, dz * speed);
    }

    @Override
    public boolean applyConfig(CompoundTag tag) {
        return false;
    }

    @Override
    protected void save(CompoundTag tag) {
        super.save(tag);
        tag.putInt("energy", this.energy);
        tag.putInt("ticks", this.ticks);
        if (this.lockedCart != null) {
            tag.putUUID("lockedCart", this.lockedCart);
            tag.putDouble("lockedSpeedX", this.lockedSpeedX);
            tag.putDouble("lockedSpeedZ", this.lockedSpeedZ);
        }
    }

    @Override
    protected void load(CompoundTag tag) {
        super.load(tag);
        this.energy = Math.max(0, Math.min(2000, tag.getInt("energy")));
        this.ticks = tag.getInt("ticks");
        if (tag.hasUUID("lockedCart")) {
            this.lockedCart = tag.getUUID("lockedCart");
            this.lockedSpeedX = tag.getDouble("lockedSpeedX");
            this.lockedSpeedZ = tag.getDouble("lockedSpeedZ");
        }
    }
}
