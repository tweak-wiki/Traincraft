/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.blocks.mtc;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;
import traincraft.tile.MtcTile;
import traincraft.tile.TCTiles;
import traincraft.tile.TileATOTransmitterStopPoint;
import traincraft.tile.TileInfoGrabberDestination;
import traincraft.tile.TileInfoGrabberMTC;
import traincraft.tile.TileInfoTransmitterMTC;
import traincraft.tile.TileInfoTransmitterSpeed;
import traincraft.tile.TilePDMInstructionRadio;

/**
 * Host for the six MTC/PDM tiles. Plain right-click opens the config GUI;
 * the two grabbers emit redstone while a train sits over them.
 */
 public class BlockMtc extends Block implements EntityBlock {

     public enum Kind {
         SPEED, MTC, ATO, RECEIVER, DESTINATION, RADIO
     }

     private final Kind kind;

     public BlockMtc(Properties properties, Kind kind) {
         super(properties);
         this.kind = kind;
     }

     @Override
     protected com.mojang.serialization.MapCodec<? extends Block> codec() {
         return com.mojang.serialization.MapCodec.unit(() -> new BlockMtc(Properties.of(), this.kind));
     }

    public Kind kind() {
        return this.kind;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return switch (this.kind) {
            case SPEED -> new TileInfoTransmitterSpeed(pos, state);
            case MTC -> new TileInfoTransmitterMTC(pos, state);
            case ATO -> new TileATOTransmitterStopPoint(pos, state);
            case RECEIVER -> new TileInfoGrabberMTC(pos, state);
            case DESTINATION -> new TileInfoGrabberDestination(pos, state);
            case RADIO -> new TilePDMInstructionRadio(pos, state);
        };
    }

    @Nullable
    @Override
    @SuppressWarnings("unchecked")
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state,
                                                                  BlockEntityType<T> type) {
        if (level.isClientSide) {
            return null;
        }
        return switch (this.kind) {
            case SPEED -> type == TCTiles.MTC_TRANSMITTER_SPEED.get()
                    ? (BlockEntityTicker<T>) (BlockEntityTicker<TileInfoTransmitterSpeed>)
                            TileInfoTransmitterSpeed::serverTick : null;
            case MTC -> type == TCTiles.MTC_TRANSMITTER_MTC.get()
                    ? (BlockEntityTicker<T>) (BlockEntityTicker<TileInfoTransmitterMTC>)
                            TileInfoTransmitterMTC::serverTick : null;
            case ATO -> type == TCTiles.ATO_STOP_TRANSMITTER.get()
                    ? (BlockEntityTicker<T>) (BlockEntityTicker<TileATOTransmitterStopPoint>)
                            TileATOTransmitterStopPoint::serverTick : null;
            case RECEIVER -> type == TCTiles.MTC_RECEIVER.get()
                    ? (BlockEntityTicker<T>) (BlockEntityTicker<TileInfoGrabberMTC>)
                            TileInfoGrabberMTC::serverTick : null;
            case DESTINATION -> type == TCTiles.MTC_DESTINATION.get()
                    ? (BlockEntityTicker<T>) (BlockEntityTicker<TileInfoGrabberDestination>)
                            TileInfoGrabberDestination::serverTick : null;
            case RADIO -> type == TCTiles.PDM_RADIO.get()
                    ? (BlockEntityTicker<T>) (BlockEntityTicker<TilePDMInstructionRadio>)
                            TilePDMInstructionRadio::serverTick : null;
        };
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                               Player player, BlockHitResult hitResult) {
        if (level.isClientSide && level.getBlockEntity(pos) instanceof MtcTile) {
            traincraft.client.ClientMtc.open(this.kind, pos);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public boolean isSignalSource(BlockState state) {
        return this.kind == Kind.RECEIVER || this.kind == Kind.DESTINATION;
    }

     public int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
         net.minecraft.world.level.block.entity.BlockEntity be = level.getBlockEntity(pos);
         if (be instanceof TileInfoGrabberMTC grabber && grabber.isTrainOverSensor()) {
             return 15;
         }
         if (be instanceof TileInfoGrabberDestination dest && dest.isTrainThere()) {
             return 15;
         }
         return 0;
     }
}
