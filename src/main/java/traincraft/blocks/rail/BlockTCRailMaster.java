/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.blocks.rail;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;
import traincraft.tile.TileTCRail;

/**
 * tcRail master cell. TYPE/FACING mirror the tile for chunk-baked rendering;
 * the tile stays authoritative for steering and switches.
 */
public class BlockTCRailMaster extends Block implements EntityBlock {

    public static final EnumProperty<TrackType> TYPE = EnumProperty.create("type", TrackType.class);
    public static final IntegerProperty FACING = IntegerProperty.create("facing", 0, 3);
    private static final VoxelShape SHAPE = Block.box(0, 0, 0, 16, 4, 16);

    public BlockTCRailMaster(Properties props) {
        super(props);
        registerDefaultState(defaultBlockState()
                .setValue(TYPE, TrackType.SMALL_STRAIGHT).setValue(FACING, 2));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(TYPE, FACING);
    }
    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos,
                               CollisionContext ctx) {
        return SHAPE;
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos,
                                        CollisionContext ctx) {
        return net.minecraft.world.phys.shapes.Shapes.empty();
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TileTCRail(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state,
            BlockEntityType<T> type) {
        return level.isClientSide ? null : (BlockEntityTicker<T>)
                (BlockEntityTicker<TileTCRail>) TileTCRail::serverTick;
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState,
                         boolean moved) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof TileTCRail tile) {
            if (tile.isLinked() && level.getBlockEntity(tile.linkedPos()) instanceof TileTCRail) {
                level.destroyBlock(tile.linkedPos(), false);
            }
        }
        super.onRemove(state, level, pos, newState, moved);
    }

    @Override
    protected List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        List<ItemStack> drops = new ArrayList<>(super.getDrops(state, params));
        if (params.getOptionalParameter(LootContextParams.BLOCK_ENTITY) instanceof TileTCRail tile) {
            ItemStack drop = tile.dropStack();
            if (!drop.isEmpty()) {
                drops.add(drop);
            }
        }
        return drops;
    }

    @Override
    public void neighborChanged(BlockState state, Level level, BlockPos pos, Block sourceBlock,
                                BlockPos sourcePos, boolean isMoving) {
        super.neighborChanged(state, level, pos, sourceBlock, sourcePos, isMoving);
        if (!(level.getBlockEntity(pos) instanceof TileTCRail tile)) {
            return;
        }
        if (tile.isLinked() && level.isEmptyBlock(tile.linkedPos())) {
            level.destroyBlock(pos, false);
            return;
        }
        if (!level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), Direction.UP)) {
            level.destroyBlock(pos, false);
            return;
        }
        if (!level.isClientSide) {
            boolean powered = level.hasNeighborSignal(pos);
            if (tile.redstoneEdge(powered)) {
                tile.changeSwitchState(level);
            }
        }
    }
}
