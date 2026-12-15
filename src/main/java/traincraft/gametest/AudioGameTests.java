/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.gametest;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.sounds.SoundEvent;
import traincraft.config.TCConfig;
import traincraft.entity.LocomotiveSteamSmall;
import traincraft.entity.TCEntities;
import traincraft.sound.TCSounds;

public class AudioGameTests {

    private static final String NS = "traincraft";
    private static final String PAD = "empty_pad";

    @GameTest(templateNamespace = NS, template = PAD, timeoutTicks = 100, required = true)
    public static void steamHornPlays(GameTestHelper helper) {
        TCGameTests.layFloor(helper, 1, 0, 4, 0, 4);
        LocomotiveSteamSmall loco =
                helper.spawn(TCEntities.LOCOMOTIVE_STEAM_SMALL.get(), new BlockPos(2, 2, 2));
        SoundEvent played = loco.playHorn();
        if (played == null) {
            helper.fail("steam horn silent with sounds enabled");
            return;
        }
        if (!played.equals(TCSounds.STEAM_HORN.get())) {
            helper.fail("wrong horn event: " + played.getLocation());
            return;
        }
        if (loco.whistleBlasts() != 0) {
            helper.fail("playHorn must not touch the whistle counter");
            return;
        }
        // Config gate on a fresh loco (no cooldown): muted when off.
        LocomotiveSteamSmall muted =
                helper.spawn(TCEntities.LOCOMOTIVE_STEAM_SMALL.get(), new BlockPos(3, 2, 2));
        TCConfig.ENABLE_SOUNDS.set(false);
        try {
            if (muted.playHorn() != null) {
                helper.fail("horn audible with sounds disabled");
                return;
            }
        } finally {
            TCConfig.ENABLE_SOUNDS.set(true);
        }
        helper.succeed();
    }
}
