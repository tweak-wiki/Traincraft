/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.tile;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class TileWaterWheel extends BlockEntity {

    private final ModifiableEnergyStorage energyStorage = new ModifiableEnergyStorage(80, 80, 80, 0);

    private static final net.minecraft.core.Direction[] DIRECTIONS = net.minecraft.core.Direction.values();
    private final net.minecraft.core.BlockPos.MutableBlockPos cursor = new net.minecraft.core.BlockPos.MutableBlockPos();
    private boolean hasWater = false;

    public TileWaterWheel(BlockPos pos, BlockState state) {
        super(TCTiles.WATER_WHEEL.get(), pos, state);
    }

     public net.neoforged.neoforge.energy.EnergyStorage getEnergyStorage() {
         return energyStorage;
     }

    public static void serverTick(Level level, BlockPos pos, BlockState state, TileWaterWheel entity) {
        // Upstream: flowing (non-source), non-lava liquid on any of the 6 sides.
        boolean flowing = false;
        for (net.minecraft.core.Direction dir : DIRECTIONS) {
            entity.cursor.set(pos.getX(), pos.getY(), pos.getZ()).move(dir);
            var fluid = level.getFluidState(entity.cursor);
            if (!fluid.isEmpty() && !fluid.isSource()
                    && !fluid.is(net.minecraft.tags.FluidTags.LAVA)) {
                flowing = true;
                break;
            }
        }

        if (flowing != entity.hasWater) {
            entity.hasWater = flowing;
            entity.setChanged();
        }

         if (entity.hasWater && entity.energyStorage.receiveEnergy(5, false) > 0) {
             entity.setChanged();
         }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("energy", energyStorage.getEnergyStored());
        tag.putBoolean("hasWater", hasWater);
    }

     @Override
     protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
         super.loadAdditional(tag, registries);
         energyStorage.setEnergy(Math.clamp(tag.getInt("energy"), 0, energyStorage.getMaxEnergyStored()));
         hasWater = tag.getBoolean("hasWater");
     }
}
