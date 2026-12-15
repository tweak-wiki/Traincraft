/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.function.Supplier;

/**
 * A block that exists only to host a block entity, with an optional server ticker.
 * Used for the energy devices (water wheel, wind mill, diesel generator, battery)
 * so their tiles actually attach and tick. Extends plain {@link Block} (not
 * {@link net.minecraft.world.level.block.BaseEntityBlock}) so no codec is needed.
 */
public class BlockTickingEntity<T extends BlockEntity> extends Block implements EntityBlock {

    private final Supplier<BlockEntityType<T>> type;
    private final BlockEntityType.BlockEntitySupplier<T> factory;
    private final @Nullable BlockEntityTicker<T> serverTicker;

    public BlockTickingEntity(Properties properties, Supplier<BlockEntityType<T>> type,
            BlockEntityType.BlockEntitySupplier<T> factory, @Nullable BlockEntityTicker<T> serverTicker) {
        super(properties);
        this.type = type;
        this.factory = factory;
        this.serverTicker = serverTicker;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return factory.create(pos, state);
    }

    @Override
    @Nullable
    @SuppressWarnings("unchecked")
    public <A extends BlockEntity> BlockEntityTicker<A> getTicker(Level level, BlockState state, BlockEntityType<A> beType) {
        // Tick cost: server only, delegated to the tile's static serverTick (null for pure storage).
        if (level.isClientSide || serverTicker == null || beType != type.get()) return null;
        return (BlockEntityTicker<A>) serverTicker;
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof net.minecraft.world.Container container) {
            net.minecraft.world.Containers.dropContents(level, pos, container);
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }
}
