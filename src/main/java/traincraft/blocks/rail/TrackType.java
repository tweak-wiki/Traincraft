/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.blocks.rail;

import net.minecraft.util.StringRepresentable;

/**
 * tcRail track types. Labels are the upstream tile type strings verbatim,
 * including the upstream swap where the right medium switch stores
 * {@code MEDIUM_SWITCH} ({@code MEDIUM_SWITCH} stores
 * {@code MEDIUM_RIGHT_SWITCH}).
 */
public enum TrackType implements StringRepresentable {
    MEDIUM_TURN("MEDIUM_TURN", Kind.TURN),
    MEDIUM_RIGHT_TURN("MEDIUM_RIGHT_TURN", Kind.TURN),
    MEDIUM_LEFT_TURN("MEDIUM_LEFT_TURN", Kind.TURN),
    MEDIUM_SWITCH("MEDIUM_RIGHT_SWITCH", Kind.SWITCH),
    MEDIUM_RIGHT_SWITCH("MEDIUM_SWITCH", Kind.SWITCH),
    MEDIUM_LEFT_SWITCH("MEDIUM_LEFT_SWITCH", Kind.SWITCH),
    LARGE_SWITCH("LARGE_SWITCH", Kind.SWITCH),
    LARGE_RIGHT_SWITCH("LARGE_RIGHT_SWITCH", Kind.SWITCH),
    LARGE_LEFT_SWITCH("LARGE_LEFT_SWITCH", Kind.SWITCH),
    MEDIUM_PARALLEL_SWITCH("MEDIUM_PARALLEL_SWITCH", Kind.SWITCH),
    MEDIUM_RIGHT_PARALLEL_SWITCH("MEDIUM_RIGHT_PARALLEL_SWITCH", Kind.SWITCH),
    MEDIUM_LEFT_PARALLEL_SWITCH("MEDIUM_LEFT_PARALLEL_SWITCH", Kind.SWITCH),
    LARGE_TURN("LARGE_TURN", Kind.TURN),
    LARGE_RIGHT_TURN("LARGE_RIGHT_TURN", Kind.TURN),
    LARGE_LEFT_TURN("LARGE_LEFT_TURN", Kind.TURN),
    VERY_LARGE_TURN("VERY_LARGE_TURN", Kind.TURN),
    VERY_LARGE_RIGHT_TURN("VERY_LARGE_RIGHT_TURN", Kind.TURN),
    VERY_LARGE_LEFT_TURN("VERY_LARGE_LEFT_TURN", Kind.TURN),
    LONG_STRAIGHT("LONG_STRAIGHT", Kind.STRAIGHT),
    MEDIUM_STRAIGHT("MEDIUM_STRAIGHT", Kind.STRAIGHT),
    SMALL_STRAIGHT("SMALL_STRAIGHT", Kind.STRAIGHT),
    SMALL_ROAD_CROSSING("SMALL_ROAD_CROSSING", Kind.STRAIGHT),
    SMALL_ROAD_CROSSING_1("SMALL_ROAD_CROSSING_1", Kind.STRAIGHT),
    SMALL_ROAD_CROSSING_2("SMALL_ROAD_CROSSING_2", Kind.STRAIGHT),
    TWO_WAYS_CROSSING("TWO_WAYS_CROSSING", Kind.CROSSING),
    SLOPE_WOOD("SLOPE_WOOD", Kind.SLOPE),
    SLOPE_GRAVEL("SLOPE_GRAVEL", Kind.SLOPE),
    SLOPE_BALLAST("SLOPE_BALLAST", Kind.SLOPE),
    LARGE_SLOPE_WOOD("LARGE_SLOPE_WOOD", Kind.SLOPE),
    LARGE_SLOPE_GRAVEL("LARGE_SLOPE_GRAVEL", Kind.SLOPE),
    LARGE_SLOPE_BALLAST("LARGE_SLOPE_BALLAST", Kind.SLOPE),
    VERY_LARGE_SLOPE_WOOD("VERY_LARGE_SLOPE_WOOD", Kind.SLOPE),
    VERY_LARGE_SLOPE_GRAVEL("VERY_LARGE_SLOPE_GRAVEL", Kind.SLOPE),
    VERY_LARGE_SLOPE_BALLAST("VERY_LARGE_SLOPE_BALLAST", Kind.SLOPE);

    public enum Kind {
        TURN,
        SWITCH,
        STRAIGHT,
        SLOPE,
        CROSSING
    }

    private final String label;
    private final Kind kind;

    TrackType(String label, Kind kind) {
        this.label = label;
        this.kind = kind;
    }

    /** Upstream tile type string. */
    public String label() {
        return this.label;
    }

    public Kind kind() {
        return this.kind;
    }

    public boolean isSwitch() {
        return this.kind == Kind.SWITCH && this != MEDIUM_SWITCH
                && this != LARGE_SWITCH && this != MEDIUM_PARALLEL_SWITCH;
    }

    public static TrackType byLabel(String label) {
        for (TrackType type : values()) {
            if (type.label.equalsIgnoreCase(label)) {
                return type;
            }
        }
        return SMALL_STRAIGHT;
    }

    @Override
    public String getSerializedName() {
        return this.label.toLowerCase(java.util.Locale.ROOT);
    }
}
