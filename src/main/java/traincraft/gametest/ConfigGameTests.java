/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.gametest;

import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import traincraft.config.TCConfig;

public class ConfigGameTests {

    private static final String NS = "traincraft";
    private static final String PAD = "empty_pad";

    @GameTest(templateNamespace = NS, template = PAD, timeoutTicks = 100, required = true)
    public static void defaultsLoad(GameTestHelper helper) {
        assertTrue(helper, TCConfig.ENABLE_SOUNDS.get(), "ENABLE_SOUNDS");
        assertTrue(helper, TCConfig.ENABLE_FUEL_ORES_SPAWN.get(), "ENABLE_FUEL_ORES_SPAWN");
        assertTrue(helper, TCConfig.ENABLE_COPPER_SPAWN.get(), "ENABLE_COPPER_SPAWN");
        assertTrue(helper, TCConfig.ENABLE_ZEPPELIN.get(), "ENABLE_ZEPPELIN");
        assertTrue(helper, TCConfig.ENABLE_STEAM_TRAINS.get(), "ENABLE_STEAM_TRAINS");
        assertTrue(helper, TCConfig.ENABLE_DIESEL_TRAINS.get(), "ENABLE_DIESEL_TRAINS");
        assertTrue(helper, TCConfig.ENABLE_ELECTRIC_TRAINS.get(), "ENABLE_ELECTRIC_TRAINS");
        assertTrue(helper, TCConfig.ENABLE_TRACKS_BUILDER.get(), "ENABLE_TRACKS_BUILDER");
        assertTrue(helper, TCConfig.ENABLE_TENDERS.get(), "ENABLE_TENDERS");
        assertTrue(helper, TCConfig.ENABLE_CHUNK_LOADING.get(), "ENABLE_CHUNK_LOADING");
        assertTrue(helper, TCConfig.SHOW_POSSIBLE_TRAINS_COLORS_IN_CHAT.get(),
                "SHOW_POSSIBLE_TRAINS_COLORS_IN_CHAT");
        assertFalse(helper, TCConfig.REAL_TRAIN_SPEED.get(), "REAL_TRAIN_SPEED");
        assertTrue(helper, TCConfig.ENERGYTRACK_USES_RF.get(), "ENERGYTRACK_USES_RF");
        assertTrue(helper, TCConfig.DISABLE_JEI_RECIPES.get(), "DISABLE_JEI_RECIPES");
        assertFalse(helper, TCConfig.MAKE_MODPACKS_GREAT_AGAIN.get(), "MAKE_MODPACKS_GREAT_AGAIN");
        assertFalse(helper, TCConfig.DISABLE_TRAIN_WORKBENCH.get(), "DISABLE_TRAIN_WORKBENCH");
        assertTrue(helper, TCConfig.ENABLE_WAGON_REMOVAL_NOTICES.get(), "ENABLE_WAGON_REMOVAL_NOTICES");
        assertTrue(helper, TCConfig.ENABLE_TRANSPORT_LOGGING.get(), "ENABLE_TRANSPORT_LOGGING");
        assertTrue(helper, TCConfig.ALLOW_ATO_ON_STEAMERS.get(), "ALLOW_ATO_ON_STEAMERS");
        if (TCConfig.WINDMILL_CHECK_RADIUS.get() != 1) {
            helper.fail("WINDMILL_CHECK_RADIUS != 1");
            return;
        }
        if (TCConfig.TRAINCRAFT_VILLAGER_ID.get() != 86) {
            helper.fail("TRAINCRAFT_VILLAGER_ID != 86");
            return;
        }
        if (TCConfig.MOVEMENT_PACKET_FREQUENCY.get() != 3) {
            helper.fail("MOVEMENT_PACKET_FREQUENCY != 3");
            return;
        }
        helper.succeed();
    }

    private static void assertTrue(GameTestHelper helper, boolean value, String key) {
        if (!value) {
            helper.fail(key + " should default true");
        }
    }

    private static void assertFalse(GameTestHelper helper, boolean value, String key) {
        if (value) {
            helper.fail(key + " should default false");
        }
    }
}
