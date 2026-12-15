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

    @GameTest(templateNamespace = NS, template = PAD, timeoutTicks = 200, required = true)
    public static void realSpeedDisplays(GameTestHelper helper) {
        TCGameTests.layFloor(helper, 0, 0, 15, 0, 15);
        var loco = (traincraft.api.AbstractRollingStock<?>) helper.spawn(
                traincraft.entity.TCEntities.LOCOMOTIVE_STEAM_SMALL.get(),
                new net.minecraft.core.BlockPos(8, 2, 8));
        TCGameTests.fuelSteam((traincraft.api.LocomotiveSteam<?>) loco);
        TCGameTests.seatDriver(loco, TCGameTests.fakePlayer(helper, "tc-driver"), 0f);
        loco.setDeltaMovement(new net.minecraft.world.phys.Vec3(0, 0, 5));
        double[] caps = new double[2];
        int[] tick = new int[1];
        helper.succeedWhen(() -> {
            tick[0]++;
            if (tick[0] == 3) {
                caps[0] = loco.getDeltaMovement().horizontalDistance();
                TCConfig.REAL_TRAIN_SPEED.set(true);
                loco.setDeltaMovement(new net.minecraft.world.phys.Vec3(0, 0, 5));
                helper.fail("warming up");
            } else if (tick[0] < 6) {
                helper.fail("warming up");
            } else if (tick[0] == 6) {
                caps[1] = loco.getDeltaMovement().horizontalDistance();
                TCConfig.REAL_TRAIN_SPEED.set(false);
                if (caps[0] <= 0.01 || caps[1] / caps[0] < 2.5 || caps[1] / caps[0] > 3.5) {
                    helper.fail("speed cap ratio off: arcade " + caps[0] + " real " + caps[1]);
                }
            }
        });
    }

    @GameTest(templateNamespace = NS, template = PAD, timeoutTicks = 100, required = true)
    public static void familyToggleGates(GameTestHelper helper) {
        TCConfig.ENABLE_STEAM_TRAINS.set(false);
        boolean gated;
        try {
            gated = !traincraft.items.RollingStockSpawnEggItem.isFamilyEnabled(
                    traincraft.entity.TCEntities.LOCOMOTIVE_STEAM_SMALL.get())
                && traincraft.items.RollingStockSpawnEggItem.isFamilyEnabled(
                    traincraft.entity.TCEntities.LOCOMOTIVE_DIESEL_44TON.get());
        } finally {
            TCConfig.ENABLE_STEAM_TRAINS.set(true);
        }
        if (!gated) {
            helper.fail("steam family not gated");
            return;
        }
        helper.succeed();
    }

    @GameTest(templateNamespace = NS, template = PAD, timeoutTicks = 100, required = true)
    public static void modpackDisablesEasy(GameTestHelper helper) {
        var condition = new traincraft.recipe.ModpackCondition();
        TCConfig.MAKE_MODPACKS_GREAT_AGAIN.set(true);
        boolean on;
        try {
            on = condition.test(net.neoforged.neoforge.common.conditions.ICondition.IContext.EMPTY);
        } finally {
            TCConfig.MAKE_MODPACKS_GREAT_AGAIN.set(false);
        }
        boolean off = condition.test(
                net.neoforged.neoforge.common.conditions.ICondition.IContext.EMPTY);
        if (!on || off) {
            helper.fail("modpack condition does not follow flag");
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
