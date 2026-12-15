/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.config;

import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * Modern equivalent of 1.7.10's {@code ConfigHandler}: same keys, same
 * defaults, one TOML file. Dropped: {@code DISABLE_FLICKERING} and
 * {@code Force_Texture_Binding} (1.7.10 renderer bugs, obsolete),
 * {@code FIRST_RUN} (write-only upstream).
 */
public class TCConfig {

    public static final ModConfigSpec SPEC;

    public static final ModConfigSpec.BooleanValue ENABLE_SOUNDS;
    public static final ModConfigSpec.BooleanValue ENABLE_FUEL_ORES_SPAWN;
    public static final ModConfigSpec.BooleanValue ENABLE_COPPER_SPAWN;
    public static final ModConfigSpec.BooleanValue ENABLE_ZEPPELIN;
    public static final ModConfigSpec.BooleanValue ENABLE_STEAM_TRAINS;
    public static final ModConfigSpec.BooleanValue ENABLE_DIESEL_TRAINS;
    public static final ModConfigSpec.BooleanValue ENABLE_ELECTRIC_TRAINS;
    public static final ModConfigSpec.BooleanValue ENABLE_TRACKS_BUILDER;
    public static final ModConfigSpec.BooleanValue ENABLE_TENDERS;
    public static final ModConfigSpec.BooleanValue ENABLE_CHUNK_LOADING;
    public static final ModConfigSpec.BooleanValue SHOW_POSSIBLE_TRAINS_COLORS_IN_CHAT;
    public static final ModConfigSpec.BooleanValue REAL_TRAIN_SPEED;
    public static final ModConfigSpec.BooleanValue ENERGYTRACK_USES_RF;
    public static final ModConfigSpec.BooleanValue ENABLE_RETROGEN;
    public static final ModConfigSpec.BooleanValue MAKE_MODPACKS_GREAT_AGAIN;
    public static final ModConfigSpec.IntValue WINDMILL_CHECK_RADIUS;
    public static final ModConfigSpec.BooleanValue DISABLE_JEI_RECIPES;
    public static final ModConfigSpec.BooleanValue DISABLE_TRAIN_WORKBENCH;
    public static final ModConfigSpec.BooleanValue ENABLE_WAGON_REMOVAL_NOTICES;
    public static final ModConfigSpec.BooleanValue ENABLE_TRANSPORT_LOGGING;
    public static final ModConfigSpec.BooleanValue ALLOW_ATO_ON_STEAMERS;
    public static final ModConfigSpec.IntValue TRAINCRAFT_VILLAGER_ID;
    public static final ModConfigSpec.IntValue MOVEMENT_PACKET_FREQUENCY;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        ENABLE_SOUNDS = b.comment("Master toggle for Traincraft sounds.")
                .define("ENABLE_SOUNDS", true);
        ENABLE_FUEL_ORES_SPAWN = b.comment("Generate petroleum ore.")
                .define("ENABLE_FUEL_ORES_SPAWN", true);
        ENABLE_COPPER_SPAWN = b.comment("Generate copper ore.")
                .define("ENABLE_COPPER_SPAWN", true);
        ENABLE_ZEPPELIN = b.comment("Enable airships.")
                .define("ENABLE_ZEPPELIN", true);
        ENABLE_STEAM_TRAINS = b.comment("Enable steam trains.")
                .define("ENABLE_STEAM_TRAINS", true);
        ENABLE_DIESEL_TRAINS = b.comment("Enable diesel trains.")
                .define("ENABLE_DIESEL_TRAINS", true);
        ENABLE_ELECTRIC_TRAINS = b.comment("Enable electric trains.")
                .define("ENABLE_ELECTRIC_TRAINS", true);
        ENABLE_TRACKS_BUILDER = b.comment("Enable the tracks builder cart.")
                .define("ENABLE_TRACKS_BUILDER", true);
        ENABLE_TENDERS = b.comment("Enable tenders.")
                .define("ENABLE_TENDERS", true);
        ENABLE_CHUNK_LOADING = b.comment("Allow trains to keep chunks loaded.")
                .define("ENABLE_CHUNK_LOADING", true);
        SHOW_POSSIBLE_TRAINS_COLORS_IN_CHAT = b.comment(
                        "Chat messages listing possible colors when spawning or dyeing trains.")
                .define("SHOW_POSSIBLE_TRAINS_COLORS_IN_CHAT", true);
        REAL_TRAIN_SPEED = b.comment("Real km/h physics (3x arcade speed). Display follows motion.")
                .define("REAL_TRAIN_SPEED", false);
        ENERGYTRACK_USES_RF = b.comment(
                        "Electric tracks powered by real RF (true) or redstone (false).")
                .define("ENERGYTRACK_USES_RF", true);
        ENABLE_RETROGEN = b.comment("Generate Traincraft ores in pre-existing chunks.")
                .define("ENABLE_RETROGEN", false);
        MAKE_MODPACKS_GREAT_AGAIN = b.comment("Disable Traincraft's easier recipes for modpack balance.")
                .define("MAKE_MODPACKS_GREAT_AGAIN", false);
        WINDMILL_CHECK_RADIUS = b.comment(
                        "Sky-check radius around the windmill (0 = its block, 1 = 3x3, ...). -1 disables the check.")
                .defineInRange("WINDMILL_CHECK_RADIUS", 1, -1, 10);
        DISABLE_JEI_RECIPES = b.comment("Hide train and rolling-stock recipes in JEI.")
                .define("DISABLE_JEI_RECIPES", true);
        DISABLE_TRAIN_WORKBENCH = b.comment("Disable the train workbench (custom part builders).")
                .define("DISABLE_TRAIN_WORKBENCH", false);
        ENABLE_WAGON_REMOVAL_NOTICES = b.comment("Server-wide message when an OP removes a train or wagon.")
                .define("ENABLE_WAGON_REMOVAL_NOTICES", true);
        ENABLE_TRANSPORT_LOGGING = b.comment("Log transport data for the admin book.")
                .define("ENABLE_TRANSPORT_LOGGING", true);
        // Upstream declared false but its getter forced true; port effective behavior.
        ALLOW_ATO_ON_STEAMERS = b.comment("Allow remote control of steam trains via MTC ATO.")
                .define("ALLOW_ATO_ON_STEAMERS", true);
        TRAINCRAFT_VILLAGER_ID = b.comment("Numeric id of the Traincraft villager.")
                .defineInRange("TRAINCRAFT_VILLAGER_ID", 86, 0, Integer.MAX_VALUE);
        MOVEMENT_PACKET_FREQUENCY = b.comment("Movement packet rate in ticks (1-20).")
                .defineInRange("MOVEMENT_PACKET_FREQUENCY", 3, 1, 20);
        SPEC = b.build();
    }
}
