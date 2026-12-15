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
import traincraft.blocks.signal.BlockSignal;
import traincraft.entity.TCEntities;

public class SignalGameTests {

    private static final String NS = "traincraft";
    private static final String PAD = "empty_pad";

    @GameTest(templateNamespace = NS, template = PAD, timeoutTicks = 100, required = true)
    public static void detectsTrain(GameTestHelper helper) {
        TCGameTests.layFloor(helper, 0, 0, 15, 0, 15);
        TCGameTests.layRails(helper, 2, 1, 1, 14, Blocks.RAIL);
        helper.setBlock(new BlockPos(4, 1, 4), TCBlocks.SIGNAL.get());
        helper.spawn(TCEntities.FREIGHT_CART.get(), new BlockPos(2, 2, 4));
        helper.runAtTickTime(40, () -> {
            if (!helper.getBlockState(new BlockPos(4, 1, 4)).getValue(BlockSignal.POWERED)) {
                helper.fail("signal did not power with a train in range");
            } else {
                helper.succeed();
            }
        });
    }
}
