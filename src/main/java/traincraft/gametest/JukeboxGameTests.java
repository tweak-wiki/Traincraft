/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.gametest;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import traincraft.entity.TCEntities;
import traincraft.entity.stock.JukeBoxBase;

public class JukeboxGameTests {

    private static final String NS = "traincraft";
    private static final String PAD = "empty_pad";

    @GameTest(templateNamespace = NS, template = PAD, timeoutTicks = 100, required = true)
    public static void streamsUrl(GameTestHelper helper) {
        TCGameTests.layFloor(helper, 0, 0, 15, 0, 15);
        JukeBoxBase jukebox = (JukeBoxBase) helper.spawn(
                TCEntities.CART_JUKE_BOX.get(), new BlockPos(2, 2, 2));
        var player = TCGameTests.fakePlayer(helper, "tc-dj");
        var at = helper.absolutePos(new BlockPos(2, 2, 2));
        player.moveTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5);
        // Playback is client-side; the server contract is URL accept + sync + persist.
        if (!traincraft.network.TCPackets.setJukeboxUrl(
                helper.getLevel(), jukebox.getId(), "http://x/cast.mp3", player)) {
            helper.fail("stream URL rejected");
            return;
        }
        if (!"http://x/cast.mp3".equals(jukebox.getStreamURL())) {
            helper.fail("URL not synced to entity data");
            return;
        }
        var tag = new net.minecraft.nbt.CompoundTag();
        jukebox.saveWithoutId(tag);
        if (!tag.getString("StreamUrl").equals("http://x/cast.mp3")) {
            helper.fail("URL not persisted, got " + tag.getString("StreamUrl"));
            return;
        }
        helper.succeed();
    }
}
