/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.gametest;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import traincraft.api.AbstractRollingStock;
import traincraft.blocks.TCBlocks;
import traincraft.entity.TCEntities;

public class TrackGameTests {

    private static final String NS = "traincraft";
    private static final String PAD = "empty_pad";

    @GameTest(templateNamespace = NS, template = PAD, timeoutTicks = 300, required = true)
    public static void energyCharges(GameTestHelper helper) {
        TCGameTests.layFloor(helper, 0, 0, 15, 0, 15);
        BlockPos track = new BlockPos(8, 1, 8);
        BlockPos cells = new BlockPos(8, 2, 8);
        helper.setBlock(new BlockPos(8, 0, 8), TCBlocks.BATTERY.get());
        helper.setBlock(track, TCBlocks.TRACK_ENERGY.get());
        var loco = (traincraft.api.LocomotiveElectric<?>) helper.spawn(
                TCEntities.LOCOMOTIVE_ELECTRIC_ICE_1.get(), cells);
        loco.getEnergyStorage().extractEnergy(Integer.MAX_VALUE, false);
        helper.runAfterDelay(1, () -> {
            var battery = (traincraft.tile.TileBattery) helper.getBlockEntity(new BlockPos(8, 0, 8));
            for (int i = 0; i < 100; i++) {
                battery.getEnergyStorage().receiveEnergy(1000, false);
            }
        });
        helper.runAfterDelay(120, () -> {
            if (loco.getEnergyStorage().getEnergyStored() <= 0) {
                helper.fail("loco not charged");
                return;
            }
            helper.succeed();
        });
    }

    @GameTest(templateNamespace = NS, template = PAD, timeoutTicks = 200, required = true)
    public static void detectorSenses(GameTestHelper helper) {
        TCGameTests.layFloor(helper, 0, 0, 15, 0, 15);
        BlockPos rel = new BlockPos(8, 1, 8);
        helper.setBlock(rel, TCBlocks.TRACK_DETECTOR_FREIGHT.get());
        BlockPos abs = helper.absolutePos(rel);
        var level = helper.getLevel();
        AbstractRollingStock<?> freight = (AbstractRollingStock<?>) helper.spawn(
                TCEntities.FREIGHT_CART.get(), new BlockPos(8, 2, 8));
        var state = level.getBlockState(abs);
        state.entityInside(level, abs, freight);
        if (!level.getBlockState(abs).getValue(BlockStateProperties.POWERED)) {
            helper.fail("freight not sensed");
            return;
        }
        helper.succeed();
    }

    @GameTest(templateNamespace = NS, template = PAD, timeoutTicks = 200, required = true)
    public static void detectorRejects(GameTestHelper helper) {
        TCGameTests.layFloor(helper, 0, 0, 15, 0, 15);
        BlockPos rel = new BlockPos(8, 1, 8);
        helper.setBlock(rel, TCBlocks.TRACK_DETECTOR_FREIGHT.get());
        BlockPos abs = helper.absolutePos(rel);
        var level = helper.getLevel();
        AbstractRollingStock<?> loco = (AbstractRollingStock<?>) helper.spawn(
                TCEntities.LOCOMOTIVE_STEAM_SMALL.get(), new BlockPos(8, 2, 8));
        var state = level.getBlockState(abs);
        state.entityInside(level, abs, loco);
        if (level.getBlockState(abs).getValue(BlockStateProperties.POWERED)) {
            helper.fail("steam loco falsely sensed by freight detector");
            return;
        }
        helper.succeed();
    }

    @GameTest(templateNamespace = NS, template = PAD, timeoutTicks = 200, required = true)
    public static void boardsMobs(GameTestHelper helper) {
        TCGameTests.layFloor(helper, 0, 0, 15, 0, 15);
        BlockPos rel = new BlockPos(8, 1, 8);
        helper.setBlock(rel, TCBlocks.TRACK_BOARDING_ANIMAL.get());
        BlockPos abs = helper.absolutePos(rel);
        var level = helper.getLevel();
        AbstractRollingStock<?> stock = (AbstractRollingStock<?>) helper.spawn(
                TCEntities.CART_STOCK.get(), new BlockPos(8, 2, 8));
        var pig = helper.spawn(EntityType.PIG, new BlockPos(9, 2, 8));
        var state = level.getBlockState(abs);
        state.entityInside(level, abs, stock);
        if (!pig.isPassenger() || pig.getVehicle() != stock) {
            helper.fail("pig did not board");
            return;
        }
        helper.succeed();
    }

    @GameTest(templateNamespace = NS, template = PAD, timeoutTicks = 200, required = true)
    public static void controlsSpeed(GameTestHelper helper) {
        TCGameTests.layFloor(helper, 0, 0, 15, 0, 15);
        BlockPos rel = new BlockPos(8, 1, 8);
        helper.setBlock(rel, TCBlocks.TRACK_SPEED.get());
        BlockPos abs = helper.absolutePos(rel);
        var level = helper.getLevel();
        var loco = (traincraft.api.LocomotiveSteam<?>) helper.spawn(
                TCEntities.LOCOMOTIVE_STEAM_SMALL.get(), new BlockPos(8, 2, 8));
        var state = level.getBlockState(abs);
        state.entityInside(level, abs, loco);
        if (Math.abs(loco.getSpeedLimiter() - 0.1f) > 0.001) {
            helper.fail("limiter not set, got " + loco.getSpeedLimiter());
            return;
        }
        helper.succeed();
    }
}
