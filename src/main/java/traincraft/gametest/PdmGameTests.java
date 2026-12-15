/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.gametest;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import traincraft.api.AbstractRollingStock;
import traincraft.blocks.TCBlocks;
import traincraft.entity.TCEntities;
import traincraft.tile.TilePDMInstructionRadio;

public class PdmGameTests {

    private static final String NS = "traincraft";
    private static final String PAD = "empty_pad";

    @GameTest(templateNamespace = NS, template = PAD, timeoutTicks = 100, required = true)
    public static void dispatches(GameTestHelper helper) {
        TCGameTests.layFloor(helper, 0, 0, 15, 0, 15);
        BlockPos at = new BlockPos(2, 1, 2);
        helper.setBlock(at, TCBlocks.PDM_RADIO.get());
        TilePDMInstructionRadio radio = helper.getBlockEntity(at);
        CompoundTag on = new CompoundTag();
        on.putBoolean("activated", true);
        radio.applyConfig(on);
        AbstractRollingStock<?> loco = (AbstractRollingStock<?>) helper.spawn(
                TCEntities.LOCOMOTIVE_STEAM_SMALL.get(), new BlockPos(4, 2, 4));
        loco.setTrainID("T1");
        CompoundTag dispatch = new CompoundTag();
        dispatch.putString("funct", "dispatch");
        dispatch.putString("trainId", "T1");
        dispatch.putString("dispatch", "response");
        dispatch.putString("destination", "Berlin");
        dispatch.putInt("speedLimit", 50);
        if (!radio.applyConfig(dispatch)) {
            helper.fail("dispatch rejected");
            return;
        }
        if (!"Berlin".equals(loco.getDestination()) || loco.getSpeedLimit() != 50) {
            helper.fail("dispatch not applied");
            return;
        }
        CompoundTag unknown = new CompoundTag();
        unknown.putString("funct", "dispatch");
        unknown.putString("trainId", "nobody");
        unknown.putString("dispatch", "response");
        if (radio.applyConfig(unknown)) {
            helper.fail("unknown train accepted");
            return;
        }
        helper.succeed();
    }

    @GameTest(templateNamespace = NS, template = PAD, timeoutTicks = 100, required = true)
    public static void destinationShows(GameTestHelper helper) {
        TCGameTests.layFloor(helper, 0, 0, 15, 0, 15);
        BlockPos at = new BlockPos(2, 1, 2);
        helper.setBlock(at, TCBlocks.PDM_RADIO.get());
        TilePDMInstructionRadio radio = helper.getBlockEntity(at);
        CompoundTag on = new CompoundTag();
        on.putBoolean("activated", true);
        radio.applyConfig(on);
        AbstractRollingStock<?> loco = (AbstractRollingStock<?>) helper.spawn(
                TCEntities.LOCOMOTIVE_STEAM_SMALL.get(), new BlockPos(4, 2, 4));
        loco.setTrainID("T2");
        var player = TCGameTests.fakePlayer(helper, "tc-dispatcher");
        BlockPos abs = helper.absolutePos(at);
        player.moveTo(abs.getX() + 0.5, abs.getY(), abs.getZ() + 0.5);
        CompoundTag dispatch = new CompoundTag();
        dispatch.putString("funct", "dispatch");
        dispatch.putString("trainId", "T2");
        dispatch.putString("dispatch", "response");
        dispatch.putString("destination", "Paris");
        if (!traincraft.network.TCPackets.setMtcTile(
                helper.getLevel(), abs, dispatch, player)) {
            helper.fail("packet path rejected");
            return;
        }
        if (!"Paris".equals(loco.getDestination())) {
            helper.fail("destination not dispatched");
            return;
        }
        helper.succeed();
    }
}
