/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.gametest;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Blocks;
import traincraft.entity.LocomotiveSteamSmall;
import traincraft.entity.TCEntities;

import java.util.Map;

public class SkinGameTests {

    private static final String NS = "traincraft";
    private static final String PAD = "empty_pad";

    @GameTest(templateNamespace = NS, template = PAD, timeoutTicks = 100, required = true)
    public static void cyclesSkin(GameTestHelper helper) {
        TCGameTests.layFloor(helper, 0, 0, 15, 0, 15);
        TCGameTests.layRails(helper, 2, 1, 1, 14, Blocks.RAIL);
        LocomotiveSteamSmall loco = helper.spawn(TCEntities.LOCOMOTIVE_STEAM_SMALL.get(), new BlockPos(2, 2, 1));
        int shipped = countByWalk(loco);
        if (shipped < 2) {
            helper.fail("loco ships without skins");
            return;
        }
        loco.registerSkins(Map.of(
            "a", ResourceLocation.fromNamespaceAndPath("traincraft", "skin_a"),
            "b", ResourceLocation.fromNamespaceAndPath("traincraft", "skin_b")));
        if (countByWalk(loco) != shipped + 2) {
            helper.fail("registered skins not appended");
            return;
        }
        loco.setActiveSkin(0);
        if (loco.getNextSkinId() != 1) {
            helper.fail("skin did not advance 0 -> 1");
            return;
        }
        loco.setActiveSkin(shipped + 1);
        if (loco.getNextSkinId() != 0) {
            helper.fail("skin did not wrap to 0");
            return;
        }
        if (loco.getActiveSkin() == null) {
            helper.fail("active skin entry missing");
            return;
        }
        helper.succeed();
    }

    /** Skin count by walking next-id until it wraps; 0 when the registry is empty. */
    private static int countByWalk(LocomotiveSteamSmall loco) {
        for (int i = 0; i < 64; i++) {
            loco.setActiveSkin(i);
            if (loco.getNextSkinId() == 0) {
                return i + 1;
            }
        }
        return 0;
    }
}
