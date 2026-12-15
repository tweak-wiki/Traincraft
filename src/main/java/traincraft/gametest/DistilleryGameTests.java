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
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import traincraft.blocks.TCBlocks;
import traincraft.blocks.distillery.TileDistillery;
import traincraft.items.ItemCanister;
import traincraft.items.TCItems;
import traincraft.liquids.TCLiquids;

public class DistilleryGameTests {

    private static final String NS = "traincraft";
    private static final String PAD = "empty_pad";

    private static TileDistillery place(GameTestHelper helper) {
        TCGameTests.layFloor(helper, 0, 0, 15, 0, 15);
        helper.setBlock(new BlockPos(2, 1, 2), TCBlocks.DISTILLERY.get());
        return helper.getBlockEntity(new BlockPos(2, 1, 2));
    }

    @GameTest(templateNamespace = NS, template = PAD, timeoutTicks = 1000, required = true)
    public static void dieselFirst(GameTestHelper helper) {
        TileDistillery be = place(helper);
        if (be == null) {
            helper.fail("distillery block entity missing");
            return;
        }
        be.getItemHandler().insertItem(TileDistillery.INPUT_SLOT, new ItemStack(TCItems.OIL_SAND.get(), 2), false);
        be.getItemHandler().insertItem(TileDistillery.BURN_SLOT, new ItemStack(Items.COAL, 4), false);
        helper.succeedWhen(() -> {
            boolean enough = be.getFluidTank().getFluidAmount() >= 250;
            boolean right = be.getFluidTank().getFluid().getFluid() == TCLiquids.DIESEL.get();
            if (!enough || !right) {
                helper.fail("distillery has not produced diesel yet");
            }
        });
    }

    @GameTest(templateNamespace = NS, template = PAD, timeoutTicks = 1000, required = true)
    public static void refinedSecond(GameTestHelper helper) {
        TileDistillery be = place(helper);
        if (be == null) {
            helper.fail("distillery block entity missing");
            return;
        }
        be.getFluidTank().fill(new FluidStack(TCLiquids.DIESEL.get(), 250),
            IFluidHandler.FluidAction.EXECUTE);
        be.getItemHandler().insertItem(TileDistillery.BURN_SLOT, new ItemStack(Items.COAL, 4), false);
        helper.succeedWhen(() -> {
            boolean enough = be.getFluidTank().getFluidAmount() >= 250;
            boolean right = be.getFluidTank().getFluid().getFluid() == TCLiquids.REFINED_FUEL.get();
            if (!enough || !right) {
                helper.fail("distillery has not refined diesel yet");
            }
        });
    }

    @GameTest(templateNamespace = NS, template = PAD, timeoutTicks = 200, required = true)
    public static void fillsContainer(GameTestHelper helper) {
        TileDistillery be = place(helper);
        if (be == null) {
            helper.fail("distillery block entity missing");
            return;
        }
        be.getFluidTank().fill(new FluidStack(TCLiquids.REFINED_FUEL.get(), 2000),
            IFluidHandler.FluidAction.EXECUTE);
        be.getItemHandler().insertItem(TileDistillery.CONTAINER_INPUT_SLOT,
            new ItemStack(TCItems.CANISTER.get()), false);
        helper.succeedWhen(() -> {
            ItemStack out = be.getItemHandler().getStackInSlot(TileDistillery.CONTAINER_OUTPUT_SLOT);
            if (out.isEmpty() || ItemCanister.getStored(out).getAmount() <= 0) {
                helper.fail("container not filled from tank yet");
            }
        });
    }
}
