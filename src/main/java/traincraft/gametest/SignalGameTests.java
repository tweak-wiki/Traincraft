/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.gametest;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Blocks;
import traincraft.api.AbstractRollingStock;
import traincraft.blocks.signal.BlockSignal;
import traincraft.blocks.TCBlocks;
import traincraft.entity.TCEntities;
import traincraft.tile.TileSignal;

public class SignalGameTests {

    private static final String NS = "traincraft";
    private static final String PAD = "empty_pad";

    @GameTest(templateNamespace = NS, template = PAD, timeoutTicks = 100, required = true)
    public static void aspectFollowsRedstone(GameTestHelper helper) {
        BlockPos signal = new BlockPos(4, 1, 4);
        helper.setBlock(signal, TCBlocks.SIGNAL.get());
        if (helper.getBlockState(signal).getValue(BlockSignal.POWERED)) {
            helper.fail("signal starts green");
            return;
        }
        helper.setBlock(signal.above(), Blocks.REDSTONE_BLOCK);
        if (!helper.getBlockState(signal).getValue(BlockSignal.POWERED)) {
            helper.fail("signal did not go green under power");
            return;
        }
        if (!(helper.getBlockEntity(signal) instanceof TileSignal tile) || tile.getAspect() != 1) {
            helper.fail("tile aspect did not follow power");
            return;
        }
        helper.setBlock(signal.above(), Blocks.AIR);
        if (helper.getBlockState(signal).getValue(BlockSignal.POWERED)) {
            helper.fail("signal stuck green without power");
            return;
        }
        helper.succeed();
    }

    @GameTest(templateNamespace = NS, template = PAD, timeoutTicks = 300, required = true)
    public static void redBrakesCart(GameTestHelper helper) {
        TCGameTests.layFloor(helper, 0, 0, 15, 0, 15);
        TCGameTests.layRails(helper, 2, 1, 1, 14, Blocks.RAIL);
        // North-facing signal at (4,1,4): brake box spans z -6..6 after inflate.
        helper.setBlock(new BlockPos(4, 1, 4), TCBlocks.SIGNAL.get());
        AbstractRollingStock<?> boxed = (AbstractRollingStock<?>) helper.spawn(
                TCEntities.FREIGHT_CART.get(), new BlockPos(2, 2, 4));
        AbstractRollingStock<?> control = (AbstractRollingStock<?>) helper.spawn(
                TCEntities.FREIGHT_CART.get(), new BlockPos(2, 2, 12));
        boxed.setDeltaMovement(0, 0, 0.1);
        control.setDeltaMovement(0, 0, 0.1);
        helper.runAtTickTime(20, () -> {
            double boxedSpeed = boxed.getDeltaMovement().horizontalDistance();
            double controlSpeed = control.getDeltaMovement().horizontalDistance();
            if (!(boxedSpeed < controlSpeed / 2)) {
                helper.fail("boxed cart not braked: " + boxedSpeed + " vs " + controlSpeed);
            } else {
                helper.succeed();
            }
        });
    }
}
