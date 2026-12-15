/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.gametest;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Blocks;
import traincraft.blocks.TCBlocks;
import traincraft.entity.LocomotiveSteamSmall;
import traincraft.entity.TCEntities;

public class RailGameTests {

    private static final String NS = "traincraft";
    private static final String PAD = "empty_pad";

    @GameTest(templateNamespace = NS, template = PAD, timeoutTicks = 300, required = true)
    public static void steelMultiplier(GameTestHelper helper) {
        TCGameTests.layFloor(helper, 0, 0, 15, 0, 15);
        TCGameTests.layRails(helper, 2, 1, 1, 14, Blocks.RAIL);
        TCGameTests.layRails(helper, 6, 1, 1, 14, TCBlocks.RAIL_STEEL.get());
        LocomotiveSteamSmall vanilla = helper.spawn(TCEntities.LOCOMOTIVE_STEAM_SMALL.get(), new BlockPos(2, 2, 1));
        LocomotiveSteamSmall steel = helper.spawn(TCEntities.LOCOMOTIVE_STEAM_SMALL.get(), new BlockPos(6, 2, 1));
        TCGameTests.fuelSteam(vanilla);
        TCGameTests.fuelSteam(steel);
        TCGameTests.seatDriver(vanilla, TCGameTests.fakePlayer(helper, "tc-a"), 0f);
        TCGameTests.seatDriver(steel, TCGameTests.fakePlayer(helper, "tc-b"), 0f);
        helper.runAtTickTime(150, () -> {
            double v = vanilla.getTravelDistance();
            double s = steel.getTravelDistance();
            if (s <= v * 1.2) {
                helper.fail("steel rail not faster: steel=" + s + " vanilla=" + v);
            } else {
                helper.succeed();
            }
        });
    }

    @GameTest(templateNamespace = NS, template = PAD, timeoutTicks = 300, required = true)
    public static void copperMultiplier(GameTestHelper helper) {
        TCGameTests.layFloor(helper, 0, 0, 15, 0, 15);
        TCGameTests.layRails(helper, 2, 1, 1, 14, Blocks.RAIL);
        TCGameTests.layRails(helper, 6, 1, 1, 14, TCBlocks.RAIL_COPPER.get());
        LocomotiveSteamSmall vanilla = helper.spawn(TCEntities.LOCOMOTIVE_STEAM_SMALL.get(), new BlockPos(2, 2, 1));
        LocomotiveSteamSmall copper = helper.spawn(TCEntities.LOCOMOTIVE_STEAM_SMALL.get(), new BlockPos(6, 2, 1));
        TCGameTests.fuelSteam(vanilla);
        TCGameTests.fuelSteam(copper);
        TCGameTests.seatDriver(vanilla, TCGameTests.fakePlayer(helper, "tc-a"), 0f);
        TCGameTests.seatDriver(copper, TCGameTests.fakePlayer(helper, "tc-b"), 0f);
        helper.runAtTickTime(150, () -> {
            double v = vanilla.getTravelDistance();
            double c = copper.getTravelDistance();
            if (c <= v * 1.1) {
                helper.fail("copper rail not faster: copper=" + c + " vanilla=" + v);
            } else {
                helper.succeed();
            }
        });
    }
}
