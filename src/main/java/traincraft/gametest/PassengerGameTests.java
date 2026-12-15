/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.gametest;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.level.block.Blocks;
import traincraft.entity.TCEntities;
import traincraft.entity.rollingstock.EntityPassengerCart;

// FakePlayer.startRiding hardcodes false and connectionless ServerPlayers NPE on
// teleport, so riding is exercised with pigs: same vanilla mechanics, no network.
public class PassengerGameTests {

    private static final String NS = "traincraft";
    private static final String PAD = "empty_pad";

    @GameTest(templateNamespace = NS, template = PAD, timeoutTicks = 100, required = true)
    public static void mounts(GameTestHelper helper) {
        TCGameTests.layFloor(helper, 0, 0, 15, 0, 15);
        TCGameTests.layRails(helper, 2, 1, 1, 14, Blocks.RAIL);
        EntityPassengerCart cart = helper.spawn(TCEntities.PASSENGER_CART.get(), new BlockPos(2, 2, 4));
        Pig pig = helper.spawn(EntityType.PIG, new BlockPos(2, 2, 5));
        if (!pig.startRiding(cart)) {
            helper.fail("rider could not mount the cart");
            return;
        }
        if (!cart.getPassengers().contains(pig)) {
            helper.fail("mount did not register the passenger");
            return;
        }
        helper.succeed();
    }

    @GameTest(templateNamespace = NS, template = PAD, timeoutTicks = 100, required = true)
    public static void dismountFreesSeat(GameTestHelper helper) {
        TCGameTests.layFloor(helper, 0, 0, 15, 0, 15);
        TCGameTests.layRails(helper, 2, 1, 1, 14, Blocks.RAIL);
        EntityPassengerCart cart = helper.spawn(TCEntities.PASSENGER_CART.get(), new BlockPos(2, 2, 4));
        Pig pig = helper.spawn(EntityType.PIG, new BlockPos(2, 2, 5));
        pig.startRiding(cart);
        cart.getSeats().get(0).setCurrentUser(pig);
        pig.stopRiding();
        if (cart.getSeats().stream().anyMatch(s -> !s.isFree())) {
            helper.fail("seat stayed occupied after dismount");
            return;
        }
        helper.succeed();
    }
}
