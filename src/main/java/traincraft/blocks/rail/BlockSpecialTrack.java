/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.blocks.rail;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.PoweredRailBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;
import traincraft.api.AbstractRollingStock;
import traincraft.tile.TCTiles;
import traincraft.tile.TileSpecialTrack;

/**
 * Railcraft-style special tracks as vanilla-shape rails: detectors, boarding,
 * energy, speed, holding, station, coupler, horn, snowies.
 */
public class BlockSpecialTrack extends PoweredRailBlock implements EntityBlock {

    public static final IntegerProperty MODE = IntegerProperty.create("mode", 0, 15);

    public enum Kind {
        ENERGY,
        DETECTOR_FREIGHT, DETECTOR_PASSENGER, DETECTOR_LOCO,
        DETECTOR_STEAM, DETECTOR_DIESEL, DETECTOR_TANK, HORN,
        BOARDING_ANIMAL, BOARDING_MOB, DISEMBARK,
        SPEED, HOLDING, STATION, COUPLER,
        SNOWY, SNOWY_STEEL, SNOWY_COPPER
    }

    /** Upstream mode table: 0-15 to limiter 0.1-1.0. */
    private static final float[] SPEED_TABLE = {
        0.1f, 0.15f, 0.2f, 0.25f, 0.3f, 0.35f, 0.4f, 0.45f,
        0.5f, 0.6f, 0.65f, 0.7f, 0.75f, 0.85f, 0.9f, 1.0f
    };

    private final Kind kind;

    public BlockSpecialTrack(Properties properties, Kind kind) {
        super(properties);
        this.kind = kind;
        registerDefaultState(defaultBlockState().setValue(MODE, 0));
    }

    public Kind kind() {
        return this.kind;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(MODE);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return switch (this.kind) {
            case ENERGY, HOLDING, STATION -> new TileSpecialTrack(pos, state);
            default -> null;
        };
    }

    @Nullable
    @Override
    @SuppressWarnings("unchecked")
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state,
                                                                  BlockEntityType<T> type) {
        if (level.isClientSide || type != TCTiles.SPECIAL_TRACK.get()) {
            return null;
        }
        return switch (this.kind) {
            case ENERGY, HOLDING, STATION ->
                (BlockEntityTicker<T>) (BlockEntityTicker<TileSpecialTrack>) TileSpecialTrack::serverTick;
            default -> null;
        };
    }

    @Override
    public boolean isSignalSource(BlockState state) {
        return isDetector(this.kind);
    }

    @Override
    public int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return isDetector(this.kind) && state.getValue(BlockStateProperties.POWERED) ? 15 : 0;
    }
    @Override
    public void neighborChanged(BlockState state, Level level, BlockPos pos, Block sourceBlock,
            BlockPos sourcePos, boolean isMoving) {
        if (isDetector(this.kind)) {
            return;
        }
        super.neighborChanged(state, level, pos, sourceBlock, sourcePos, isMoving);
    }

    @Override
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState,
            net.minecraft.world.level.LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        if (!isDetector(this.kind)) {
            return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
        }
        boolean was = state.getValue(BlockStateProperties.POWERED);
        BlockState next = super.updateShape(state, direction, neighborState, level, pos, neighborPos);
        if (next.is(this) && next.getValue(BlockStateProperties.POWERED) != was) {
            return next.setValue(BlockStateProperties.POWERED, was);
        }
        return next;
    }

    private static boolean isDetector(Kind kind) {
        return switch (kind) {
            case DETECTOR_FREIGHT, DETECTOR_PASSENGER, DETECTOR_LOCO,
                 DETECTOR_STEAM, DETECTOR_DIESEL, DETECTOR_TANK -> true;
            default -> false;
        };
    }

    @Override
    public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        super.entityInside(state, level, pos, entity);
        if (level.isClientSide || !(entity instanceof AbstractMinecart)) {
            return;
        }
        switch (this.kind) {
            case DETECTOR_FREIGHT, DETECTOR_PASSENGER, DETECTOR_LOCO,
                 DETECTOR_STEAM, DETECTOR_DIESEL, DETECTOR_TANK -> {
                if (entity instanceof AbstractRollingStock<?> stock && matches(stock)) {
                    pulse(level, pos, state);
                }
            }
            case HORN -> {
                if (entity instanceof AbstractRollingStock<?> stock && stock.isMtcCapable()) {
                    stock.playHorn();
                }
            }
            case BOARDING_ANIMAL -> board(level, pos, entity, true);
            case BOARDING_MOB -> board(level, pos, entity, false);
            case DISEMBARK -> {
                if (entity instanceof traincraft.entity.cart.Stock
                        || entity instanceof traincraft.entity.cart.StockCarDRWG) {
                    for (Entity rider : java.util.List.copyOf(entity.getPassengers())) {
                        rider.stopRiding();
                    }
                }
            }
            case SPEED -> {
                if (entity instanceof traincraft.api.LocomotiveSteam<?> stock) {
                    stock.setSpeedLimiter(SPEED_TABLE[state.getValue(MODE)]);
                } else if (entity instanceof traincraft.api.LocomotiveDiesel<?> stock) {
                    stock.setSpeedLimiter(SPEED_TABLE[state.getValue(MODE)]);
                } else if (entity instanceof traincraft.api.LocomotiveElectric<?> stock) {
                    stock.setSpeedLimiter(SPEED_TABLE[state.getValue(MODE)]);
                }
            }
            case COUPLER -> couple(level, pos, entity);
            default -> {
            }
        }
    }

    @Override
    public void tick(BlockState state, net.minecraft.server.level.ServerLevel level,
                     BlockPos pos, net.minecraft.util.RandomSource random) {
        if (!isDetector(this.kind)) {
            super.tick(state, level, pos, random);
            return;
        }
        boolean held = false;
        for (AbstractMinecart cart : level.getEntitiesOfClass(AbstractMinecart.class,
                new net.minecraft.world.phys.AABB(pos).inflate(0.5, 1.0, 0.5))) {
            if (cart instanceof AbstractRollingStock<?> stock && matches(stock)) {
                held = true;
                break;
            }
        }
        level.setBlock(pos, state.setValue(BlockStateProperties.POWERED, held), 3);
        if (held) {
            level.scheduleTick(pos, this, 4);
        }
    }

    private boolean matches(AbstractRollingStock<?> stock) {
        return switch (this.kind) {
            case DETECTOR_FREIGHT ->
                stock instanceof traincraft.entity.stock.CatalogueContainerCart;
            case DETECTOR_PASSENGER -> stock instanceof traincraft.api.IPassenger;
            case DETECTOR_LOCO -> stock.isMtcCapable();
            case DETECTOR_STEAM -> stock instanceof traincraft.api.LocomotiveSteam;
            case DETECTOR_DIESEL -> stock instanceof traincraft.api.LocomotiveDiesel;
            case DETECTOR_TANK -> stock instanceof traincraft.entity.stock.LiquidTankBase;
            default -> false;
        };
    }


    private void pulse(Level level, BlockPos pos, BlockState state) {
        if (!state.getValue(BlockStateProperties.POWERED)) {
            level.setBlock(pos, state.setValue(BlockStateProperties.POWERED, true), 3);
        }
        level.scheduleTick(pos, this, 4);
    }

    private static void board(Level level, BlockPos pos, Entity entity, boolean animals) {
        if (!(entity instanceof traincraft.entity.cart.Stock
                || entity instanceof traincraft.entity.cart.StockCarDRWG)) {
            return;
        }
        if (!entity.getPassengers().isEmpty()) {
            return;
        }
        var box = new net.minecraft.world.phys.AABB(pos).inflate(4);
        if (animals) {
            for (var animal : level.getEntitiesOfClass(
                    net.minecraft.world.entity.animal.Animal.class, box)) {
                if (!animal.isVehicle() && !animal.isPassenger()) {
                    animal.startRiding(entity);
                    return;
                }
            }
        } else {
            for (var mob : level.getEntitiesOfClass(
                    net.minecraft.world.entity.Mob.class, box)) {
                if (!mob.isVehicle() && !mob.isPassenger()) {
                    mob.startRiding(entity);
                    return;
                }
            }
        }
    }

    private static void couple(Level level, BlockPos pos, Entity entity) {
        if (!(entity instanceof AbstractRollingStock<?> cart)) {
            return;
        }
        boolean powered = level.getBestNeighborSignal(pos) > 0;
        var box = new net.minecraft.world.phys.AABB(pos).inflate(1.5, 1.0, 1.5);
        for (AbstractRollingStock other : level.getEntitiesOfClass(AbstractRollingStock.class, box)) {
            if (other == cart) {
                continue;
            }
            if (powered) {
                if (cart.getNext() == null && other.getPrevious() == null) {
                    cart.linkToAnotherRollingStock(other, null);
                    return;
                }
                if (other.getNext() == null && cart.getPrevious() == null) {
                    other.linkToAnotherRollingStock(cart, null);
                    return;
                }
            } else {
                if (cart.getNext() == other) {
                    cart.setNextRollingStock(null);
                    other.setPreviousRollingStock(null);
                    return;
                }
                if (other.getNext() == cart) {
                    other.setNextRollingStock(null);
                    cart.setPreviousRollingStock(null);
                    return;
                }
            }
        }
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                               Player player, BlockHitResult hitResult) {
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        if (this.kind == Kind.SPEED) {
            int mode = (state.getValue(MODE) + 1) % 16;
            level.setBlock(pos, state.setValue(MODE, mode), 3);
            player.displayClientMessage(net.minecraft.network.chat.Component.literal(
                    "Speed limit: " + (int) (SPEED_TABLE[mode] * 100) + "%"), true);
            return InteractionResult.SUCCESS;
        }
        if (this.kind == Kind.STATION) {
            int mode = (state.getValue(MODE) + 1) % 4;
            level.setBlock(pos, state.setValue(MODE, mode), 3);
            player.displayClientMessage(net.minecraft.network.chat.Component.literal(
                    "Station mode: " + mode), true);
            return InteractionResult.SUCCESS;
        }
        if (this.kind == Kind.ENERGY
                && level.getBlockEntity(pos) instanceof TileSpecialTrack tile) {
            player.displayClientMessage(net.minecraft.network.chat.Component.literal(
                    "Charge: " + tile.getEnergy() + " / 2000 RF"), true);
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }
}
