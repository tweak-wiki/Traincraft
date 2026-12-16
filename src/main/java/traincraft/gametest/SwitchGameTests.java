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
        // A stand next to a tcRail switch throws it through redstone.
        var level = helper.getLevel();
        BlockPos ground = helper.absolutePos(new BlockPos(8, 0, 8));
        boolean placed = traincraft.blocks.rail.TcRailPlacer.place(null, level, ground,
                traincraft.blocks.rail.TrackType.MEDIUM_RIGHT_SWITCH, 2,
                new net.minecraft.world.item.ItemStack(
                        traincraft.items.TCItems.RAIL_SWITCH_MEDIUM.get()));
        if (!placed) {
            helper.fail("tcRail switch did not place");
            return;
        }
        BlockPos s1 = ground.above().offset(0, 0, -1);
        BlockPos standPos = s1.east();
        level.setBlock(standPos, TCBlocks.SWITCH_STAND.get().defaultBlockState(), 3);
        var stand = (TileSwitchStand) level.getBlockEntity(standPos);
        var rail = (traincraft.tile.TileTCRail) level.getBlockEntity(s1);
        if (rail.getSwitchState()) {
            helper.fail("tcRail switch starts thrown");
            return;
        }
        stand.toggleSwitchState();
        if (!rail.getSwitchState()) {
            helper.fail("stand did not throw the tcRail switch");
            return;
        }
        var s2 = (traincraft.tile.TileTCRail) level.getBlockEntity(s1.north());
        if (!s2.railType().equals(
                traincraft.blocks.rail.TrackType.MEDIUM_RIGHT_TURN.label())) {
            helper.fail("throw did not retype the spine, got " + s2.railType());
            return;
        }
        helper.succeed();
    }
}
