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
import traincraft.entity.TCEntities;
import traincraft.entity.zeppelin.AbstractZeppelin;
import traincraft.items.TCItems;

public class ZeppelinGameTests {

    private static final String NS = "traincraft";
    private static final String PAD = "empty_pad";

    private static AbstractZeppelin spawnViaItem(GameTestHelper helper, boolean oneBalloon) {
        TCGameTests.layFloor(helper, 0, 0, 15, 0, 15);
        var player = TCGameTests.fakePlayer(helper, "tc-pilot");
        var floor = helper.absolutePos(new BlockPos(8, 1, 8));
        player.moveTo(floor.getX() + 0.5, floor.getY() + 2, floor.getZ() + 0.5, 0, 90);
        ItemStack stack = new ItemStack(
                oneBalloon ? TCItems.ZEPPELIN.get() : TCItems.AIRSHIP.get());
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        stack.getItem().use(helper.getLevel(), player, InteractionHand.MAIN_HAND);
        var box = new net.minecraft.world.phys.AABB(floor).inflate(6);
        var found = helper.getLevel().getEntitiesOfClass(AbstractZeppelin.class, box);
        return found.isEmpty() ? null : found.get(0);
    }

    @GameTest(templateNamespace = NS, template = PAD, timeoutTicks = 100, required = true)
    public static void spawns(GameTestHelper helper) {
        var zeppelin = spawnViaItem(helper, true);
        if (!(zeppelin instanceof traincraft.entity.zeppelin.EntityZeppelinOneBalloon)) {
            helper.fail("zeppelin item did not spawn one-balloon ship");
            return;
        }
        helper.succeed();
    }

    @GameTest(templateNamespace = NS, template = PAD, timeoutTicks = 100, required = true)
    public static void spawnsAirship(GameTestHelper helper) {
        var zeppelin = spawnViaItem(helper, false);
        if (!(zeppelin instanceof traincraft.entity.zeppelin.EntityZeppelinTwoBalloons)) {
            helper.fail("airship item did not spawn two-balloon ship");
            return;
        }
        helper.succeed();
    }

    private static void fliesFamily(GameTestHelper helper, boolean oneBalloon) {
        TCGameTests.layFloor(helper, 0, 0, 15, 0, 15);
        var type = oneBalloon ? TCEntities.ZEPPELIN_ONE_BALLOON.get()
                : TCEntities.ZEPPELIN_TWO_BALLOONS.get();
        AbstractZeppelin zeppelin = (AbstractZeppelin) helper.spawn(type, new BlockPos(8, 4, 8));
        zeppelin.flyerInventory().setStackInSlot(0,
                new ItemStack(net.minecraft.world.item.Items.COAL));
        double[] startY = new double[1];
        int[] tick = new int[1];
        helper.succeedWhen(() -> {
            tick[0]++;
            if (tick[0] == 3) {
                if (zeppelin.getFuel() <= 0) {
                    helper.fail("coal did not refuel");
                    return;
                }
                zeppelin.pressKey(0);
                startY[0] = zeppelin.getY();
                helper.fail("warming up");
            } else if (tick[0] < 40) {
                helper.fail("warming up");
            } else if (tick[0] == 40) {
                if (zeppelin.getY() <= startY[0] + 0.5) {
                    helper.fail("did not climb, y " + startY[0] + " -> " + zeppelin.getY());
                }
            }
        });
    }

    @GameTest(templateNamespace = NS, template = PAD, timeoutTicks = 200, required = true)
    public static void flies(GameTestHelper helper) {
        fliesFamily(helper, true);
    }

    @GameTest(templateNamespace = NS, template = PAD, timeoutTicks = 200, required = true)
    public static void fliesHeavy(GameTestHelper helper) {
        fliesFamily(helper, false);
    }
}
