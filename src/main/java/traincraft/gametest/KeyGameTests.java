/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.gametest;

import com.mojang.authlib.GameProfile;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.level.ServerPlayer;
import traincraft.api.AbstractRollingStock;
import traincraft.entity.TCEntities;
import traincraft.network.TCPackets;

import java.util.UUID;

public class KeyGameTests {

    private static final String NS = "traincraft";
    private static final String PAD = "empty_pad";

    @GameTest(templateNamespace = NS, template = PAD, timeoutTicks = 100, required = true)
    public static void hornPacketSounds(GameTestHelper helper) {
        AbstractRollingStock<?> loco = helper.spawn(
                TCEntities.LOCOMOTIVE_STEAM_SMALL.get(), new BlockPos(2, 2, 2));
        ServerPlayer player = new ServerPlayer(helper.getLevel().getServer(), helper.getLevel(),
                new GameProfile(UUID.randomUUID(), "tc-driver"), ClientInformation.createDefault());
        TCPackets.pressKey(loco, 8, player);
        // A sounded horn leaves its 65-tick cooldown: a second blast stays silent.
        if (loco.playHorn() != null) {
            helper.fail("horn key did not sound");
            return;
        }
        helper.succeed();
    }
}
