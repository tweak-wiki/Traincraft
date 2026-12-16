/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.gametest;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import traincraft.blocks.TCBlocks;
import traincraft.tile.TileBattery;
import traincraft.tile.TileDieselGenerator;
import traincraft.tile.TileWaterWheel;
import traincraft.tile.TileWindMill;

public class EnergyGameTests {

    private static final String NS = "traincraft";
    private static final String PAD = "empty_pad";

    @GameTest(templateNamespace = NS, template = PAD, timeoutTicks = 200, required = true)
    public static void waterWheelGenerates(GameTestHelper helper) {
        TCGameTests.layFloor(helper, 0, 0, 15, 0, 15);
        helper.setBlock(new BlockPos(2, 1, 2), TCBlocks.WATER_WHEEL.get());
        // Source two away: flow reaches (2,1,3) as flowing water, adjacent to the wheel.
        helper.setBlock(new BlockPos(2, 1, 4), Blocks.WATER);
        TileWaterWheel be = helper.getBlockEntity(new BlockPos(2, 1, 2));
        if (be == null) {
            helper.fail("water wheel block entity missing");
            return;
        }
        helper.succeedWhen(() -> {
            if (be.getEnergyStorage().getEnergyStored() <= 0) {
                helper.fail("water wheel generated no energy yet");
            }
        });
    }

    @GameTest(templateNamespace = NS, template = PAD, timeoutTicks = 200, required = true)
    public static void wheelNeedsFlow(GameTestHelper helper) {
        TCGameTests.layFloor(helper, 0, 0, 15, 0, 15);
        helper.setBlock(new BlockPos(2, 1, 2), TCBlocks.WATER_WHEEL.get());
        // Enclosed source: cannot flow, stays a source block against the wheel.
        helper.setBlock(new BlockPos(2, 1, 3), Blocks.WATER);
        helper.setBlock(new BlockPos(2, 2, 3), Blocks.STONE);
        helper.setBlock(new BlockPos(1, 1, 3), Blocks.STONE);
        helper.setBlock(new BlockPos(3, 1, 3), Blocks.STONE);
        helper.setBlock(new BlockPos(2, 1, 4), Blocks.STONE);
        TileWaterWheel be = helper.getBlockEntity(new BlockPos(2, 1, 2));
        helper.runAtTickTime(60, () -> {
            if (be == null || be.getEnergyStorage().getEnergyStored() != 0) {
                helper.fail("water wheel generated from still water");
            } else {
                helper.succeed();
            }
        });
    }

    @GameTest(templateNamespace = NS, template = PAD, timeoutTicks = 200, required = true)
    public static void windMillGenerates(GameTestHelper helper) {
        TCGameTests.layFloor(helper, 0, 0, 15, 0, 15);
        helper.setBlock(new BlockPos(2, 1, 2), TCBlocks.WIND_MILL.get());
        TileWindMill be = helper.getBlockEntity(new BlockPos(2, 1, 2));
        if (be == null) {
            helper.fail("wind mill block entity missing");
            return;
        }
        if (TileWindMill.productionFor(10, 64) != 170 || TileWindMill.productionFor(10, -60) != 0) {
            helper.fail("wind production formula wrong");
            return;
        }
        // Test structures sit at y -60 where the altitude term kills output, so
        // drive ticks at a fabricated altitude: the storage path is what matters.
        BlockPos high = helper.absolutePos(new BlockPos(2, 1, 2)).atY(64);
        for (int i = 0; i < 5; i++) {
            TileWindMill.serverTick(helper.getLevel(), high,
                    helper.getBlockState(new BlockPos(2, 1, 2)), be);
        }
        if (be.getEnergyStorage().getEnergyStored() <= 0) {
            helper.fail("wind mill stored no energy");
            return;
        }
        helper.succeed();
    }

    @GameTest(templateNamespace = NS, template = PAD, timeoutTicks = 400, required = true)
    public static void windmillNeedsSky(GameTestHelper helper) {
        TCGameTests.layFloor(helper, 0, 0, 15, 0, 15);
        helper.setBlock(new BlockPos(2, 1, 2), TCBlocks.WIND_MILL.get());
        helper.setBlock(new BlockPos(8, 1, 8), TCBlocks.WIND_MILL.get());
        for (int x = 1; x <= 3; x++) {
            for (int z = 1; z <= 3; z++) {
                helper.setBlock(new BlockPos(x, 2, z), Blocks.STONE);
            }
        }
        TileWindMill covered = helper.getBlockEntity(new BlockPos(2, 1, 2));
        TileWindMill open = helper.getBlockEntity(new BlockPos(8, 1, 8));
        if (covered == null || open == null) {
            helper.fail("wind mill block entity missing");
            return;
        }
        // Sky check runs every 120 ticks against real blocks above the mill.
        helper.runAtTickTime(150, () -> {
            if (covered.getStandsOpen() != 1 || open.getStandsOpen() != 0) {
                helper.fail("sky gate wrong: covered=" + covered.getStandsOpen()
                        + " open=" + open.getStandsOpen());
            } else {
                helper.succeed();
            }
        });
    }

    @GameTest(templateNamespace = NS, template = PAD, timeoutTicks = 200, required = true)
    public static void dieselGenerates(GameTestHelper helper) {
        TCGameTests.layFloor(helper, 0, 0, 15, 0, 15);
        helper.setBlock(new BlockPos(2, 1, 2), TCBlocks.GENERATOR_DIESEL.get());
        TileDieselGenerator be = helper.getBlockEntity(new BlockPos(2, 1, 2));
        if (be == null) {
            helper.fail("diesel generator block entity missing");
            return;
        }
        be.getItemHandler().insertItem(0, new ItemStack(Items.COAL, 2), false);
        helper.succeedWhen(() -> {
            if (be.getEnergyStorage().getEnergyStored() <= 0) {
                helper.fail("diesel generator generated no energy yet");
            }
        });
    }

    @GameTest(templateNamespace = NS, template = PAD, timeoutTicks = 100, required = true)
    public static void batteryStores(GameTestHelper helper) {
        TCGameTests.layFloor(helper, 0, 0, 15, 0, 15);
        helper.setBlock(new BlockPos(2, 1, 2), TCBlocks.BATTERY.get());
        TileBattery be = helper.getBlockEntity(new BlockPos(2, 1, 2));
        if (be == null) {
            helper.fail("battery block entity missing");
            return;
        }
        int taken = be.getEnergyStorage().receiveEnergy(1000, false);
        if (taken != 1000 || be.getEnergyStorage().getEnergyStored() != 1000) {
            helper.fail("battery did not store energy");
            return;
        }
        helper.succeed();
    }

    @GameTest(templateNamespace = NS, template = PAD, timeoutTicks = 200, required = true)
    public static void windmillFollowsWind(GameTestHelper helper) {
        TCGameTests.layFloor(helper, 0, 0, 15, 0, 15);
        var level = helper.getLevel();
        var wind = traincraft.world.TCWorldWind.get(level);
        // At y=0 the altitude term vanishes, isolating the wind term.
        BlockPos flat = helper.absolutePos(new BlockPos(2, 1, 2)).atY(0);
        helper.setBlock(new BlockPos(2, 1, 2), TCBlocks.WIND_MILL.get());
        TileWindMill mill = helper.getBlockEntity(new BlockPos(2, 1, 2));
        var state = helper.getBlockState(new BlockPos(2, 1, 2));
        wind.setWindStrength(0);
        for (int i = 0; i < 5; i++) {
            TileWindMill.serverTick(level, flat, state, mill);
        }
        if (mill.getEnergyStorage().getEnergyStored() != 0) {
            helper.fail("windless mill generated energy");
            return;
        }
        wind.setWindStrength(50);
        for (int i = 0; i < 5; i++) {
            TileWindMill.serverTick(level, flat, state, mill);
        }
        if (mill.getEnergyStorage().getEnergyStored() <= 0) {
            helper.fail("windy mill generated nothing");
            return;
        }
        helper.succeed();
    }
}
