/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.gametest;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.common.util.FakePlayer;
import traincraft.api.LocomotiveElectric;
import traincraft.entity.TCEntities;

public class ElectricGameTests {

    private static final String NS = "traincraft";
    private static final String PAD = "empty_pad";

    @GameTest(templateNamespace = NS, template = PAD, timeoutTicks = 100, required = true)
    public static void redstoneFuels(GameTestHelper helper) {
        TCGameTests.layFloor(helper, 0, 0, 6, 0, 6);
        TCGameTests.layRails(helper, 2, 1, 1, 5, Blocks.RAIL);
        LocomotiveElectric<?> dust = (LocomotiveElectric<?>) helper.spawn(
                TCEntities.LOCOMOTIVE_ELECTRIC_VL_10.get(), new BlockPos(2, 2, 2));
        FakePlayer player = TCGameTests.fakePlayer(helper, "tc-sparky");
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.REDSTONE, 64));
        dust.interact(player, InteractionHand.MAIN_HAND);
        if (dust.getEnergyStorage().getEnergyStored() != 2000) {
            helper.fail("redstone charge != 2000");
            return;
        }
        if (player.getMainHandItem().getCount() != 63) {
            helper.fail("redstone not consumed");
            return;
        }
        LocomotiveElectric<?> block = (LocomotiveElectric<?>) helper.spawn(
                TCEntities.LOCOMOTIVE_ELECTRIC_VL_10.get(), new BlockPos(2, 2, 4));
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.REDSTONE_BLOCK, 2));
        block.interact(player, InteractionHand.MAIN_HAND);
        if (block.getEnergyStorage().getEnergyStored() != 18000) {
            helper.fail("redstone block charge != 18000");
            return;
        }
        helper.succeed();
    }

    @GameTest(templateNamespace = NS, template = PAD, timeoutTicks = 100, required = true)
    public static void drainValues(GameTestHelper helper) {
        TCGameTests.layFloor(helper, 0, 0, 6, 0, 6);
        LocomotiveElectric<?> minetrain = (LocomotiveElectric<?>) helper.spawn(
                TCEntities.LOCOMOTIVE_ELECTRIC_MINETRAIN.get(), new BlockPos(1, 2, 1));
        LocomotiveElectric<?> zeroed = (LocomotiveElectric<?>) helper.spawn(
                TCEntities.LOCOMOTIVE_ELECTRIC_HIGH_SPEED_ZERO_ED.get(), new BlockPos(3, 2, 3));
        LocomotiveElectric<?> vl10 = (LocomotiveElectric<?>) helper.spawn(
                TCEntities.LOCOMOTIVE_ELECTRIC_VL_10.get(), new BlockPos(5, 2, 5));
        if (minetrain.getDrainPerTick() != 80 || zeroed.getDrainPerTick() != 3
                || vl10.getDrainPerTick() != 8) {
            helper.fail("per-stock drain mismatch");
            return;
        }
        helper.succeed();
    }
}
