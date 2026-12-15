/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.gametest;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.phys.Vec3;
import traincraft.api.AbstractRollingStock;
import traincraft.blocks.TCBlocks;
import traincraft.entity.TCEntities;
import traincraft.tile.TileATOTransmitterStopPoint;
import traincraft.tile.TileInfoGrabberDestination;
import traincraft.tile.TileInfoGrabberMTC;
import traincraft.tile.TileInfoTransmitterMTC;
import traincraft.tile.TileInfoTransmitterSpeed;

public class MtcGameTests {

    private static final String NS = "traincraft";
    private static final String PAD = "empty_pad";

    private static AbstractRollingStock<?> locoIn(GameTestHelper helper, BlockPos tilePos) {
        // Inside the 2x2x2 scan box above the tile.
        return (AbstractRollingStock<?>) helper.spawn(TCEntities.LOCOMOTIVE_STEAM_SMALL.get(),
                tilePos.offset(0, 1, 0));
    }

    @GameTest(templateNamespace = NS, template = PAD, timeoutTicks = 100, required = true)
    public static void speedTransmits(GameTestHelper helper) {
        TCGameTests.layFloor(helper, 0, 0, 15, 0, 15);
        BlockPos at = new BlockPos(2, 1, 2);
        helper.setBlock(at, TCBlocks.MTC_TRANSMITTER_SPEED.get());
        TileInfoTransmitterSpeed tile = helper.getBlockEntity(at);
        CompoundTag tag = new CompoundTag();
        tag.putBoolean("activated", true);
        tag.putInt("setSpeed", 60);
        tag.putInt("nextSpeedLimit", 30);
        tag.putDouble("changeX", 100);
        tag.putDouble("changeY", 64);
        tag.putDouble("changeZ", 200);
        tag.putBoolean("enforceSpeedLimits", true);
        tile.applyConfig(tag);
        AbstractRollingStock<?> loco = locoIn(helper, at);
        helper.runAfterDelay(5, () -> {
            if (loco.getSpeedLimit() != 60) {
                helper.fail("speed not transmitted, got " + loco.getSpeedLimit());
                return;
            }
            if (loco.getNextSpeedLimit() != 30 || loco.getChangeX() != 100) {
                helper.fail("next speed not transmitted");
                return;
            }
            if (loco.getMtcStatus() != 1 || !loco.enforcesSpeedLimits()) {
                helper.fail("status/enforce not transmitted");
                return;
            }
            helper.succeed();
        });
    }

    @GameTest(templateNamespace = NS, template = PAD, timeoutTicks = 100, required = true)
    public static void statusTransmits(GameTestHelper helper) {
        TCGameTests.layFloor(helper, 0, 0, 15, 0, 15);
        BlockPos at = new BlockPos(2, 1, 2);
        helper.setBlock(at, TCBlocks.MTC_TRANSMITTER_MTC.get());
        TileInfoTransmitterMTC tile = helper.getBlockEntity(at);
        CompoundTag tag = new CompoundTag();
        tag.putBoolean("activated", true);
        tag.putInt("mtcInfo", 1);
        tag.putInt("mtcType", 2);
        tag.putString("serverUUID", "radio-1");
        tag.putString("signalBlock", "S1");
        tag.putBoolean("enforceSpeedLimits", true);
        tile.applyConfig(tag);
        AbstractRollingStock<?> loco = locoIn(helper, at);
        helper.runAfterDelay(5, () -> {
            if (loco.getMtcStatus() != 1 || loco.getMtcType() != 2) {
                helper.fail("status/type not transmitted");
                return;
            }
            if (!"radio-1".equals(loco.getServerUUID())
                    || !"S1".equals(loco.getSignalBlock())) {
                helper.fail("uuid/signal not transmitted");
                return;
            }
            helper.succeed();
        });
    }

    @GameTest(templateNamespace = NS, template = PAD, timeoutTicks = 100, required = true)
    public static void atoStops(GameTestHelper helper) {
        TCGameTests.layFloor(helper, 0, 0, 15, 0, 15);
        BlockPos at = new BlockPos(2, 1, 2);
        helper.setBlock(at, TCBlocks.ATO_STOP_TRANSMITTER.get());
        TileATOTransmitterStopPoint tile = helper.getBlockEntity(at);
        CompoundTag tag = new CompoundTag();
        tag.putBoolean("activated", true);
        tag.putDouble("stopX", 50);
        tag.putDouble("stopY", 64);
        tag.putDouble("stopZ", 60);
        tile.applyConfig(tag);
        AbstractRollingStock<?> loco = locoIn(helper, at);
        loco.setMtcStatus(1);
        helper.runAfterDelay(5, () -> {
            if (loco.getStopX() != 50 || loco.getStopZ() != 60) {
                helper.fail("stop point not transmitted");
                return;
            }
            helper.succeed();
        });
    }

    @GameTest(templateNamespace = NS, template = PAD, timeoutTicks = 100, required = true)
    public static void receiverReads(GameTestHelper helper) {
        TCGameTests.layFloor(helper, 0, 0, 15, 0, 15);
        BlockPos at = new BlockPos(2, 1, 2);
        helper.setBlock(at, TCBlocks.MTC_RECEIVER.get());
        TileInfoGrabberMTC tile = helper.getBlockEntity(at);
        CompoundTag tag = new CompoundTag();
        tag.putBoolean("activated", true);
        tile.applyConfig(tag);
        AbstractRollingStock<?> loco = locoIn(helper, at);
        loco.setTrainLevel("2");
        loco.setTrainID("T1");
        helper.runAfterDelay(5, () -> {
            if (!"2".equals(tile.getTrainLevel()) || !"T1".equals(tile.getTrainID())) {
                helper.fail("receiver did not read train");
                return;
            }
            if (!tile.isTrainOverSensor()) {
                helper.fail("presence flag not set");
                return;
            }
            int signal = helper.getLevel().getSignal(
                    helper.absolutePos(at), Direction.UP);
            if (signal != 15) {
                helper.fail("redstone not emitted, got " + signal);
                return;
            }
            helper.succeed();
        });
    }

    @GameTest(templateNamespace = NS, template = PAD, timeoutTicks = 100, required = true)
    public static void destinationReads(GameTestHelper helper) {
        TCGameTests.layFloor(helper, 0, 0, 15, 0, 15);
        BlockPos at = new BlockPos(2, 1, 2);
        helper.setBlock(at, TCBlocks.MTC_DESTINATION.get());
        TileInfoGrabberDestination tile = helper.getBlockEntity(at);
        CompoundTag tag = new CompoundTag();
        tag.putBoolean("activated", true);
        tile.applyConfig(tag);
        AbstractRollingStock<?> loco = locoIn(helper, at);
        loco.setDestination("Berlin");
        helper.runAfterDelay(5, () -> {
            if (!"Berlin".equals(tile.getTrainDestination()) || !tile.isTrainThere()) {
                helper.fail("destination not read");
                return;
            }
            helper.succeed();
        });
    }

    @GameTest(templateNamespace = NS, template = PAD, timeoutTicks = 500, required = true)
    public static void speedEnforced(GameTestHelper helper) {
        TCGameTests.layFloor(helper, 0, 0, 15, 0, 15);
        AbstractRollingStock<?> loco = (AbstractRollingStock<?>) helper.spawn(
                TCEntities.LOCOMOTIVE_STEAM_SMALL.get(), new BlockPos(8, 2, 8));
        loco.setSpeedLimit(20);
        loco.setEnforceSpeedLimits(true);
        loco.setDeltaMovement(new Vec3(2.0, 0, 0));
        double initial = loco.getSpeedKmh();
        helper.runAfterDelay(400, () -> {
            double now = loco.getSpeedKmh();
            if (now >= initial - 5) {
                helper.fail("overspeed not braked: " + initial + " -> " + now);
                return;
            }
            helper.succeed();
        });
    }

    @GameTest(templateNamespace = NS, template = PAD, timeoutTicks = 100, required = true)
    public static void atoToggle(GameTestHelper helper) {
        TCGameTests.layFloor(helper, 0, 0, 15, 0, 15);
        AbstractRollingStock<?> loco = (AbstractRollingStock<?>) helper.spawn(
                TCEntities.LOCOMOTIVE_ELECTRIC_ICE_1.get(), new BlockPos(8, 2, 8));
        loco.setMtcStatus(1);
        loco.setMtcType(2);
        var player = TCGameTests.fakePlayer(helper, "tc-driver");
        loco.pressKey(16, player);
        if (loco.getAtoStatus() != 1) {
            helper.fail("ATO did not engage");
            return;
        }
        loco.pressKey(17, player);
        if (!loco.isMtcOverride() || loco.getMtcStatus() != 0) {
            helper.fail("MTC override did not clear state");
            return;
        }
        helper.succeed();
    }
}
