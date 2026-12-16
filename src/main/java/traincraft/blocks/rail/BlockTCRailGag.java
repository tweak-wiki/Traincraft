/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.blocks.rail;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;
import traincraft.tile.TileTCRailGag;

/** tcRail filler cell: breaking it (or losing its master) destroys the master. */
public class BlockTCRailGag extends Block implements EntityBlock {

    private static final VoxelShape SHAPE = Block.box(0, 0, 0, 16, 4, 16);

    public BlockTCRailGag(Properties props) {
        super(props);
        registerDefaultState(defaultBlockState()
                .setValue(BlockTCRailMaster.TYPE, TrackType.SMALL_STRAIGHT)
                .setValue(BlockTCRailMaster.FACING, 2));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(BlockTCRailMaster.TYPE, BlockTCRailMaster.FACING);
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
        return new TileTCRailGag(pos, state);
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState,
                         boolean moved) {
        if (!state.is(newState.getBlock())
                && level.getBlockEntity(pos) instanceof TileTCRailGag gag) {
            if (!level.isEmptyBlock(gag.origin())) {
                level.destroyBlock(gag.origin(), false);
            }
        }
        super.onRemove(state, level, pos, newState, moved);
    }

    @Override
    public void neighborChanged(BlockState state, Level level, BlockPos pos, Block sourceBlock,
                                BlockPos sourcePos, boolean isMoving) {
        super.neighborChanged(state, level, pos, sourceBlock, sourcePos, isMoving);
        if (level.getBlockEntity(pos) instanceof TileTCRailGag gag
                && level.isEmptyBlock(gag.origin())) {
            level.destroyBlock(pos, false);
        }
    }
}
