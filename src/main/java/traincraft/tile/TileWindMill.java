/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.tile;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;

public class TileWindMill extends BlockEntity {

    private final ModifiableEnergyStorage energyStorage = new ModifiableEnergyStorage(240, 80, 80, 0);

    /** Global wind, rolled once: the 1.7.10 updater only ran client-side, so the server value never changed. */
    private static final int WIND_STRENGTH = 10 + new java.util.Random().nextInt(10);

     private int updateTicks = 0;
     private int standsOpen = 1; // fail-closed until the first sky check runs

    public TileWindMill(BlockPos pos, BlockState state) {
        super(TCTiles.WIND_MILL.get(), pos, state);
    }

     public net.neoforged.neoforge.energy.EnergyStorage getEnergyStorage() {
         return energyStorage;
     }

     public static void serverTick(Level level, BlockPos pos, BlockState state, TileWindMill entity) {
         entity.updateTicks++;
         if (entity.updateTicks == 1 || entity.updateTicks % 120 == 0) {
             entity.standsOpen = 0;
             int radius = traincraft.config.TCConfig.WINDMILL_CHECK_RADIUS.get();
             net.minecraft.core.BlockPos.MutableBlockPos cursor = new net.minecraft.core.BlockPos.MutableBlockPos();
             if (radius >= 0) {
                 outer:
                 for (int x = -radius; x <= radius; x++) {
                     for (int z = -radius; z <= radius; z++) {
                         cursor.set(pos.getX() + x, pos.getY() + 1, pos.getZ() + z);
                         if (!level.canSeeSky(cursor)) {
                             entity.standsOpen = 1;
                             break outer;
                         }
                     }
                 }
             }
         }
         if (entity.standsOpen == 0 && entity.updateTicks % 4 == 0) {
             int produced = productionFor(WIND_STRENGTH, pos.getY());
             if (level.isThundering()) {
                 produced = Math.round(produced * 3.5f);
             } else if (level.isRaining()) {
                 produced = Math.round(produced * 2.2f);
             }
             if (entity.energyStorage.receiveEnergy(produced, false) > 0) {
                 entity.setChanged();
             }
         }
         if (entity.energyStorage.getEnergyStored() > 0) {
             for (Direction side : Direction.values()) {
                 var receiver = level.getCapability(Capabilities.EnergyStorage.BLOCK,
                         pos.relative(side), side.getOpposite());
                 if (receiver != null && receiver.canReceive()) {
                     int moved = receiver.receiveEnergy(
                             Math.min(entity.energyStorage.getEnergyStored(), 80), false);
                     entity.energyStorage.extractEnergy(moved, false);
                     if (moved > 0) {
                         entity.setChanged();
                     }
                     if (entity.energyStorage.getEnergyStored() <= 0) {
                         break;
                     }
                 }
             }
         }
     }

    /**
     * Upstream production formula: wind plus altitude term. Clamped at zero:
     * upstream worlds bottomed at y 0, but 1.21 depths would drive it negative.
     */
    public static int productionFor(int wind, int y) {
        return Math.max(0, wind + Math.round(y * 0.25f) * 10);
    }

    /** Sky gate state for tests: 0 = open, 1 = covered. */
    public int getStandsOpen() {
        return this.standsOpen;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("energy", energyStorage.getEnergyStored());
    }

     @Override
     protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
         super.loadAdditional(tag, registries);
         energyStorage.setEnergy(Math.clamp(tag.getInt("energy"), 0, 240));
     }
}
