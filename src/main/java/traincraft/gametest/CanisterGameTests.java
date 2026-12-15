/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.gametest;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.fluids.FluidStack;
import traincraft.items.ItemCanister;
import traincraft.items.TCItems;

public class CanisterGameTests {

    private static final String NS = "traincraft";
    private static final String PAD = "empty_pad";

    @GameTest(templateNamespace = NS, template = PAD, timeoutTicks = 100, required = true)
    public static void fillAndEmpty(GameTestHelper helper) {
        ItemStack can = new ItemStack(TCItems.CANISTER.get());
        if (ItemCanister.fill(can, new FluidStack(Fluids.WATER, 1000), 1000) != 1000) {
            helper.fail("first fill did not take 1000 mB");
            return;
        }
        if (ItemCanister.getStored(can).getAmount() != 1000) {
            helper.fail("stored amount wrong after first fill");
            return;
        }
        if (ItemCanister.fill(can, new FluidStack(Fluids.WATER, 1000), 1000) != 1000) {
            helper.fail("second fill did not take 1000 mB");
            return;
        }
        if (ItemCanister.drain(can, 500).getAmount() != 500) {
            helper.fail("drain did not return 500 mB");
            return;
        }
        if (ItemCanister.getStored(can).getAmount() != 1500) {
            helper.fail("stored amount wrong after drain");
            return;
        }
        if (ItemCanister.fill(can, new FluidStack(Fluids.LAVA, 500), 500) != 0) {
            helper.fail("canister mixed water and lava");
            return;
        }
        helper.succeed();
    }

    @GameTest(templateNamespace = NS, template = PAD, timeoutTicks = 100, required = true)
    public static void picksUpSource(GameTestHelper helper) {
        TCGameTests.layFloor(helper, 0, 0, 15, 0, 15);
        helper.setBlock(new BlockPos(2, 1, 2), Blocks.WATER);
        FakePlayer player = TCGameTests.fakePlayer(helper, "tc-sipper");
        BlockPos abs = helper.absolutePos(new BlockPos(2, 1, 2));
        player.setPos(abs.getX() + 0.5, abs.getY() + 3, abs.getZ() + 0.5);
        player.setXRot(90.0f);
        player.setYRot(0f);
        ItemStack can = new ItemStack(TCItems.CANISTER.get());
        player.setItemInHand(InteractionHand.MAIN_HAND, can);
        InteractionResultHolder<ItemStack> result =
            TCItems.CANISTER.get().use(helper.getLevel(), player, InteractionHand.MAIN_HAND);
        if (!result.getResult().consumesAction()) {
            helper.fail("canister use did not consume the action");
            return;
        }
        if (ItemCanister.getStored(can).getFluid() != Fluids.WATER) {
            helper.fail("canister did not pick up water");
            return;
        }
        if (!helper.getBlockState(new BlockPos(2, 1, 2)).isAir()) {
            helper.fail("water source was not consumed");
            return;
        }
        helper.succeed();
    }

    @GameTest(templateNamespace = NS, template = PAD, timeoutTicks = 100, required = true)
    public static void migratesLegacyData(GameTestHelper helper) {
        ItemStack legacy = new ItemStack(TCItems.CANISTER.get());
        net.minecraft.nbt.CompoundTag tag = new net.minecraft.nbt.CompoundTag();
        tag.putString("stored_fluid", "minecraft:water");
        tag.putInt("stored_amount", 500);
        legacy.set(net.minecraft.core.component.DataComponents.CUSTOM_DATA,
            net.minecraft.world.item.component.CustomData.of(tag));
        FluidStack stored = ItemCanister.getStored(legacy);
        if (stored.isEmpty() || stored.getFluid() != Fluids.WATER || stored.getAmount() != 500) {
            helper.fail("legacy canister data did not migrate");
            return;
        }
        ItemCanister.fill(legacy, new FluidStack(Fluids.WATER, 500), 500);
        net.minecraft.world.item.component.CustomData after =
            legacy.get(net.minecraft.core.component.DataComponents.CUSTOM_DATA);
        if (after != null && after.copyTag().contains("stored_fluid", 8)) {
            helper.fail("legacy keys not stripped after typed write");
            return;
        }
        helper.succeed();
    }
}
