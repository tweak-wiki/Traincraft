/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.gametest;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import traincraft.entity.LocomotiveDieselSmall;
import traincraft.entity.LocomotiveSteamSmall;
import traincraft.entity.TCEntities;
import traincraft.liquids.TCLiquids;

public class LocomotiveGameTests {

    private static final String NS = "traincraft";
    private static final String PAD = "empty_pad";

    private static void railBed(GameTestHelper helper) {
        TCGameTests.layFloor(helper, 0, 0, 15, 0, 15);
        TCGameTests.layRails(helper, 2, 1, 1, 14, Blocks.RAIL);
    }

    @GameTest(templateNamespace = NS, template = PAD, timeoutTicks = 300, required = true)
    public static void steamThrottle(GameTestHelper helper) {
        railBed(helper);
        LocomotiveSteamSmall loco = helper.spawn(TCEntities.LOCOMOTIVE_STEAM_SMALL.get(), new BlockPos(2, 2, 1));
        TCGameTests.fuelSteam(loco);
        TCGameTests.seatDriver(loco, TCGameTests.fakePlayer(helper, "tc-driver"), 0f);
        helper.succeedWhen(() -> {
            if (loco.getTravelDistance() < 3.0) {
                helper.fail("steam loco did not move under throttle");
            }
        });
    }

    @GameTest(templateNamespace = NS, template = PAD, timeoutTicks = 200, required = true)
    public static void steamFuelGate(GameTestHelper helper) {
        railBed(helper);
        LocomotiveSteamSmall loco = helper.spawn(TCEntities.LOCOMOTIVE_STEAM_SMALL.get(), new BlockPos(2, 2, 1));
        // Cold boiler, dry tank: gate shut.
        TCGameTests.seatDriver(loco, TCGameTests.fakePlayer(helper, "tc-driver"), 0f);
        helper.runAtTickTime(100, () -> {
            if (loco.getTravelDistance() > 0.01) {
                helper.fail("unfuelled steam loco moved");
            } else {
                helper.succeed();
            }
        });
    }

    @GameTest(templateNamespace = NS, template = PAD, timeoutTicks = 100, required = true)
    public static void whistleFires(GameTestHelper helper) {
        railBed(helper);
        LocomotiveSteamSmall loco = helper.spawn(TCEntities.LOCOMOTIVE_STEAM_SMALL.get(), new BlockPos(2, 2, 1));
        FakePlayer player = TCGameTests.fakePlayer(helper, "tc-whistler");
        player.setShiftKeyDown(true);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.STICK));
        InteractionResult result = loco.interact(player, InteractionHand.MAIN_HAND);
        if (result != InteractionResult.SUCCESS) {
            helper.fail("whistle interaction rejected");
            return;
        }
        if (loco.whistleBlasts() != 1) {
            helper.fail("whistle handler did not fire");
            return;
        }
        helper.succeed();
    }

    @GameTest(templateNamespace = NS, template = PAD, timeoutTicks = 300, required = true)
    public static void dieselThrottle(GameTestHelper helper) {
        railBed(helper);
        LocomotiveDieselSmall loco = helper.spawn(TCEntities.LOCOMOTIVE_DIESEL_SMALL.get(), new BlockPos(2, 2, 1));
        loco.getFluidTank(null).fill(new FluidStack(TCLiquids.DIESEL.get(), 4000), IFluidHandler.FluidAction.EXECUTE);
        TCGameTests.seatDriver(loco, TCGameTests.fakePlayer(helper, "tc-driver"), 0f);
        helper.succeedWhen(() -> {
            if (loco.getTravelDistance() < 3.0) {
                helper.fail("diesel loco did not move under throttle");
            }
        });
    }

    @GameTest(templateNamespace = NS, template = PAD, timeoutTicks = 200, required = true)
    public static void dieselDrain(GameTestHelper helper) {
        railBed(helper);
        LocomotiveDieselSmall loco = helper.spawn(TCEntities.LOCOMOTIVE_DIESEL_SMALL.get(), new BlockPos(2, 2, 1));
        loco.getFluidTank(null).fill(new FluidStack(TCLiquids.DIESEL.get(), 4000), IFluidHandler.FluidAction.EXECUTE);
        TCGameTests.seatDriver(loco, TCGameTests.fakePlayer(helper, "tc-driver"), 0f);
        helper.runAtTickTime(120, () -> {
            int left = loco.getFluidTank(null).getFluidInTank(0).getAmount();
            if (left >= 4000) {
                helper.fail("diesel fuel did not drain while moving (left=" + left + ")");
            } else {
                helper.succeed();
            }
        });
    }
}
