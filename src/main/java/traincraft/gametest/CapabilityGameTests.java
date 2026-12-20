/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.gametest;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.IItemHandler;
import traincraft.blocks.TCBlocks;
import traincraft.blocks.distillery.TileDistillery;
import traincraft.entity.TCEntities;
import traincraft.entity.rollingstock.EntityFreightCart;
import traincraft.items.ItemCanister;
import traincraft.items.TCItems;
import traincraft.liquids.TCLiquids;
import traincraft.tile.TileBattery;

public class CapabilityGameTests {

    private static final String NS = "traincraft";
    private static final String PAD = "empty_pad";

    @GameTest(templateNamespace = NS, template = PAD, timeoutTicks = 100, required = true)
    public static void distilleryItemViaCapability(GameTestHelper helper) {
        TCGameTests.layFloor(helper, 0, 0, 15, 0, 15);
        helper.setBlock(new BlockPos(2, 1, 2), TCBlocks.DISTILLERY.get());
        TileDistillery be = helper.getBlockEntity(new BlockPos(2, 1, 2));
        IItemHandler handler = helper.getLevel().getCapability(Capabilities.ItemHandler.BLOCK,
            helper.absolutePos(new BlockPos(2, 1, 2)),
            helper.getBlockState(new BlockPos(2, 1, 2)), be, Direction.UP);
        if (handler == null) {
            helper.fail("distillery exposes no item capability");
            return;
        }
        handler.insertItem(TileDistillery.INPUT_SLOT, new ItemStack(TCItems.OIL_SAND.get(), 2), false);
        if (be.getItemHandler().getStackInSlot(TileDistillery.INPUT_SLOT).isEmpty()) {
            helper.fail("capability insert did not land in the input slot");
            return;
        }
        helper.succeed();
    }

    @GameTest(templateNamespace = NS, template = PAD, timeoutTicks = 100, required = true)
    public static void distilleryFluidViaCapability(GameTestHelper helper) {
        TCGameTests.layFloor(helper, 0, 0, 15, 0, 15);
        helper.setBlock(new BlockPos(2, 1, 2), TCBlocks.DISTILLERY.get());
        TileDistillery be = helper.getBlockEntity(new BlockPos(2, 1, 2));
        var tank = helper.getLevel().getCapability(Capabilities.FluidHandler.BLOCK,
            helper.absolutePos(new BlockPos(2, 1, 2)),
            helper.getBlockState(new BlockPos(2, 1, 2)), be, Direction.UP);
        if (tank == null) {
            helper.fail("distillery exposes no fluid capability");
            return;
        }
        tank.fill(new FluidStack(TCLiquids.REFINED_FUEL.get(), 500), IFluidHandler.FluidAction.EXECUTE);
        if (be.getFluidTank().getFluidAmount() != 500) {
            helper.fail("capability fill did not land in the tank");
            return;
        }
        helper.succeed();
    }

    @GameTest(templateNamespace = NS, template = PAD, timeoutTicks = 100, required = true)
    public static void batteryEnergyViaCapability(GameTestHelper helper) {
        TCGameTests.layFloor(helper, 0, 0, 15, 0, 15);
        helper.setBlock(new BlockPos(2, 1, 2), TCBlocks.BATTERY.get());
        TileBattery be = helper.getBlockEntity(new BlockPos(2, 1, 2));
        var storage = helper.getLevel().getCapability(Capabilities.EnergyStorage.BLOCK,
            helper.absolutePos(new BlockPos(2, 1, 2)),
            helper.getBlockState(new BlockPos(2, 1, 2)), be, Direction.UP);
        if (storage == null) {
            helper.fail("battery exposes no energy capability");
            return;
        }
        storage.receiveEnergy(1000, false);
        if (be.getEnergyStorage().getEnergyStored() != 1000) {
            helper.fail("capability charge did not land in the battery");
            return;
        }
        helper.succeed();
    }

    @GameTest(templateNamespace = NS, template = PAD, timeoutTicks = 100, required = true)
    public static void canisterFluidViaCapability(GameTestHelper helper) {
        TCGameTests.layFloor(helper, 0, 0, 15, 0, 15);
        ItemStack canister = new ItemStack(TCItems.CANISTER.get());
        var handler = net.neoforged.neoforge.fluids.FluidUtil.getFluidHandler(canister);
        if (handler.isEmpty()) {
            helper.fail("canister exposes no fluid handler capability");
            return;
        }
        var cap = handler.get();
        FluidStack water = new FluidStack(net.minecraft.world.level.material.Fluids.WATER, 5000);
        if (cap.fill(water, IFluidHandler.FluidAction.SIMULATE) != 5000
            || !cap.getFluidInTank(0).isEmpty()) {
            helper.fail("SIMULATE fill mutated the canister");
            return;
        }
        if (cap.fill(water, IFluidHandler.FluidAction.EXECUTE) != 5000
            || ItemCanister.getStored(cap.getContainer()).getAmount() != 5000) {
            helper.fail("EXECUTE fill did not store 5000 mB");
            return;
        }
        FluidStack drained = cap.drain(2000, IFluidHandler.FluidAction.EXECUTE);
        if (drained.getAmount() != 2000
            || ItemCanister.getStored(cap.getContainer()).getAmount() != 3000) {
            helper.fail("EXECUTE drain did not leave 3000 mB");
            return;
        }
        helper.succeed();
    }

    @GameTest(templateNamespace = NS, template = PAD, timeoutTicks = 100, required = true)
    public static void freightItemViaCapability(GameTestHelper helper) {
        TCGameTests.layFloor(helper, 0, 0, 15, 0, 15);
        TCGameTests.layRails(helper, 2, 1, 1, 14, net.minecraft.world.level.block.Blocks.RAIL);
        EntityFreightCart cart = helper.spawn(TCEntities.FREIGHT_CART.get(), new BlockPos(2, 2, 4));
        IItemHandler handler = cart.getCapability(Capabilities.ItemHandler.ENTITY);
        if (handler == null) {
            helper.fail("freight cart exposes no item capability");
            return;
        }
        handler.insertItem(0, new ItemStack(Items.DIRT, 3), false);
        if (cart.getInventory(null).getStackInSlot(0).isEmpty()) {
            helper.fail("capability insert did not land in cargo");
            return;
        }
        helper.succeed();
    }
}
