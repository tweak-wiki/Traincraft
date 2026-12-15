/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.gametest;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.common.util.FakePlayer;
import traincraft.blocks.TCBlocks;
import traincraft.entity.TCEntities;
import traincraft.entity.rollingstock.EntityFreightCart;
import traincraft.items.ItemTrackLayer;

public class CurveGameTests {

    private static final String NS = "traincraft";
    private static final String PAD = "empty_pad";

    private static int countCurved(GameTestHelper helper) {
        int count = 0;
        for (int x = 0; x <= 15; x++) {
            for (int y = 0; y <= 7; y++) {
                for (int z = 0; z <= 15; z++) {
                    if (helper.getBlockState(new BlockPos(x, y, z)).is(TCBlocks.CURVED_RAIL.get())) {
                        count++;
                    }
                }
            }
        }
        return count;
    }

    private static int layTestCurve(GameTestHelper helper, FakePlayer player) {
        helper.setBlock(new BlockPos(2, 1, 8), Blocks.RAIL);
        helper.setBlock(new BlockPos(13, 1, 8), Blocks.RAIL);
        return ItemTrackLayer.layCurve(helper.getLevel(), player,
            helper.absolutePos(new BlockPos(2, 1, 8)), Direction.EAST,
            helper.absolutePos(new BlockPos(13, 1, 8)), Direction.EAST);
    }

    @GameTest(templateNamespace = NS, template = PAD, timeoutTicks = 100, required = true)
    public static void placesCurve(GameTestHelper helper) {
        TCGameTests.layFloor(helper, 0, 0, 15, 0, 15);
        int placed = layTestCurve(helper, TCGameTests.fakePlayer(helper, "tc-layer"));
        if (placed <= 0) {
            helper.fail("layCurve placed nothing");
            return;
        }
        if (countCurved(helper) <= 0) {
            helper.fail("no curved-rail blocks in the test area");
            return;
        }
        helper.succeed();
    }

    @GameTest(templateNamespace = NS, template = PAD, timeoutTicks = 100, required = true)
    public static void rejectsShortCurve(GameTestHelper helper) {
        TCGameTests.layFloor(helper, 0, 0, 15, 0, 15);
        int placed = ItemTrackLayer.layCurve(helper.getLevel(),
            TCGameTests.fakePlayer(helper, "tc-layer"),
            helper.absolutePos(new BlockPos(2, 1, 8)), Direction.EAST,
            helper.absolutePos(new BlockPos(4, 1, 8)), Direction.EAST);
        if (placed != 0) {
            helper.fail("short curve accepted (" + placed + " segments)");
            return;
        }
        helper.succeed();
    }

    @GameTest(templateNamespace = NS, template = PAD, timeoutTicks = 100, required = true)
    public static void removesCurve(GameTestHelper helper) {
        TCGameTests.layFloor(helper, 0, 0, 15, 0, 15);
        FakePlayer player = TCGameTests.fakePlayer(helper, "tc-layer");
        layTestCurve(helper, player);
        // Find one curved block to click for removal.
        BlockPos clicked = null;
        outer:
        for (int x = 0; x <= 15; x++) {
            for (int z = 0; z <= 15; z++) {
                BlockPos rel = new BlockPos(x, 1, z);
                if (helper.getBlockState(rel).is(TCBlocks.CURVED_RAIL.get())) {
                    clicked = helper.absolutePos(rel);
                    break outer;
                }
            }
        }
        if (clicked == null) {
            helper.fail("no curve to remove");
            return;
        }
        int removed = ItemTrackLayer.removeCurve(helper.getLevel(), clicked);
        if (removed <= 0) {
            helper.fail("removeCurve removed nothing");
            return;
        }
        if (countCurved(helper) != 0) {
            helper.fail("curve blocks remain after removal");
            return;
        }
        helper.succeed();
    }

    @GameTest(templateNamespace = NS, template = PAD, timeoutTicks = 400, required = true)
    public static void cartFollowsTangent(GameTestHelper helper) {
        TCGameTests.layFloor(helper, 0, 0, 15, 0, 15);
        layTestCurve(helper, TCGameTests.fakePlayer(helper, "tc-layer"));
        EntityFreightCart cart = helper.spawn(TCEntities.FREIGHT_CART.get(), new BlockPos(2, 2, 8));
        cart.setDeltaMovement(0.25, 0, 0);
        double targetX = helper.absolutePos(new BlockPos(13, 1, 8)).getCenter().x - 1.0;
        helper.succeedWhen(() -> {
            if (cart.position().x < targetX) {
                helper.fail("cart has not traversed the curve yet");
            }
        });
    }
}
