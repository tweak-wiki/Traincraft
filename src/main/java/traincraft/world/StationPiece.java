/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.world;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;

/** Single-piece village train station. */
public class StationPiece extends StructurePiece {

    public StationPiece(BlockPos origin) {
        super(TCWorldGen.STATION_PIECE.get(), 0,
                new BoundingBox(origin.getX(), origin.getY() - 1, origin.getZ(),
                        origin.getX() + 8, origin.getY() + 13, origin.getZ() + 9));
    }

    public StationPiece(CompoundTag tag) {
        super(TCWorldGen.STATION_PIECE.get(), tag);
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context,
                                         CompoundTag tag) {
    }

    @Override
    public void postProcess(WorldGenLevel level, StructureManager structures,
                            ChunkGenerator generator, RandomSource random,
                            BoundingBox box, ChunkPos chunkPos, BlockPos pivot) {
        StationBuilder.build(level.getLevel(), new BlockPos(
                this.boundingBox.minX(), this.boundingBox.minY() + 1, this.boundingBox.minZ()),
                random);
    }

    public static StructurePieceType type() {
        return (context, tag) -> new StationPiece(tag);
    }
}
