/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.gametest;

import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.neoforge.common.util.FakePlayer;
import traincraft.blocks.assemblytable.ContainerAssemblyTable;
import traincraft.blocks.distillery.ContainerDistillery;
import traincraft.blocks.openhearthfurnace.ContainerOpenHearthFurnace;
import traincraft.blocks.trainworkbench.ContainerTrainWorkbench;

public class MenuGameTests {

    private static final String NS = "traincraft";
    private static final String PAD = "empty_pad";

    @GameTest(templateNamespace = NS, template = PAD, timeoutTicks = 100, required = true)
    public static void nullTileSafe(GameTestHelper helper) {
        // Client-side menus are built without a tile; they must not throw and must expose
        // the same slot layout the server uses so shift-clicks stay aligned.
        Inventory inv = new Inventory(TCGameTests.fakePlayer(helper, "tc-guest"));
        if (new ContainerDistillery(0, inv).slots.size() != 5 + 36) {
            helper.fail("distillery client slots wrong");
            return;
        }
        if (new ContainerOpenHearthFurnace(0, inv).slots.size() != 3 + 36) {
            helper.fail("furnace client slots wrong");
            return;
        }
        if (new ContainerAssemblyTable(0, inv).slots.size() != 26 + 36) {
            helper.fail("assembly client slots wrong");
            return;
        }
        if (new ContainerTrainWorkbench(0, inv).slots.size() != 10 + 36) {
            helper.fail("workbench client slots wrong");
            return;
        }
        helper.succeed();
    }
}
