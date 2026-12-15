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
        helper.setBlock(new BlockPos(2, 1, 3), Blocks.WATER);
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

    @GameTest(templateNamespace = NS, template = PAD, timeoutTicks = 100, required = true)
    public static void windMillGenerates(GameTestHelper helper) {
        TCGameTests.layFloor(helper, 0, 0, 15, 0, 15);
        helper.setBlock(new BlockPos(2, 1, 2), TCBlocks.WIND_MILL.get());
        TileWindMill be = helper.getBlockEntity(new BlockPos(2, 1, 2));
        if (be == null) {
            helper.fail("wind mill block entity missing");
            return;
        }
        // GameTest chunks have no computed skylight, so drive the generation math directly.
        TileWindMill.generate(be, 10);
        if (be.getEnergyStorage().getEnergyStored() != 50) {
            helper.fail("wind mill did not convert wind to energy");
            return;
        }
        helper.succeed();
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
}
