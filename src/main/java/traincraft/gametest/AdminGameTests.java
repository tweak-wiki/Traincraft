/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.gametest;

import com.mojang.authlib.GameProfile;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.server.players.ServerOpListEntry;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.util.FakePlayer;
import traincraft.admin.TCAdmin;
import traincraft.api.AbstractRollingStock;
import traincraft.config.TCConfig;
import traincraft.entity.TCEntities;

import java.nio.file.Files;
import java.util.UUID;

public class AdminGameTests {

    private static final String NS = "traincraft";
    private static final String PAD = "empty_pad";

    @GameTest(templateNamespace = NS, template = PAD, timeoutTicks = 100, required = true)
    public static void logsTransport(GameTestHelper helper) {
        // Freight open path (FakePlayers cannot ride, so the mount path is untestable).
        AbstractRollingStock<?> cart = helper.spawn(
                TCEntities.FREIGHT_CART.get(), new BlockPos(2, 2, 2));
        FakePlayer player = TCGameTests.fakePlayer(helper, "tc-loader");
        player.setShiftKeyDown(true);
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        var result = cart.interact(player, InteractionHand.MAIN_HAND);
        if (!result.consumesAction()) {
            helper.fail("freight did not open");
            return;
        }
        if (!Files.isRegularFile(TCAdmin.wagonFile(cart))) {
            helper.fail("transport log not written");
            return;
        }
        helper.succeed();
    }

    @GameTest(templateNamespace = NS, template = PAD, timeoutTicks = 100, required = true)
    public static void broadcastsRemoval(GameTestHelper helper) {
        AbstractRollingStock<?> cart = helper.spawn(
                TCEntities.FREIGHT_CART.get(), new BlockPos(2, 2, 2));
        FakePlayer op = TCGameTests.fakePlayer(helper, "tc-operator");
        op.getAbilities().instabuild = true;
        // players.op() grants level 0 in tests; entry with level 4 exercises perm 2.
        GameProfile profile = op.getGameProfile();
        var ops = helper.getLevel().getServer().getPlayerList().getOps();
        ops.add(new ServerOpListEntry(profile, 4, false));
        try {
            Component notice = TCAdmin.removalNotice(cart, op);
            if (notice == null || !notice.getString().contains("Operator removed train owned by")) {
                helper.fail("OP removal notice missing");
                return;
            }
            FakePlayer plain = TCGameTests.fakePlayer(helper, "tc-plain");
            if (TCAdmin.removalNotice(cart, plain) != null) {
                helper.fail("notice for non-operator");
                return;
            }
            TCConfig.ENABLE_WAGON_REMOVAL_NOTICES.set(false);
            try {
                if (TCAdmin.removalNotice(cart, op) != null) {
                    helper.fail("notice with gate disabled");
                    return;
                }
            } finally {
                TCConfig.ENABLE_WAGON_REMOVAL_NOTICES.set(true);
            }
        } finally {
            ops.remove(profile);
        }
        helper.succeed();
    }
}
