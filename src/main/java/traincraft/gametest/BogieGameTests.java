/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.gametest;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import traincraft.entity.TCEntities;
import traincraft.entity.bogie.EntityBogie;
import traincraft.entity.rollingstock.EntityFreightCart;

public class BogieGameTests {

    private static final String NS = "traincraft";
    private static final String PAD = "empty_pad";

    @GameTest(templateNamespace = NS, template = PAD, timeoutTicks = 200, required = true)
    public static void followsTrain(GameTestHelper helper) {
        TCGameTests.layFloor(helper, 0, 0, 15, 0, 15);
        TCGameTests.layRails(helper, 2, 1, 1, 14, Blocks.RAIL);
        EntityFreightCart train = helper.spawn(TCEntities.FREIGHT_CART.get(), new BlockPos(2, 2, 4));
        EntityBogie bogie = helper.spawn(TCEntities.BOGIE.get(), new BlockPos(2, 2, 8));
        bogie.linkToMainTrain(train, new Vec3(0, 0, -2));
        double start = bogie.position().distanceTo(train.position());
        helper.runAtTickTime(60, () -> {
            double end = bogie.position().distanceTo(train.position());
            if (end >= start) {
                helper.fail("bogie did not approach its train");
            } else {
                helper.succeed();
            }
        });
    }

    @GameTest(templateNamespace = NS, template = PAD, timeoutTicks = 100, required = true)
    public static void leashHolds(GameTestHelper helper) {
        TCGameTests.layFloor(helper, 0, 0, 15, 0, 15);
        TCGameTests.layRails(helper, 2, 1, 1, 14, Blocks.RAIL);
        EntityFreightCart train = helper.spawn(TCEntities.FREIGHT_CART.get(), new BlockPos(2, 2, 2));
        EntityBogie bogie = helper.spawn(TCEntities.BOGIE.get(), new BlockPos(2, 2, 4));
        bogie.linkToMainTrain(train, Vec3.ZERO);
        Vec3 flung = helper.absolutePos(new BlockPos(13, 2, 13)).getCenter();
        bogie.setPos(flung.x, flung.y, flung.z);
        helper.runAtTickTime(20, () -> {
            Vec3 now = bogie.position();
            double dx = now.x - flung.x;
            double dz = now.z - flung.z;
            if (dx * dx + dz * dz > 1.0) {
                helper.fail("flung bogie flew across the map");
            } else {
                helper.succeed();
            }
        });
    }
}
