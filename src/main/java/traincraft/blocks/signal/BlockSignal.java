/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.blocks.signal;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import traincraft.tile.TileSignal;
import org.jetbrains.annotations.Nullable;

public class BlockSignal extends Block implements SimpleWaterloggedBlock, EntityBlock {

    public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;

    protected static final VoxelShape SHAPE = Shapes.or(
        Block.box(6, 0, 6, 10, 16, 10),
        Block.box(4, 12, 4, 12, 16, 12)
    );

    public BlockSignal(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any()
            .setValue(FACING, Direction.NORTH)
            .setValue(POWERED, false)
            .setValue(WATERLOGGED, false));
    }

    public static final MapCodec<BlockSignal> CODEC = simpleCodec(BlockSignal::new);

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, POWERED, WATERLOGGED);
    }

     @Nullable
     @Override
     public BlockState getStateForPlacement(BlockPlaceContext context) {
         FluidState fluidState = context.getLevel().getFluidState(context.getClickedPos());
         return this.defaultBlockState()
             .setValue(FACING, context.getHorizontalDirection().getOpposite())
             .setValue(POWERED, context.getLevel().hasNeighborSignal(context.getClickedPos()))
             .setValue(WATERLOGGED, fluidState.getType() == Fluids.WATER);
     }

     @Override
     protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
         if (!level.isClientSide && oldState.getBlock() != this) {
             syncAspect(level, pos, state);
         }
         super.onPlace(state, level, pos, oldState, movedByPiston);
     }

     @Override
     protected net.minecraft.world.phys.shapes.VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
         return SHAPE;
     }

     @Override
     protected net.minecraft.world.phys.shapes.VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
         return SHAPE;
     }

     @Override
     protected BlockState rotate(BlockState state, net.minecraft.world.level.block.Rotation rotation) {
         return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
     }

     @Override
     protected BlockState mirror(BlockState state, net.minecraft.world.level.block.Mirror mirror) {
         return state.rotate(mirror.getRotation(state.getValue(FACING)));
     }

    @Override
    protected BlockState updateShape(BlockState state, Direction facing, BlockState facingState, LevelAccessor level, BlockPos currentPos, BlockPos facingPos) {
        if (state.getValue(WATERLOGGED)) {
            level.scheduleTick(currentPos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        return super.updateShape(state, facing, facingState, level, currentPos, facingPos);
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block,
                                   BlockPos fromPos, boolean isMoving) {
        if (!level.isClientSide) {
            syncAspect(level, pos, state);
        }
        super.neighborChanged(state, level, pos, block, fromPos, isMoving);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                               Player player, BlockHitResult hitResult) {
        // Click re-syncs the aspect from redstone, as upstream's updateTick call.
        if (!level.isClientSide) {
            syncAspect(level, pos, state);
        }
        return InteractionResult.SUCCESS;
    }

     /** Powered input means green; unpowered means red. */
     public static void syncAspect(Level level, BlockPos pos, BlockState state) {
         boolean green = level.hasNeighborSignal(pos);
         if (state.getValue(POWERED) != green) {
             level.setBlockAndUpdate(pos, state.setValue(POWERED, green));
         }
         if (level.getBlockEntity(pos) instanceof TileSignal signal && signal.getAspect() != (green ? 1 : 0)) {
             signal.setAspect(green ? 1 : 0);
         }
     }

    @Override
    protected FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }


    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
                return new TileSignal(pos, state);
    }

    // Tick cost: server only, entity scan every 16 ticks staggered by position hash; no per-tick allocation.
    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
                return level.isClientSide ? null : createTickerHelper(type, traincraft.tile.TCTiles.SIGNAL.get(), TileSignal::serverTick);
    }

    @Nullable
    protected static <E extends BlockEntity, A extends BlockEntity> BlockEntityTicker<A> createTickerHelper(BlockEntityType<A> type, BlockEntityType<E> serverType, BlockEntityTicker<? super E> ticker) {
        return type == serverType ? (BlockEntityTicker<A>) ticker : null;
    }}
