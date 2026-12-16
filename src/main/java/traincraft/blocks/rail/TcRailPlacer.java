/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.blocks.rail;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import traincraft.blocks.TCBlocks;
import traincraft.tile.TileTCRail;
import traincraft.tile.TileTCRailGag;

/**
 * tcRail placement: validates every cell up front, then lays masters, gags,
 * and linked straights exactly like upstream putDownTurn/putDownSingleRail.
 */
public final class TcRailPlacer {

    private TcRailPlacer() {
    }

    public static boolean canPlace(Level level, BlockPos pos) {
        if (!level.getBlockState(pos).canBeReplaced()) {
            return false;
        }
        BlockPos below = pos.below();
        BlockState ground = level.getBlockState(below);
        return ground.isFaceSturdy(level, below, Direction.UP)
                || ground.is(TCBlocks.BRIDGE_PILLAR.get());
    }

    private static void layTrack(Level level, BlockPos pos, BlockState state) {
        if (!level.getBlockState(pos).isAir()) {
            level.destroyBlock(pos, true);
        }
        level.setBlock(pos, state, 3);
    }

    private static BlockState masterState(TrackType type, int facing) {
        return TCBlocks.TC_RAIL.get().defaultBlockState()
                .setValue(BlockTCRailMaster.TYPE, type)
                .setValue(BlockTCRailMaster.FACING, facing);
    }

    private static BlockState gagState(TrackType type, int facing) {
        return TCBlocks.TC_RAIL_GAG.get().defaultBlockState()
                .setValue(BlockTCRailMaster.TYPE, type)
                .setValue(BlockTCRailMaster.FACING, facing);
    }

    private static TileTCRail masterAt(Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof TileTCRail tile ? tile : null;
    }

    /** Place a resolved turn/switch/parallel layout. Origin is rail height. */
    public static boolean placeLayout(Level level, BlockPos origin, int facing,
                                      TcRailShapes.Layout layout, TrackType self) {
        // Validate every cell before placing anything.
        for (TcRailShapes.Turn turn : layout.turns()) {
            for (int i = 0; i < turn.dx().length; i++) {
                if (!canPlace(level, origin.offset(turn.dx()[i], 0, turn.dz()[i]))) {
                    return false;
                }
            }
            if (turn.entry() && !canPlace(level, origin)) {
                return false;
            }
            if (turn.exit()
                    && !canPlace(level, origin.offset(turn.exitDx(), 0, turn.exitDz()))) {
                return false;
            }
        }
        for (TcRailShapes.Single single : layout.singles()) {
            if (!canPlace(level, origin.offset(single.dx(), 0, single.dz()))) {
                return false;
            }
        }
        for (TcRailShapes.Turn turn : layout.turns()) {
            BlockPos masterPos = origin.offset(turn.dx()[0], 0, turn.dz()[0]);
            if (turn.entry()) {
                placeSingle(level, origin, facing, TrackType.SMALL_STRAIGHT, false,
                        origin.getX(), origin.getZ(), 0, masterPos, false, null);
            }
            layTrack(level, masterPos, masterState(turn.turnType(), turn.masterFacing()));
            TileTCRail master = masterAt(level, masterPos);
            if (master == null) {
                return false;
            }
            master.setFacing(turn.masterFacing());
            master.setArc(turn.r(), origin.getX() + turn.dcx(), origin.getY(),
                    origin.getZ() + turn.dcz());
            master.setType(turn.turnType().label());
            master.setDropItem(turn.drop());
            for (int i = 1; i < turn.dx().length; i++) {
                BlockPos gagPos = origin.offset(turn.dx()[i], 0, turn.dz()[i]);
                layTrack(level, gagPos, gagState(turn.turnType(), turn.masterFacing()));
                if (level.getBlockEntity(gagPos) instanceof TileTCRailGag gag) {
                    gag.setOrigin(masterPos, turn.turnType().label());
                }
            }
            if (turn.exit()) {
                placeSingle(level, origin.offset(turn.exitDx(), 0, turn.exitDz()),
                        turn.exitFacing(), TrackType.SMALL_STRAIGHT, false,
                        origin.getX(), origin.getZ(), 0, masterPos, false, null);
            }
        }
        for (TcRailShapes.Single single : layout.singles()) {
            TrackType type = single.selfType() ? self : single.type();
            placeSingle(level, origin.offset(single.dx(), 0, single.dz()), facing,
                    type, single.model(), origin.getX() + single.dcx(),
                    origin.getZ() + single.dcz(), single.r(),
                    origin.offset(single.linkDx(), 0, single.linkDz()), single.mod(), null);
        }
        return true;
    }

    private static void placeSingle(Level level, BlockPos pos, int facing, TrackType type,
                                    boolean model, double cx, double cz, double r,
                                    BlockPos link, boolean mod, String drop) {
        layTrack(level, pos, masterState(type, facing));
        TileTCRail tile = masterAt(level, pos);
        if (tile == null) {
            return;
        }
        tile.setFacing(facing);
        tile.setArc(r, cx, pos.getY(), cz);
        tile.setType(type.label());
        tile.setHasModel(model);
        tile.setLinked(link);
        tile.setCanModify(mod);
        tile.setDropItem(drop);
    }

    /** Place a straight (small/medium/long/road): master + gags along facing. */
    public static boolean placeStraight(Level level, BlockPos origin, int facing,
                                        TrackType type, ItemStack item) {
        int extra = type == TrackType.LONG_STRAIGHT ? 5 : type == TrackType.MEDIUM_STRAIGHT ? 2 : 0;
        for (int i = 0; i <= extra; i++) {
            if (!canPlace(level, along(origin, facing, i))) {
                return false;
            }
        }
        TrackType masterType = type == TrackType.LONG_STRAIGHT
                || type == TrackType.MEDIUM_STRAIGHT ? TrackType.MEDIUM_STRAIGHT : type;
        layTrack(level, origin, masterState(masterType, facing));
        TileTCRail master = masterAt(level, origin);
        if (master == null) {
            return false;
        }
        master.setFacing(facing);
        master.setType(masterType.label());
        master.setDropItem(dropId(item));
        int gags = type == TrackType.LONG_STRAIGHT ? 5 : extra;
        for (int i = 1; i <= gags; i++) {
            if (type == TrackType.LONG_STRAIGHT && i == 3) {
                BlockPos second = along(origin, facing, 3);
                layTrack(level, second, masterState(TrackType.MEDIUM_STRAIGHT, facing));
                TileTCRail tile = masterAt(level, second);
                if (tile != null) {
                    tile.setFacing(facing);
                    tile.setType(TrackType.MEDIUM_STRAIGHT.label());
                    tile.setLinked(along(origin, facing, 1));
                }
                continue;
            }
            BlockPos gagPos = along(origin, facing, i);
            layTrack(level, gagPos, gagState(masterType, facing));
            if (level.getBlockEntity(gagPos) instanceof TileTCRailGag gag) {
                gag.setOrigin(origin, type.label());
            }
        }
        return true;
    }

    /** Place a slope: master + gags with slope geometry. */
    public static boolean placeSlope(Level level, BlockPos origin, int facing,
                                     TrackType type, ItemStack item) {
        int gagEnd = slopeGagEnd(type);
        double angle = slopeAngle(type);
        for (int i = 0; i <= gagEnd; i++) {
            if (!canPlace(level, along(origin, facing, i))) {
                return false;
            }
        }
        layTrack(level, origin, masterState(type, facing));
        TileTCRail master = masterAt(level, origin);
        if (master == null) {
            return false;
        }
        master.setFacing(facing);
        master.setType(type.label());
        master.setDropItem(dropId(item));
        master.setSlope(1, gagEnd + 1, angle);
        for (int i = 1; i <= gagEnd; i++) {
            BlockPos gagPos = along(origin, facing, i);
            layTrack(level, gagPos, gagState(type, facing));
            if (level.getBlockEntity(gagPos) instanceof TileTCRailGag gag) {
                gag.setOrigin(origin, type.label());
            }
        }
        return true;
    }

    /** Place a two-ways crossing: center master + four leaf straights. */
    public static boolean placeCrossing(Level level, BlockPos origin, int facing,
                                        ItemStack item) {
        int xd = 0;
        int zd = 0;
        int xsd = 0;
        int zsd = 0;
        int side = facing;
        switch (facing) {
            case 2 -> {
                zd = -1;
                xsd = 1;
                side = 1;
            }
            case 3 -> {
                xd = 1;
                zsd = 1;
                side = 2;
            }
            case 0 -> {
                zd = 1;
                xsd = 1;
                side = 1;
            }
            default -> {
                xd = -1;
                zsd = 1;
                side = 2;
            }
        }
        BlockPos masterPos = origin.offset(xd, 0, zd);
        BlockPos[] leaves = {
                origin.offset(2 * xd, 0, 2 * zd),
                origin,
                origin.offset(xd + xsd, 0, zd + zsd),
                origin.offset(xd - xsd, 0, zd - zsd),
        };
        if (!canPlace(level, origin) || !canPlace(level, masterPos)) {
            return false;
        }
        for (BlockPos leaf : leaves) {
            if (!canPlace(level, leaf)) {
                return false;
            }
        }
        layTrack(level, masterPos, masterState(TrackType.TWO_WAYS_CROSSING, facing));
        TileTCRail master = masterAt(level, masterPos);
        if (master == null) {
            return false;
        }
        master.setFacing(facing);
        master.setArc(0, masterPos.getX(), masterPos.getY(), masterPos.getZ());
        master.setType(TrackType.TWO_WAYS_CROSSING.label());
        master.setDropItem(dropId(item));
        placeSingle(level, leaves[0], facing, TrackType.SMALL_STRAIGHT, true,
                leaves[0].getX(), leaves[0].getZ(), 0, masterPos, false, null);
        placeSingle(level, leaves[1], facing, TrackType.SMALL_STRAIGHT, true,
                leaves[1].getX(), leaves[1].getZ(), 0, masterPos, false, null);
        placeSingle(level, leaves[2], side, TrackType.SMALL_STRAIGHT, true,
                leaves[2].getX(), leaves[2].getZ(), 0, masterPos, false, null);
        placeSingle(level, leaves[3], side, TrackType.SMALL_STRAIGHT, true,
                leaves[3].getX(), leaves[3].getZ(), 0, masterPos, false, null);
        return true;
    }

    private static BlockPos along(BlockPos origin, int facing, int dist) {
        return switch (facing) {
            case 0 -> origin.south(dist);
            case 1 -> origin.west(dist);
            case 3 -> origin.east(dist);
            default -> origin.north(dist);
        };
    }

    private static int slopeGagEnd(TrackType type) {
        return switch (type) {
            case LARGE_SLOPE_WOOD, LARGE_SLOPE_GRAVEL, LARGE_SLOPE_BALLAST -> 11;
            case VERY_LARGE_SLOPE_WOOD, VERY_LARGE_SLOPE_GRAVEL, VERY_LARGE_SLOPE_BALLAST -> 17;
            default -> 5;
        };
    }

    private static double slopeAngle(TrackType type) {
        return switch (type) {
            case LARGE_SLOPE_WOOD, LARGE_SLOPE_GRAVEL, LARGE_SLOPE_BALLAST -> 0.0666;
            case VERY_LARGE_SLOPE_WOOD, VERY_LARGE_SLOPE_GRAVEL, VERY_LARGE_SLOPE_BALLAST -> 0.0444;
            default -> 0.13;
        };
    }

    private static String dropId(ItemStack item) {
        var key = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(item.getItem());
        return key == null ? null : key.toString();
    }

    /** Link two parallel turn masters to each other (called after layout). */
    public static void linkParallel(Level level, BlockPos origin,
                                    TcRailShapes.Layout layout) {
        if (layout.turns().length < 2) {
            return;
        }
        BlockPos first = origin.offset(layout.turns()[0].dx()[0], 0,
                layout.turns()[0].dz()[0]);
        BlockPos second = origin.offset(layout.turns()[1].dx()[0], 0,
                layout.turns()[1].dz()[0]);
        if (masterAt(level, first) instanceof TileTCRail a
                && masterAt(level, second) instanceof TileTCRail b) {
            a.setLinked(second);
            b.setLinked(first);
        }
    }

    public static boolean place(Player player, Level level, BlockPos ground,
                                TrackType type, int facing, ItemStack item) {
        BlockPos origin = ground.above();
        return switch (type.kind()) {
            case TURN, SWITCH -> {
                TcRailShapes.Layout layout = TcRailShapes.layoutFor(type, facing);
                if (layout == null) {
                    yield false;
                }
                boolean placed = placeLayout(level, origin, facing, layout, type);
                if (placed && (type == TrackType.MEDIUM_RIGHT_PARALLEL_SWITCH
                        || type == TrackType.MEDIUM_LEFT_PARALLEL_SWITCH)) {
                    linkParallel(level, origin, layout);
                }
                yield placed;
            }
            case SLOPE -> placeSlope(level, origin, facing, type, item);
            case CROSSING -> placeCrossing(level, origin, facing, item);
            case STRAIGHT -> placeStraight(level, origin, facing, type, item);
        };
    }
}
