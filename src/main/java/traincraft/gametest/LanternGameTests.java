/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.gametest;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import traincraft.blocks.TCBlocks;
import traincraft.network.TCPackets;
import traincraft.tile.TileLantern;

public class LanternGameTests {

    private static final String NS = "traincraft";
    private static final String PAD = "empty_pad";

    @GameTest(templateNamespace = NS, template = PAD, timeoutTicks = 100, required = true)
    public static void setsColor(GameTestHelper helper) {
        BlockPos lamp = new BlockPos(2, 1, 2);
        helper.setBlock(lamp, TCBlocks.LANTERN.get());
        BlockPos absolute = helper.absolutePos(lamp);
        if (!TCPackets.setLanternColor(helper.getLevel(), absolute, 0xFF0000)) {
            helper.fail("color write rejected");
            return;
        }
        if (!(helper.getBlockEntity(lamp) instanceof TileLantern lantern)) {
            helper.fail("lantern tile missing");
            return;
        }
        if (lantern.getColor() != 0xFF0000 || !lantern.getColorHex().equals("#FF0000")) {
            helper.fail("color not stored");
            return;
        }
        if (TCPackets.setLanternColor(helper.getLevel(), new BlockPos(9, 9, 9), 0x00FF00)) {
            helper.fail("color write accepted without a lantern");
            return;
        }
        helper.succeed();
    }
}
