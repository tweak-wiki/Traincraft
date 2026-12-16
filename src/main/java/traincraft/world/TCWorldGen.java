/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.world;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import traincraft.Traincraft;

/** Structure and piece type registrations. */
public class TCWorldGen {

    public static final DeferredRegister<StructureType<?>> STRUCTURE_TYPES =
            DeferredRegister.create(Registries.STRUCTURE_TYPE, Traincraft.MOD_ID);
    public static final DeferredRegister<StructurePieceType> PIECE_TYPES =
            DeferredRegister.create(Registries.STRUCTURE_PIECE, Traincraft.MOD_ID);

    public static final DeferredHolder<StructureType<?>, StructureType<StationStructure>> STATION_TYPE =
            STRUCTURE_TYPES.register("train_station", () -> () -> StationStructure.CODEC);

    public static final DeferredHolder<StructurePieceType, StructurePieceType> STATION_PIECE =
            PIECE_TYPES.register("train_station", StationPiece::type);
}
