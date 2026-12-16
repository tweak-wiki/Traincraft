/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.blocks.rail;

import java.util.ArrayList;
import java.util.List;

/**
 * tcRail placement footprints transcribed from upstream putDownTurn /
 * putDownSingleRail calls: turn cells, spine cells, arc centers, links.
 * Offsets are relative to the clicked origin at rail height (y+1).
 */
public final class TcRailShapes {

    private TcRailShapes() {
    }

    public record Turn(int[] dx, int[] dz, double r, double dcx, double dcz,
            int masterFacing, boolean entry, boolean exit, int exitFacing,
            int exitDx, int exitDz, TrackType turnType, String drop) {
    }

    public record Single(int dx, int dz, double dcx, double dcz, double r,
            TrackType type, boolean selfType, boolean model, int linkDx, int linkDz,
            boolean mod) {
    }

    private static Turn turn_LARGE_LEFT_SWITCH_0() {
        return new Turn(new int[] {1, 1, 2, 1, 2, 3, 2, 3, 4}, new int[] {2, 3, 3, 4, 4, 4, 5, 5, 5}, 4.5, 5, 1,
                0, true, true, 1, 5, 5,
                TrackType.LARGE_LEFT_TURN, "traincraft:rail_switch_large");
    }

    private static Turn turn_LARGE_LEFT_SWITCH_1() {
        return new Turn(new int[] {-2, -3, -3, -4, -4, -4, -5, -5, -5}, new int[] {1, 1, 2, 1, 2, 3, 2, 3, 4}, 4.5, 0, 5,
                1, true, true, 2, -5, 5,
                TrackType.LARGE_LEFT_TURN, "traincraft:rail_switch_large");
    }

    private static Turn turn_LARGE_LEFT_SWITCH_2() {
        return new Turn(new int[] {-1, -1, -2, -1, -2, -3, -4, -3, -2}, new int[] {-2, -3, -3, -4, -4, -4, -5, -5, -5}, 4.5, -4, 0,
                2, true, true, 1, -5, -5,
                TrackType.LARGE_LEFT_TURN, "traincraft:rail_switch_large");
    }

    private static Turn turn_LARGE_LEFT_SWITCH_3() {
        return new Turn(new int[] {2, 3, 3, 4, 4, 4, 5, 5, 5}, new int[] {-1, -1, -2, -1, -2, -3, -2, -3, -4}, 4.5, 1, -4,
                3, true, true, 0, 5, -5,
                TrackType.LARGE_LEFT_TURN, "traincraft:rail_switch_large");
    }

    private static Turn turn_LARGE_LEFT_TURN_0() {
        return new Turn(new int[] {0, 0, 0, 1, 1, 2, 1, 2, 3, 2, 3, 4}, new int[] {0, 1, 2, 1, 2, 2, 3, 3, 3, 4, 4, 4}, 4.5, 5, 0,
                0, false, false, 1, 5, 5,
                TrackType.LARGE_LEFT_TURN, "traincraft:rail_turn_large");
    }

    private static Turn turn_LARGE_LEFT_TURN_1() {
        return new Turn(new int[] {0, -1, -1, -2, -2, -2, -3, -3, -3, -4, -4, -4}, new int[] {0, 0, 1, 0, 1, 2, 1, 2, 3, 2, 3, 4}, 4.5, 1, 5,
                1, false, false, 2, -5, 5,
                TrackType.LARGE_LEFT_TURN, "traincraft:rail_turn_large");
    }

    private static Turn turn_LARGE_LEFT_TURN_2() {
        return new Turn(new int[] {0, 0, -1, -1, -2, 0, -1, -2, -3, -4, -3, -2}, new int[] {0, -1, -1, -2, -2, -2, -3, -3, -3, -4, -4, -4}, 4.5, -4, 1,
                2, false, false, 1, -5, -5,
                TrackType.LARGE_LEFT_TURN, "traincraft:rail_turn_large");
    }

    private static Turn turn_LARGE_LEFT_TURN_3() {
        return new Turn(new int[] {0, 1, 2, 1, 2, 2, 3, 3, 3, 4, 4, 4}, new int[] {0, 0, 0, -1, -1, -2, -1, -2, -3, -2, -3, -4}, 4.5, 0, -4,
                3, false, false, 0, 5, -5,
                TrackType.LARGE_LEFT_TURN, "traincraft:rail_turn_large");
    }

    private static Turn turn_LARGE_RIGHT_SWITCH_0() {
        return new Turn(new int[] {-1, -1, -2, -1, -2, -3, -2, -3, -4}, new int[] {2, 3, 3, 4, 4, 4, 5, 5, 5}, 4.5, -4, 1,
                0, true, true, 1, -5, 5,
                TrackType.LARGE_RIGHT_TURN, "traincraft:rail_switch_large");
    }

    private static Turn turn_LARGE_RIGHT_SWITCH_1() {
        return new Turn(new int[] {-2, -3, -3, -4, -4, -4, -5, -5, -5}, new int[] {-1, -1, -2, -1, -2, -3, -2, -3, -4}, 4.5, 0, -4,
                1, true, true, 2, -5, -5,
                TrackType.LARGE_RIGHT_TURN, "traincraft:rail_switch_large");
    }

    private static Turn turn_LARGE_RIGHT_SWITCH_2() {
        return new Turn(new int[] {1, 1, 2, 1, 2, 3, 4, 3, 2}, new int[] {-2, -3, -3, -4, -4, -4, -5, -5, -5}, 4.5, 5, 0,
                2, true, true, 1, 5, -5,
                TrackType.LARGE_RIGHT_TURN, "traincraft:rail_switch_large");
    }

    private static Turn turn_LARGE_RIGHT_SWITCH_3() {
        return new Turn(new int[] {2, 3, 3, 4, 4, 4, 5, 5, 5}, new int[] {1, 1, 2, 1, 2, 3, 2, 3, 4}, 4.5, 1, 5,
                3, true, true, 0, 5, 5,
                TrackType.LARGE_RIGHT_TURN, "traincraft:rail_switch_large");
    }

    private static Turn turn_LARGE_RIGHT_TURN_0() {
        return new Turn(new int[] {0, 0, 0, -1, -1, -2, -1, -2, -3, -2, -3, -4}, new int[] {0, 1, 2, 1, 2, 2, 3, 3, 3, 4, 4, 4}, 4.5, -4, 0,
                0, false, false, 1, -5, 5,
                TrackType.LARGE_RIGHT_TURN, "traincraft:rail_turn_large");
    }

    private static Turn turn_LARGE_RIGHT_TURN_1() {
        return new Turn(new int[] {0, -1, -1, -2, -2, -2, -3, -3, -3, -4, -4, -4}, new int[] {0, 0, -1, 0, -1, -2, -1, -2, -3, -2, -3, -4}, 4.5, 1, -4,
                1, false, false, 2, -5, -5,
                TrackType.LARGE_RIGHT_TURN, "traincraft:rail_turn_large");
    }

    private static Turn turn_LARGE_RIGHT_TURN_2() {
        return new Turn(new int[] {0, 0, 1, 1, 2, 0, 1, 2, 3, 4, 3, 2}, new int[] {0, -1, -1, -2, -2, -2, -3, -3, -3, -4, -4, -4}, 4.5, 5, 1,
                2, false, false, 1, 5, -5,
                TrackType.LARGE_RIGHT_TURN, "traincraft:rail_turn_large");
    }

    private static Turn turn_LARGE_RIGHT_TURN_3() {
        return new Turn(new int[] {0, 1, 2, 1, 2, 2, 3, 3, 3, 4, 4, 4}, new int[] {0, 0, 0, 1, 1, 2, 1, 2, 3, 2, 3, 4}, 4.5, 0, 5,
                3, false, false, 0, 5, 5,
                TrackType.LARGE_RIGHT_TURN, "traincraft:rail_turn_large");
    }

    private static Turn turn_MEDIUM_LEFT_SWITCH_0() {
        return new Turn(new int[] {1, 1, 2}, new int[] {2, 3, 3}, 2.5, 3, 1,
                0, true, true, 3, 3, 3,
                TrackType.MEDIUM_LEFT_TURN, "traincraft:rail_switch_medium");
    }

    private static Turn turn_MEDIUM_LEFT_SWITCH_1() {
        return new Turn(new int[] {-2, -3, -3}, new int[] {1, 1, 2}, 2.5, 0, 3,
                1, true, true, 0, -3, 3,
                TrackType.MEDIUM_LEFT_TURN, "traincraft:rail_switch_medium");
    }

    private static Turn turn_MEDIUM_LEFT_SWITCH_2() {
        return new Turn(new int[] {-1, -1, -2}, new int[] {-2, -3, -3}, 2.5, -2, 0,
                2, true, true, 1, -3, -3,
                TrackType.MEDIUM_LEFT_TURN, "traincraft:rail_switch_medium");
    }

    private static Turn turn_MEDIUM_LEFT_SWITCH_3() {
        return new Turn(new int[] {2, 3, 3}, new int[] {-1, -1, -2}, 2.5, 1, -2,
                3, true, true, 2, 3, -3,
                TrackType.MEDIUM_LEFT_TURN, "traincraft:rail_switch_medium");
    }

    private static Turn turn_MEDIUM_LEFT_TURN_0() {
        return new Turn(new int[] {0, 0, 1, 1, 2}, new int[] {0, 1, 1, 2, 2}, 2.5, 3, 0,
                0, false, false, 3, 3, 3,
                TrackType.MEDIUM_LEFT_TURN, "traincraft:rail_turn_medium");
    }

    private static Turn turn_MEDIUM_LEFT_TURN_1() {
        return new Turn(new int[] {0, -1, -1, -2, -2}, new int[] {0, 0, 1, 1, 2}, 2.5, 1, 3,
                1, false, false, 0, -3, 3,
                TrackType.MEDIUM_LEFT_TURN, "traincraft:rail_turn_medium");
    }

    private static Turn turn_MEDIUM_LEFT_TURN_2() {
        return new Turn(new int[] {0, 0, -1, -1, -2}, new int[] {0, -1, -1, -2, -2}, 2.5, -2, 1,
                2, false, false, 1, -3, -3,
                TrackType.MEDIUM_LEFT_TURN, "traincraft:rail_turn_medium");
    }

    private static Turn turn_MEDIUM_LEFT_TURN_3() {
        return new Turn(new int[] {0, 1, 1, 2, 2}, new int[] {0, 0, -1, -1, -2}, 2.5, 0, -2,
                3, false, false, 2, 3, -3,
                TrackType.MEDIUM_LEFT_TURN, "traincraft:rail_turn_medium");
    }

    private static Turn turn_MEDIUM_RIGHT_SWITCH_0() {
        return new Turn(new int[] {-1, -1, -2}, new int[] {2, 3, 3}, 2.5, -2, 1,
                0, true, true, 1, -3, 3,
                TrackType.MEDIUM_RIGHT_TURN, "traincraft:rail_switch_medium");
    }

    private static Turn turn_MEDIUM_RIGHT_SWITCH_1() {
        return new Turn(new int[] {-2, -3, -3}, new int[] {-1, -1, -2}, 2.5, 0, -2,
                1, true, true, 2, -3, -3,
                TrackType.MEDIUM_RIGHT_TURN, "traincraft:rail_switch_medium");
    }

    private static Turn turn_MEDIUM_RIGHT_SWITCH_2() {
        return new Turn(new int[] {1, 1, 2}, new int[] {-2, -3, -3}, 2.5, 3, 0,
                2, true, true, 1, 3, -3,
                TrackType.MEDIUM_RIGHT_TURN, "traincraft:rail_switch_medium");
    }

    private static Turn turn_MEDIUM_RIGHT_SWITCH_3() {
        return new Turn(new int[] {2, 3, 3}, new int[] {1, 1, 2}, 2.5, 1, 3,
                3, true, true, 0, 3, 3,
                TrackType.MEDIUM_RIGHT_TURN, "traincraft:rail_switch_medium");
    }

    private static Turn turn_MEDIUM_RIGHT_TURN_0() {
        return new Turn(new int[] {0, 0, -1, -1, -2}, new int[] {0, 1, 1, 2, 2}, 2.5, -2, 0,
                0, false, false, 1, -3, 3,
                TrackType.MEDIUM_RIGHT_TURN, "traincraft:rail_turn_medium");
    }

    private static Turn turn_MEDIUM_RIGHT_TURN_1() {
        return new Turn(new int[] {0, -1, -1, -2, -2}, new int[] {0, 0, -1, -1, -2}, 2.5, 1, -2,
                1, false, false, 2, -3, -3,
                TrackType.MEDIUM_RIGHT_TURN, "traincraft:rail_turn_medium");
    }

    private static Turn turn_MEDIUM_RIGHT_TURN_2() {
        return new Turn(new int[] {0, 0, 1, 1, 2}, new int[] {0, -1, -1, -2, -2}, 2.5, 3, 1,
                2, false, false, 1, 3, -3,
                TrackType.MEDIUM_RIGHT_TURN, "traincraft:rail_turn_medium");
    }

    private static Turn turn_MEDIUM_RIGHT_TURN_3() {
        return new Turn(new int[] {0, 1, 1, 2, 2}, new int[] {0, 0, 1, 1, 2}, 2.5, 0, 3,
                3, false, false, 0, 3, 3,
                TrackType.MEDIUM_RIGHT_TURN, "traincraft:rail_turn_medium");
    }

    private static Turn turn_VERY_LARGE_LEFT_TURN_0() {
        return new Turn(new int[] {0, 0, 0, 1, 0, 1, 0, 1, 2, 1, 2, 2, 3, 3, 4, 4, 5, 5, 5, 6, 6, 7, 7, 8, 9}, new int[] {0, 1, 2, 2, 3, 3, 4, 4, 4, 5, 5, 6, 6, 7, 7, 8, 7, 8, 9, 8, 9, 8, 9, 9, 9}, 9.5, 10, 0,
                0, false, false, 1, 10, 10,
                TrackType.VERY_LARGE_LEFT_TURN, "traincraft:rail_turn_very_large");
    }

    private static Turn turn_VERY_LARGE_LEFT_TURN_1() {
        return new Turn(new int[] {0, -1, -2, -2, -3, -3, -4, -4, -4, -5, -5, -6, -6, -7, -7, -8, -7, -8, -9, -8, -9, -8, -9, -9, -9}, new int[] {0, 0, 0, 1, 0, 1, 0, 1, 2, 1, 2, 2, 3, 3, 4, 4, 5, 5, 5, 6, 6, 7, 7, 8, 9}, 9.5, 0, -9,
                1, false, false, 0, 10, -10,
                TrackType.VERY_LARGE_LEFT_TURN, "traincraft:rail_turn_very_large");
    }

    private static Turn turn_VERY_LARGE_LEFT_TURN_2() {
        return new Turn(new int[] {0, 0, 0, -1, 0, -1, 0, -1, -2, -1, -2, -2, -3, -3, -4, -5, -4, -5, -5, -6, -6, -7, -7, -8, -9}, new int[] {0, -1, -2, -2, -3, -3, -4, -4, -4, -5, -5, -6, -6, -7, -7, -7, -8, -8, -9, -8, -9, -8, -9, -9, -9}, 9.5, -9, 1,
                2, false, false, 1, -10, -10,
                TrackType.VERY_LARGE_LEFT_TURN, "traincraft:rail_turn_very_large");
    }

    private static Turn turn_VERY_LARGE_LEFT_TURN_3() {
        return new Turn(new int[] {0, 1, 2, 2, 3, 3, 4, 4, 4, 5, 5, 6, 6, 7, 7, 8, 7, 8, 9, 8, 9, 8, 9, 9, 9}, new int[] {0, 0, 0, -1, 0, -1, 0, -1, -2, -1, -2, -2, -3, -3, -4, -4, -5, -5, -5, -6, -6, -7, -7, -8, -9}, 9.5, 0, -9,
                3, false, false, 0, 10, -10,
                TrackType.VERY_LARGE_LEFT_TURN, "traincraft:rail_turn_very_large");
    }

    private static Turn turn_VERY_LARGE_RIGHT_TURN_0() {
        return new Turn(new int[] {0, 0, 0, -1, 0, -1, 0, -1, -2, -1, -2, -2, -3, -3, -4, -5, -4, -5, -5, -6, -6, -7, -7, -8, -9}, new int[] {0, 1, 2, 2, 3, 3, 4, 4, 4, 5, 5, 6, 6, 7, 7, 7, 8, 8, 9, 8, 9, 8, 9, 9, 9}, 9.5, -9, 0,
                0, false, false, 1, -10, 10,
                TrackType.VERY_LARGE_RIGHT_TURN, "traincraft:rail_turn_very_large");
    }

    private static Turn turn_VERY_LARGE_RIGHT_TURN_1() {
        return new Turn(new int[] {0, -1, -2, -2, -3, -3, -4, -4, -4, -5, -5, -6, -6, -7, -7, -8, -7, -8, -9, -8, -9, -8, -9, -9, -9}, new int[] {0, 0, 0, -1, 0, -1, 0, -1, -2, -1, -2, -2, -3, -3, -4, -4, -5, -5, -5, -6, -6, -7, -7, -8, -9}, 9.5, 0, 10,
                1, false, false, 0, 10, 10,
                TrackType.VERY_LARGE_RIGHT_TURN, "traincraft:rail_turn_very_large");
    }

    private static Turn turn_VERY_LARGE_RIGHT_TURN_2() {
        return new Turn(new int[] {0, 0, 0, 1, 0, 1, 0, 1, 1, 2, 2, 2, 3, 3, 4, 4, 5, 5, 5, 6, 6, 7, 7, 8, 9}, new int[] {0, -1, -2, -2, -3, -3, -4, -4, -5, -4, -5, -6, -6, -7, -7, -8, -7, -8, -9, -8, -9, -8, -9, -9, -9}, 9.5, -9, 0,
                2, false, false, 1, -10, 10,
                TrackType.VERY_LARGE_RIGHT_TURN, "traincraft:rail_turn_very_large");
    }

    private static Turn turn_VERY_LARGE_RIGHT_TURN_3() {
        return new Turn(new int[] {0, 1, 2, 2, 3, 3, 4, 4, 4, 5, 5, 6, 6, 7, 7, 8, 7, 8, 9, 8, 9, 8, 9, 9, 9}, new int[] {0, 0, 0, 1, 0, 1, 0, 1, 2, 1, 2, 2, 3, 3, 4, 4, 5, 5, 5, 6, 6, 7, 7, 8, 9}, 9.5, 0, 10,
                3, false, false, 0, 10, 10,
                TrackType.VERY_LARGE_RIGHT_TURN, "traincraft:rail_turn_very_large");
    }

    private static Single s(int dx, int dz, double dcx, double dcz, double r,
            TrackType type, boolean selfType, boolean model, int linkDx, int linkDz,
            boolean mod) {
        return new Single(dx, dz, dcx, dcz, r, type, selfType, model, linkDx, linkDz, mod);
    }

    private static Single[] singles_LARGE_LEFT_SWITCH_0() {
        return new Single[] {
            s(0, 1, 5, 1, 4.5, null, true, true, 1, 2, false),
            s(0, 2, 5, 1, 4.5, TrackType.SMALL_STRAIGHT, false, false, 1, 2, true),
            s(0, 3, 5, 1, 4.5, TrackType.SMALL_STRAIGHT, false, false, 1, 2, true),
            s(0, 4, 0, 0, 0, TrackType.SMALL_STRAIGHT, false, false, 1, 2, false),
            s(0, 5, 0, 0, 0, TrackType.SMALL_STRAIGHT, false, true, 1, 2, false),
        };
    }

    private static Single[] singles_LARGE_LEFT_SWITCH_1() {
        return new Single[] {
            s(-1, 0, 0, 5, 4.5, null, true, true, -2, 1, false),
            s(-2, 0, 0, 5, 4.5, TrackType.SMALL_STRAIGHT, false, false, -2, 1, true),
            s(-3, 0, 0, 5, 4.5, TrackType.SMALL_STRAIGHT, false, false, -2, 1, true),
            s(-4, 0, 0, 0, 0, TrackType.SMALL_STRAIGHT, false, false, -2, 1, false),
            s(-5, 0, 0, 0, 0, TrackType.SMALL_STRAIGHT, false, true, -2, 1, false),
        };
    }

    private static Single[] singles_LARGE_LEFT_SWITCH_2() {
        return new Single[] {
            s(0, -1, -4, 0, 4.5, null, true, true, -1, -2, false),
            s(0, -2, -4, 0, 4.5, TrackType.SMALL_STRAIGHT, false, false, -1, -2, true),
            s(0, -3, -4, 0, 4.5, TrackType.SMALL_STRAIGHT, false, false, -1, -2, true),
            s(0, -4, 0, 0, 0, TrackType.SMALL_STRAIGHT, false, false, -1, -2, false),
            s(0, -5, 0, 0, 0, TrackType.SMALL_STRAIGHT, false, true, -1, -2, false),
        };
    }

    private static Single[] singles_LARGE_LEFT_SWITCH_3() {
        return new Single[] {
            s(1, 0, 1, -4, 4.5, null, true, true, 2, -1, false),
            s(2, 0, 1, -4, 4.5, TrackType.SMALL_STRAIGHT, false, false, 2, -1, true),
            s(3, 0, 1, -4, 4.5, TrackType.SMALL_STRAIGHT, false, false, 2, -1, true),
            s(4, 0, 0, 0, 0, TrackType.SMALL_STRAIGHT, false, true, 2, -1, false),
        };
    }

    private static Single[] singles_LARGE_RIGHT_SWITCH_0() {
        return new Single[] {
            s(0, 1, -4, 1, 4.5, null, true, true, -1, 2, false),
            s(0, 2, -4, 1, 4.5, TrackType.SMALL_STRAIGHT, false, false, -1, 2, true),
            s(0, 3, -4, 1, 4.5, TrackType.SMALL_STRAIGHT, false, false, -1, 2, true),
            s(0, 4, 0, 0, 0, TrackType.SMALL_STRAIGHT, false, false, -1, 2, false),
            s(0, 5, 0, 0, 0, TrackType.SMALL_STRAIGHT, false, true, -1, 2, false),
        };
    }

    private static Single[] singles_LARGE_RIGHT_SWITCH_1() {
        return new Single[] {
            s(-1, 0, 0, -4, 4.5, null, true, true, -2, -1, false),
            s(-2, 0, 0, -4, 4.5, TrackType.SMALL_STRAIGHT, false, false, -2, -1, true),
            s(-3, 0, 0, -4, 4.5, TrackType.SMALL_STRAIGHT, false, false, -2, -1, true),
            s(-4, 0, 0, 0, 0, TrackType.SMALL_STRAIGHT, false, false, -2, -1, false),
            s(-5, 0, 0, 0, 0, TrackType.SMALL_STRAIGHT, false, true, -2, -1, false),
        };
    }

    private static Single[] singles_LARGE_RIGHT_SWITCH_2() {
        return new Single[] {
            s(0, -1, 5, 0, 4.5, null, true, true, 1, -2, false),
            s(0, -2, 5, 0, 4.5, TrackType.SMALL_STRAIGHT, false, false, 1, -2, true),
            s(0, -3, 5, 0, 4.5, TrackType.SMALL_STRAIGHT, false, false, 1, -2, true),
            s(0, -4, 0, 0, 0, TrackType.SMALL_STRAIGHT, false, false, 1, -2, false),
            s(0, -5, 0, 0, 0, TrackType.SMALL_STRAIGHT, false, true, 1, -2, false),
        };
    }

    private static Single[] singles_LARGE_RIGHT_SWITCH_3() {
        return new Single[] {
            s(1, 0, 1, 5, 4.5, null, true, true, 2, 1, false),
            s(2, 0, 1, 5, 4.5, TrackType.SMALL_STRAIGHT, false, false, 2, 1, true),
            s(3, 0, 1, 5, 4.5, TrackType.SMALL_STRAIGHT, false, false, 2, 1, true),
            s(4, 0, 0, 0, 0, TrackType.SMALL_STRAIGHT, false, false, 2, 1, false),
            s(5, 0, 0, 0, 0, TrackType.SMALL_STRAIGHT, false, true, 2, 1, false),
        };
    }

    private static Single[] singles_MEDIUM_LEFT_SWITCH_0() {
        return new Single[] {
            s(0, 1, 3, 1, 2.5, null, true, true, 1, 2, false),
            s(0, 2, 3, 1, 2.5, TrackType.SMALL_STRAIGHT, false, false, 1, 2, true),
            s(0, 3, 0, 0, 0, TrackType.SMALL_STRAIGHT, false, true, 1, 2, false),
        };
    }

    private static Single[] singles_MEDIUM_LEFT_SWITCH_1() {
        return new Single[] {
            s(-1, 0, 0, 3, 2.5, null, true, true, -2, 1, false),
            s(-2, 0, 0, 3, 2.5, TrackType.SMALL_STRAIGHT, false, false, -2, 1, true),
            s(-3, 0, 0, 0, 0, TrackType.SMALL_STRAIGHT, false, true, -2, 1, false),
        };
    }

    private static Single[] singles_MEDIUM_LEFT_SWITCH_2() {
        return new Single[] {
            s(0, -1, -2, 0, 2.5, null, true, true, -1, -2, false),
            s(0, -2, -2, 0, 2.5, TrackType.SMALL_STRAIGHT, false, false, -1, -2, true),
            s(0, -3, 0, 0, 0, TrackType.SMALL_STRAIGHT, false, true, -1, -2, false),
        };
    }

    private static Single[] singles_MEDIUM_LEFT_SWITCH_3() {
        return new Single[] {
            s(1, 0, 1, -2, 2.5, null, true, true, 2, -1, false),
            s(2, 0, 1, -2, 2.5, TrackType.SMALL_STRAIGHT, false, false, 2, -1, true),
            s(3, 0, 0, 0, 0, TrackType.SMALL_STRAIGHT, false, true, 2, -1, false),
        };
    }

    private static Single[] singles_MEDIUM_RIGHT_SWITCH_0() {
        return new Single[] {
            s(0, 1, -2, 1, 2.5, null, true, true, -1, 2, false),
            s(0, 2, -2, 1, 2.5, TrackType.SMALL_STRAIGHT, false, false, -1, 2, true),
            s(0, 3, 0, 0, 0, TrackType.SMALL_STRAIGHT, false, true, -1, 2, false),
        };
    }

    private static Single[] singles_MEDIUM_RIGHT_SWITCH_1() {
        return new Single[] {
            s(-1, 0, 0, -2, 2.5, null, true, true, -2, -1, false),
            s(-2, 0, 0, -2, 2.5, TrackType.SMALL_STRAIGHT, false, false, -2, -1, true),
            s(-3, 0, 0, 0, 0, TrackType.SMALL_STRAIGHT, false, true, -2, -1, false),
        };
    }

    private static Single[] singles_MEDIUM_RIGHT_SWITCH_2() {
        return new Single[] {
            s(0, -1, 3, 0, 2.5, null, true, true, 1, -2, false),
            s(0, -2, 3, 0, 2.5, TrackType.SMALL_STRAIGHT, false, false, 1, -2, true),
            s(0, -3, 0, 0, 0, TrackType.SMALL_STRAIGHT, false, true, 1, -2, false),
        };
    }

    private static Single[] singles_MEDIUM_RIGHT_SWITCH_3() {
        return new Single[] {
            s(1, 0, 1, 3, 2.5, null, true, true, 2, 1, false),
            s(2, 0, 1, 3, 2.5, TrackType.SMALL_STRAIGHT, false, false, 2, 1, true),
            s(3, 0, 0, 0, 0, TrackType.SMALL_STRAIGHT, false, true, 2, 1, false),
        };
    }

    private static Turn[] pturns_MEDIUM_LEFT_PARALLEL_SWITCH_0() {
        return new Turn[] {
            new Turn(new int[] {1, 1, 1, 1}, new int[] {3, 2, 4, 5}, 8.5, 9, 0.5,
                    0, true, true, 0, 0, 10,
                    TrackType.MEDIUM_LEFT_TURN, "traincraft:rail_switch_parallel"),
            new Turn(new int[] {2, 2, 2, 2, 2, 3, 3, 3, 3}, new int[] {4, 5, 6, 7, 8, 6, 7, 8, 9}, 8.5, -5, 10,
                    3, false, true, 0, 3, 10,
                    TrackType.MEDIUM_RIGHT_TURN, null),
        };
    }

    private static Single[] psingles_MEDIUM_LEFT_PARALLEL_SWITCH_0() {
        List<Single> out = new ArrayList<>();
        out.add(s(0, 1, 9, 0.5, 8.5, null, true, true, 1, 3, false));
        out.add(s(0, 2, 9, 0.5, 8.5, TrackType.SMALL_STRAIGHT, false, false, 1, 3, true));
        out.add(s(0, 3, 9, 0.5, 8.5, TrackType.SMALL_STRAIGHT, false, false, 1, 3, true));
        out.add(s(0, 4, 0, 0, 0, TrackType.SMALL_STRAIGHT, false, false, 1, 3, false));
        for (int straight = 5; straight < 10; straight++) {
            out.add(s(0, straight, 0, 0, 0, TrackType.SMALL_STRAIGHT, false, true, 1, 3, false));
        }
        return out.toArray(new Single[0]);
    }

    private static Turn[] pturns_MEDIUM_LEFT_PARALLEL_SWITCH_1() {
        return new Turn[] {
            new Turn(new int[] {-3, -2, -4, -5}, new int[] {1, 1, 1, 1}, 8.5, 0.5, 9,
                    1, true, true, 1, -10, 0,
                    TrackType.MEDIUM_LEFT_TURN, "traincraft:rail_switch_parallel"),
            new Turn(new int[] {-4, -5, -6, -7, -8, -6, -7, -8, -9}, new int[] {2, 2, 2, 2, 2, 3, 3, 3, 3}, 8.5, -9, -5,
                    0, false, true, 1, -10, 3,
                    TrackType.MEDIUM_RIGHT_TURN, null),
        };
    }

    private static Single[] psingles_MEDIUM_LEFT_PARALLEL_SWITCH_1() {
        List<Single> out = new ArrayList<>();
        out.add(s(-1, 0, 0.5, 9, 8.5, null, true, true, -3, 1, false));
        out.add(s(-2, 0, 0.5, 9, 8.5, TrackType.SMALL_STRAIGHT, false, false, -3, 1, true));
        out.add(s(-3, 0, 0.5, 9, 8.5, TrackType.SMALL_STRAIGHT, false, false, -3, 1, true));
        out.add(s(-4, 0, 0, 0, 0, TrackType.SMALL_STRAIGHT, false, false, -3, 1, false));
        for (int straight = 5; straight < 10; straight++) {
            out.add(s(-straight, 0, 0, 0, 0, TrackType.SMALL_STRAIGHT, false, true, -3, 1, false));
        }
        return out.toArray(new Single[0]);
    }

    private static Turn[] pturns_MEDIUM_LEFT_PARALLEL_SWITCH_2() {
        return new Turn[] {
            new Turn(new int[] {-1, -1, -1, -1}, new int[] {-3, -2, -4, -5}, 8.5, -8, 0.5,
                    2, true, true, 2, 0, -10,
                    TrackType.MEDIUM_LEFT_TURN, "traincraft:rail_switch_parallel"),
            new Turn(new int[] {-2, -2, -2, -2, -2, -3, -3, -3, -3}, new int[] {-4, -5, -6, -7, -8, -6, -7, -8, -9}, 8.5, 6, -9,
                    1, false, true, 2, -3, -10,
                    TrackType.MEDIUM_RIGHT_TURN, null),
        };
    }

    private static Single[] psingles_MEDIUM_LEFT_PARALLEL_SWITCH_2() {
        List<Single> out = new ArrayList<>();
        out.add(s(0, -1, -8, 0.5, 8.5, null, true, true, -1, -3, false));
        out.add(s(0, -2, -8, 0.5, 8.5, TrackType.SMALL_STRAIGHT, false, false, -1, -3, true));
        out.add(s(0, -3, -8, 0.5, 8.5, TrackType.SMALL_STRAIGHT, false, false, -1, -3, true));
        out.add(s(0, -4, 0, 0, 0, TrackType.SMALL_STRAIGHT, false, false, -1, -3, false));
        for (int straight = 5; straight < 10; straight++) {
            out.add(s(0, -straight, 0, 0, 0, TrackType.SMALL_STRAIGHT, false, true, -1, -3, false));
        }
        return out.toArray(new Single[0]);
    }

    private static Turn[] pturns_MEDIUM_LEFT_PARALLEL_SWITCH_3() {
        return new Turn[] {
            new Turn(new int[] {3, 2, 4, 5}, new int[] {-1, -1, -1, -1}, 8.5, 0.5, -8,
                    3, true, true, 3, 10, 0,
                    TrackType.MEDIUM_LEFT_TURN, "traincraft:rail_switch_parallel"),
            new Turn(new int[] {4, 5, 6, 7, 8, 6, 7, 8, 9}, new int[] {-2, -2, -2, -2, -2, -3, -3, -3, -3}, 8.5, 10, 6,
                    2, false, true, 3, 10, -3,
                    TrackType.MEDIUM_RIGHT_TURN, null),
        };
    }

    private static Single[] psingles_MEDIUM_LEFT_PARALLEL_SWITCH_3() {
        List<Single> out = new ArrayList<>();
        out.add(s(1, 0, 0.5, -8, 8.5, null, true, true, 3, -1, false));
        out.add(s(2, 0, 0.5, -8, 8.5, TrackType.SMALL_STRAIGHT, false, false, 3, -1, true));
        out.add(s(3, 0, 0.5, -8, 8.5, TrackType.SMALL_STRAIGHT, false, false, 3, -1, true));
        out.add(s(4, 0, 0, 0, 0, TrackType.SMALL_STRAIGHT, false, false, 3, -1, false));
        for (int straight = 5; straight < 10; straight++) {
            out.add(s(straight, 0, 0, 0, 0, TrackType.SMALL_STRAIGHT, false, true, 3, -1, false));
        }
        return out.toArray(new Single[0]);
    }

    private static Turn[] pturns_MEDIUM_RIGHT_PARALLEL_SWITCH_0() {
        return new Turn[] {
            new Turn(new int[] {-1, -1, -1, -1}, new int[] {3, 2, 4, 5}, 8.5, -8, 0.5,
                    0, true, true, 0, 0, 10,
                    TrackType.MEDIUM_RIGHT_TURN, "traincraft:rail_switch_parallel"),
            new Turn(new int[] {-2, -2, -2, -2, -2, -3, -3, -3, -3}, new int[] {4, 5, 6, 7, 8, 6, 7, 8, 9}, 8.5, 6, 10,
                    1, false, true, 0, -3, 10,
                    TrackType.MEDIUM_LEFT_TURN, null),
        };
    }

    private static Single[] psingles_MEDIUM_RIGHT_PARALLEL_SWITCH_0() {
        List<Single> out = new ArrayList<>();
        out.add(s(0, 1, -8, 0.5, 8.5, null, true, true, -1, 3, false));
        out.add(s(0, 2, -8, 0.5, 8.5, TrackType.SMALL_STRAIGHT, false, false, -1, 3, true));
        out.add(s(0, 3, -8, 0.5, 8.5, TrackType.SMALL_STRAIGHT, false, false, -1, 3, true));
        out.add(s(0, 4, 0, 0, 0, TrackType.SMALL_STRAIGHT, false, false, -1, 3, false));
        for (int straight = 5; straight < 10; straight++) {
            out.add(s(0, straight, 0, 0, 0, TrackType.SMALL_STRAIGHT, false, true, -1, 3, false));
        }
        return out.toArray(new Single[0]);
    }

    private static Turn[] pturns_MEDIUM_RIGHT_PARALLEL_SWITCH_1() {
        return new Turn[] {
            new Turn(new int[] {-3, -2, -4, -5}, new int[] {-1, -1, -1, -1}, 8.5, 0.5, -8,
                    1, true, true, 1, -10, 0,
                    TrackType.MEDIUM_RIGHT_TURN, "traincraft:rail_switch_parallel"),
            new Turn(new int[] {-4, -5, -6, -7, -8, -6, -7, -8, -9}, new int[] {-2, -2, -2, -2, -2, -3, -3, -3, -3}, 8.5, -9, 6,
                    2, false, true, 1, -10, -3,
                    TrackType.MEDIUM_LEFT_TURN, null),
        };
    }

    private static Single[] psingles_MEDIUM_RIGHT_PARALLEL_SWITCH_1() {
        List<Single> out = new ArrayList<>();
        out.add(s(-1, 0, 0.5, -8, 8.5, null, true, true, -3, -1, false));
        out.add(s(-2, 0, 0.5, -8, 8.5, TrackType.SMALL_STRAIGHT, false, false, -3, -1, true));
        out.add(s(-3, 0, 0.5, -8, 8.5, TrackType.SMALL_STRAIGHT, false, false, -3, -1, true));
        out.add(s(-4, 0, 0, 0, 0, TrackType.SMALL_STRAIGHT, false, false, -3, -1, false));
        for (int straight = 5; straight < 10; straight++) {
            out.add(s(-straight, 0, 0, 0, 0, TrackType.SMALL_STRAIGHT, false, true, -3, -1, false));
        }
        return out.toArray(new Single[0]);
    }

    private static Turn[] pturns_MEDIUM_RIGHT_PARALLEL_SWITCH_2() {
        return new Turn[] {
            new Turn(new int[] {1, 1, 1, 1}, new int[] {-3, -2, -4, -5}, 8.5, 9, 0.5,
                    2, true, true, 2, 0, -10,
                    TrackType.MEDIUM_RIGHT_TURN, "traincraft:rail_switch_parallel"),
            new Turn(new int[] {2, 2, 2, 2, 2, 3, 3, 3, 3}, new int[] {-4, -5, -6, -7, -8, -6, -7, -8, -9}, 8.5, -5, -9,
                    3, false, true, 2, 3, -10,
                    TrackType.MEDIUM_LEFT_TURN, null),
        };
    }

    private static Single[] psingles_MEDIUM_RIGHT_PARALLEL_SWITCH_2() {
        List<Single> out = new ArrayList<>();
        out.add(s(0, -1, 9, 0.5, 8.5, null, true, true, 1, -3, false));
        out.add(s(0, -2, 9, 0.5, 8.5, TrackType.SMALL_STRAIGHT, false, false, 1, -3, true));
        out.add(s(0, -3, 9, 0.5, 8.5, TrackType.SMALL_STRAIGHT, false, false, 1, -3, true));
        out.add(s(0, -4, 0, 0, 0, TrackType.SMALL_STRAIGHT, false, false, 1, -3, false));
        for (int straight = 5; straight < 10; straight++) {
            out.add(s(0, -straight, 0, 0, 0, TrackType.SMALL_STRAIGHT, false, true, 1, -3, false));
        }
        return out.toArray(new Single[0]);
    }

    private static Turn[] pturns_MEDIUM_RIGHT_PARALLEL_SWITCH_3() {
        return new Turn[] {
            new Turn(new int[] {3, 2, 4, 5}, new int[] {1, 1, 1, 1}, 8.5, 0.5, 9,
                    3, true, true, 3, 10, 0,
                    TrackType.MEDIUM_RIGHT_TURN, "traincraft:rail_switch_parallel"),
            new Turn(new int[] {4, 5, 6, 7, 8, 6, 7, 8, 9}, new int[] {2, 2, 2, 2, 2, 3, 3, 3, 3}, 8.5, 10, -5,
                    0, false, true, 3, 10, 3,
                    TrackType.MEDIUM_LEFT_TURN, null),
        };
    }

    private static Single[] psingles_MEDIUM_RIGHT_PARALLEL_SWITCH_3() {
        List<Single> out = new ArrayList<>();
        out.add(s(1, 0, 0.5, 9, 8.5, null, true, true, 3, 1, false));
        out.add(s(2, 0, 0.5, 9, 8.5, TrackType.SMALL_STRAIGHT, false, false, 3, 1, true));
        out.add(s(3, 0, 0.5, 9, 8.5, TrackType.SMALL_STRAIGHT, false, false, 3, 1, true));
        out.add(s(4, 0, 0, 0, 0, TrackType.SMALL_STRAIGHT, false, false, 3, 1, false));
        for (int straight = 5; straight < 10; straight++) {
            out.add(s(straight, 0, 0, 0, 0, TrackType.SMALL_STRAIGHT, false, true, 3, 1, false));
        }
        return out.toArray(new Single[0]);
    }

    public record Layout(Turn[] turns, Single[] singles) {
    }

    /** Verbatim layout for a resolved turn/switch/parallel type + facing. */
    public static Layout layoutFor(TrackType type, int facing) {
        if (type == TrackType.MEDIUM_RIGHT_TURN && facing == 0) {
            return new Layout(new Turn[] { turn_MEDIUM_RIGHT_TURN_0() }, new Single[0]);
        }
        if (type == TrackType.MEDIUM_RIGHT_TURN && facing == 1) {
            return new Layout(new Turn[] { turn_MEDIUM_RIGHT_TURN_1() }, new Single[0]);
        }
        if (type == TrackType.MEDIUM_RIGHT_TURN && facing == 2) {
            return new Layout(new Turn[] { turn_MEDIUM_RIGHT_TURN_2() }, new Single[0]);
        }
        if (type == TrackType.MEDIUM_RIGHT_TURN && facing == 3) {
            return new Layout(new Turn[] { turn_MEDIUM_RIGHT_TURN_3() }, new Single[0]);
        }
        if (type == TrackType.MEDIUM_LEFT_TURN && facing == 0) {
            return new Layout(new Turn[] { turn_MEDIUM_LEFT_TURN_0() }, new Single[0]);
        }
        if (type == TrackType.MEDIUM_LEFT_TURN && facing == 1) {
            return new Layout(new Turn[] { turn_MEDIUM_LEFT_TURN_1() }, new Single[0]);
        }
        if (type == TrackType.MEDIUM_LEFT_TURN && facing == 2) {
            return new Layout(new Turn[] { turn_MEDIUM_LEFT_TURN_2() }, new Single[0]);
        }
        if (type == TrackType.MEDIUM_LEFT_TURN && facing == 3) {
            return new Layout(new Turn[] { turn_MEDIUM_LEFT_TURN_3() }, new Single[0]);
        }
        if (type == TrackType.LARGE_RIGHT_TURN && facing == 0) {
            return new Layout(new Turn[] { turn_LARGE_RIGHT_TURN_0() }, new Single[0]);
        }
        if (type == TrackType.LARGE_RIGHT_TURN && facing == 1) {
            return new Layout(new Turn[] { turn_LARGE_RIGHT_TURN_1() }, new Single[0]);
        }
        if (type == TrackType.LARGE_RIGHT_TURN && facing == 2) {
            return new Layout(new Turn[] { turn_LARGE_RIGHT_TURN_2() }, new Single[0]);
        }
        if (type == TrackType.LARGE_RIGHT_TURN && facing == 3) {
            return new Layout(new Turn[] { turn_LARGE_RIGHT_TURN_3() }, new Single[0]);
        }
        if (type == TrackType.LARGE_LEFT_TURN && facing == 0) {
            return new Layout(new Turn[] { turn_LARGE_LEFT_TURN_0() }, new Single[0]);
        }
        if (type == TrackType.LARGE_LEFT_TURN && facing == 1) {
            return new Layout(new Turn[] { turn_LARGE_LEFT_TURN_1() }, new Single[0]);
        }
        if (type == TrackType.LARGE_LEFT_TURN && facing == 2) {
            return new Layout(new Turn[] { turn_LARGE_LEFT_TURN_2() }, new Single[0]);
        }
        if (type == TrackType.LARGE_LEFT_TURN && facing == 3) {
            return new Layout(new Turn[] { turn_LARGE_LEFT_TURN_3() }, new Single[0]);
        }
        if (type == TrackType.VERY_LARGE_RIGHT_TURN && facing == 0) {
            return new Layout(new Turn[] { turn_VERY_LARGE_RIGHT_TURN_0() }, new Single[0]);
        }
        if (type == TrackType.VERY_LARGE_RIGHT_TURN && facing == 1) {
            return new Layout(new Turn[] { turn_VERY_LARGE_RIGHT_TURN_1() }, new Single[0]);
        }
        if (type == TrackType.VERY_LARGE_RIGHT_TURN && facing == 2) {
            return new Layout(new Turn[] { turn_VERY_LARGE_RIGHT_TURN_2() }, new Single[0]);
        }
        if (type == TrackType.VERY_LARGE_RIGHT_TURN && facing == 3) {
            return new Layout(new Turn[] { turn_VERY_LARGE_RIGHT_TURN_3() }, new Single[0]);
        }
        if (type == TrackType.VERY_LARGE_LEFT_TURN && facing == 0) {
            return new Layout(new Turn[] { turn_VERY_LARGE_LEFT_TURN_0() }, new Single[0]);
        }
        if (type == TrackType.VERY_LARGE_LEFT_TURN && facing == 1) {
            return new Layout(new Turn[] { turn_VERY_LARGE_LEFT_TURN_1() }, new Single[0]);
        }
        if (type == TrackType.VERY_LARGE_LEFT_TURN && facing == 2) {
            return new Layout(new Turn[] { turn_VERY_LARGE_LEFT_TURN_2() }, new Single[0]);
        }
        if (type == TrackType.VERY_LARGE_LEFT_TURN && facing == 3) {
            return new Layout(new Turn[] { turn_VERY_LARGE_LEFT_TURN_3() }, new Single[0]);
        }
        if (type == TrackType.MEDIUM_RIGHT_SWITCH && facing == 0) {
            return new Layout(new Turn[] { turn_MEDIUM_RIGHT_SWITCH_0() }, singles_MEDIUM_RIGHT_SWITCH_0());
        }
        if (type == TrackType.MEDIUM_RIGHT_SWITCH && facing == 1) {
            return new Layout(new Turn[] { turn_MEDIUM_RIGHT_SWITCH_1() }, singles_MEDIUM_RIGHT_SWITCH_1());
        }
        if (type == TrackType.MEDIUM_RIGHT_SWITCH && facing == 2) {
            return new Layout(new Turn[] { turn_MEDIUM_RIGHT_SWITCH_2() }, singles_MEDIUM_RIGHT_SWITCH_2());
        }
        if (type == TrackType.MEDIUM_RIGHT_SWITCH && facing == 3) {
            return new Layout(new Turn[] { turn_MEDIUM_RIGHT_SWITCH_3() }, singles_MEDIUM_RIGHT_SWITCH_3());
        }
        if (type == TrackType.MEDIUM_LEFT_SWITCH && facing == 0) {
            return new Layout(new Turn[] { turn_MEDIUM_LEFT_SWITCH_0() }, singles_MEDIUM_LEFT_SWITCH_0());
        }
        if (type == TrackType.MEDIUM_LEFT_SWITCH && facing == 1) {
            return new Layout(new Turn[] { turn_MEDIUM_LEFT_SWITCH_1() }, singles_MEDIUM_LEFT_SWITCH_1());
        }
        if (type == TrackType.MEDIUM_LEFT_SWITCH && facing == 2) {
            return new Layout(new Turn[] { turn_MEDIUM_LEFT_SWITCH_2() }, singles_MEDIUM_LEFT_SWITCH_2());
        }
        if (type == TrackType.MEDIUM_LEFT_SWITCH && facing == 3) {
            return new Layout(new Turn[] { turn_MEDIUM_LEFT_SWITCH_3() }, singles_MEDIUM_LEFT_SWITCH_3());
        }
        if (type == TrackType.LARGE_RIGHT_SWITCH && facing == 0) {
            return new Layout(new Turn[] { turn_LARGE_RIGHT_SWITCH_0() }, singles_LARGE_RIGHT_SWITCH_0());
        }
        if (type == TrackType.LARGE_RIGHT_SWITCH && facing == 1) {
            return new Layout(new Turn[] { turn_LARGE_RIGHT_SWITCH_1() }, singles_LARGE_RIGHT_SWITCH_1());
        }
        if (type == TrackType.LARGE_RIGHT_SWITCH && facing == 2) {
            return new Layout(new Turn[] { turn_LARGE_RIGHT_SWITCH_2() }, singles_LARGE_RIGHT_SWITCH_2());
        }
        if (type == TrackType.LARGE_RIGHT_SWITCH && facing == 3) {
            return new Layout(new Turn[] { turn_LARGE_RIGHT_SWITCH_3() }, singles_LARGE_RIGHT_SWITCH_3());
        }
        if (type == TrackType.LARGE_LEFT_SWITCH && facing == 0) {
            return new Layout(new Turn[] { turn_LARGE_LEFT_SWITCH_0() }, singles_LARGE_LEFT_SWITCH_0());
        }
        if (type == TrackType.LARGE_LEFT_SWITCH && facing == 1) {
            return new Layout(new Turn[] { turn_LARGE_LEFT_SWITCH_1() }, singles_LARGE_LEFT_SWITCH_1());
        }
        if (type == TrackType.LARGE_LEFT_SWITCH && facing == 2) {
            return new Layout(new Turn[] { turn_LARGE_LEFT_SWITCH_2() }, singles_LARGE_LEFT_SWITCH_2());
        }
        if (type == TrackType.LARGE_LEFT_SWITCH && facing == 3) {
            return new Layout(new Turn[] { turn_LARGE_LEFT_SWITCH_3() }, singles_LARGE_LEFT_SWITCH_3());
        }
        if (type == TrackType.MEDIUM_RIGHT_PARALLEL_SWITCH && facing == 0) {
            return new Layout(pturns_MEDIUM_RIGHT_PARALLEL_SWITCH_0(), psingles_MEDIUM_RIGHT_PARALLEL_SWITCH_0());
        }
        if (type == TrackType.MEDIUM_RIGHT_PARALLEL_SWITCH && facing == 1) {
            return new Layout(pturns_MEDIUM_RIGHT_PARALLEL_SWITCH_1(), psingles_MEDIUM_RIGHT_PARALLEL_SWITCH_1());
        }
        if (type == TrackType.MEDIUM_RIGHT_PARALLEL_SWITCH && facing == 2) {
            return new Layout(pturns_MEDIUM_RIGHT_PARALLEL_SWITCH_2(), psingles_MEDIUM_RIGHT_PARALLEL_SWITCH_2());
        }
        if (type == TrackType.MEDIUM_RIGHT_PARALLEL_SWITCH && facing == 3) {
            return new Layout(pturns_MEDIUM_RIGHT_PARALLEL_SWITCH_3(), psingles_MEDIUM_RIGHT_PARALLEL_SWITCH_3());
        }
        if (type == TrackType.MEDIUM_LEFT_PARALLEL_SWITCH && facing == 0) {
            return new Layout(pturns_MEDIUM_LEFT_PARALLEL_SWITCH_0(), psingles_MEDIUM_LEFT_PARALLEL_SWITCH_0());
        }
        if (type == TrackType.MEDIUM_LEFT_PARALLEL_SWITCH && facing == 1) {
            return new Layout(pturns_MEDIUM_LEFT_PARALLEL_SWITCH_1(), psingles_MEDIUM_LEFT_PARALLEL_SWITCH_1());
        }
        if (type == TrackType.MEDIUM_LEFT_PARALLEL_SWITCH && facing == 2) {
            return new Layout(pturns_MEDIUM_LEFT_PARALLEL_SWITCH_2(), psingles_MEDIUM_LEFT_PARALLEL_SWITCH_2());
        }
        if (type == TrackType.MEDIUM_LEFT_PARALLEL_SWITCH && facing == 3) {
            return new Layout(pturns_MEDIUM_LEFT_PARALLEL_SWITCH_3(), psingles_MEDIUM_LEFT_PARALLEL_SWITCH_3());
        }
        return null;
    }
}
