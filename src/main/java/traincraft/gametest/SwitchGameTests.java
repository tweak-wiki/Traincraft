/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.gametest;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import traincraft.blocks.TCBlocks;
import traincraft.blocks.switchstand.BlockSwitchStand;
import traincraft.tile.TileSwitchStand;

public class SwitchGameTests {

    private static final String NS = "traincraft";
    private static final String PAD = "empty_pad";

    @GameTest(templateNamespace = NS, template = PAD, timeoutTicks = 100, required = true)
    public static void togglesDirection(GameTestHelper helper) {
        TCGameTests.layFloor(helper, 0, 0, 15, 0, 15);
        helper.setBlock(new BlockPos(2, 1, 2), TCBlocks.SWITCH_STAND.get());
        TileSwitchStand be = helper.getBlockEntity(new BlockPos(2, 1, 2));
        if (be == null) {
            helper.fail("switch stand block entity missing");
            return;
        }
        if (be.getSwitchState()) {
            helper.fail("switch starts on");
            return;
        }
        be.toggleSwitchState();
        if (!be.getSwitchState() || !helper.getBlockState(new BlockPos(2, 1, 2)).getValue(BlockSwitchStand.POWERED)) {
            helper.fail("toggle did not power the switch");
            return;
        }
        be.toggleSwitchState();
        if (be.getSwitchState() || helper.getBlockState(new BlockPos(2, 1, 2)).getValue(BlockSwitchStand.POWERED)) {
            helper.fail("second toggle did not unpower the switch");
            return;
        }
        helper.succeed();
    }
}
