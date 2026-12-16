/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.world;

import com.mojang.serialization.MapCodec;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePiecesBuilder;

/** Village train station: brick hut, platform rails, chief, and two carts. */
public class StationStructure extends Structure {

    public static final MapCodec<StationStructure> CODEC =
            simpleCodec(StationStructure::new);

    public StationStructure(StructureSettings settings) {
        super(settings);
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        BlockPos center = context.chunkPos().getMiddleBlockPosition(0);
        int groundY = context.chunkGenerator().getFirstOccupiedHeight(
                center.getX(), center.getZ(), Heightmap.Types.WORLD_SURFACE_WG,
                context.heightAccessor(), context.randomState());
        BlockPos origin = new BlockPos(center.getX() - 4, groundY, center.getZ() - 4);
        return Optional.of(new GenerationStub(origin, builder -> {
            builder.addPiece(new StationPiece(origin));
        }));
    }

    @Override
    public StructureType<?> type() {
        return TCWorldGen.STATION_TYPE.get();
    }
}
