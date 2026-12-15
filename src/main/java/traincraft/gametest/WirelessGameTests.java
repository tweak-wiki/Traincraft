/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.gametest;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.util.FakePlayer;
import traincraft.api.AbstractRollingStock;
import traincraft.entity.TCEntities;
import traincraft.items.TCItems;

public class WirelessGameTests {

    private static final String NS = "traincraft";
    private static final String PAD = "empty_pad";

    @GameTest(templateNamespace = NS, template = PAD, timeoutTicks = 100, required = true)
    public static void cardInstalls(GameTestHelper helper) {
        AbstractRollingStock<?> loco = helper.spawn(
                TCEntities.LOCOMOTIVE_STEAM_SMALL.get(), new BlockPos(2, 2, 2));
        if (loco.trainIsATOSupported()) {
            helper.fail("steam small is factory ATO");
            return;
        }
        FakePlayer player = TCGameTests.fakePlayer(helper, "tc-installer");
        ItemStack card = new ItemStack(TCItems.ATO_CARD.get(), 2);
        player.setItemInHand(InteractionHand.MAIN_HAND, card);
        loco.interact(player, InteractionHand.MAIN_HAND);
        if (!loco.trainIsATOSupported()) {
            helper.fail("ATO card did not install");
            return;
        }
        if (card.getCount() != 1) {
            helper.fail("ATO card not consumed");
            return;
        }
        helper.succeed();
    }

    @GameTest(templateNamespace = NS, template = PAD, timeoutTicks = 100, required = true)
    public static void transmitterInstalls(GameTestHelper helper) {
        AbstractRollingStock<?> steam = helper.spawn(
                TCEntities.LOCOMOTIVE_STEAM_SMALL.get(), new BlockPos(2, 2, 2));
        AbstractRollingStock<?> vl10 = helper.spawn(
                TCEntities.LOCOMOTIVE_ELECTRIC_VL_10.get(), new BlockPos(4, 2, 4));
        if (!vl10.trainIsWMTCSupported() || vl10.trainIsATOSupported()) {
            helper.fail("VL10 factory flags wrong");
            return;
        }
        if (steam.trainIsWMTCSupported()) {
            helper.fail("steam small is factory W-MTC");
            return;
        }
        FakePlayer player = TCGameTests.fakePlayer(helper, "tc-installer");
        ItemStack radio = new ItemStack(TCItems.WIRELESS_TRANSMITTER.get(), 1);
        player.setItemInHand(InteractionHand.MAIN_HAND, radio);
        steam.interact(player, InteractionHand.MAIN_HAND);
        if (!steam.trainIsWMTCSupported()) {
            helper.fail("transmitter did not install");
            return;
        }
        if (!radio.isEmpty()) {
            helper.fail("transmitter not consumed");
            return;
        }
        helper.succeed();
    }
}
