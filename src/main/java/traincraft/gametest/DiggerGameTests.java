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
import net.minecraft.world.level.block.Blocks;
import traincraft.entity.TCEntities;
import traincraft.entity.digger.EntityRotativeDigger;
import traincraft.items.TCItems;

public class DiggerGameTests {

    private static final String NS = "traincraft";
    private static final String PAD = "empty_pad";

    @GameTest(templateNamespace = NS, template = PAD, timeoutTicks = 100, required = true)
    public static void spawns(GameTestHelper helper) {
        TCGameTests.layFloor(helper, 0, 0, 15, 0, 15);
        var player = TCGameTests.fakePlayer(helper, "tc-miner");
        var floor = helper.absolutePos(new BlockPos(8, 1, 8));
        player.moveTo(floor.getX() + 0.5, floor.getY() + 2, floor.getZ() + 0.5, 0, 90);
        ItemStack stack = new ItemStack(TCItems.ROTATIVE_DIGGER.get());
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        stack.getItem().use(helper.getLevel(), player, InteractionHand.MAIN_HAND);
        var box = new net.minecraft.world.phys.AABB(floor).inflate(6);
        if (helper.getLevel().getEntitiesOfClass(EntityRotativeDigger.class, box).isEmpty()) {
            helper.fail("digger item spawned nothing");
            return;
        }
        helper.succeed();
    }

    @GameTest(templateNamespace = NS, template = PAD, timeoutTicks = 200, required = true)
    public static void bores(GameTestHelper helper) {
        TCGameTests.layFloor(helper, 0, 0, 15, 0, 15);
        BlockPos rel = new BlockPos(2, 2, 2);
        EntityRotativeDigger digger = (EntityRotativeDigger) helper.spawn(
                TCEntities.ROTATIVE_DIGGER.get(), rel);
        digger.setYRot(0);
        // Drill head sits ~5 blocks ahead of a yaw-0 digger; derive it live.
        var origin = helper.absolutePos(new BlockPos(0, 0, 0));
        BlockPos stone = new BlockPos(
                (int) Math.floor(digger.getX() - 0.5) - origin.getX(),
                (int) Math.floor(digger.getY() + 0.7) - origin.getY(),
                (int) Math.floor(digger.getZ() + 5.4 - 0.5) - origin.getZ());
        helper.setBlock(stone, Blocks.STONE);
        ItemStack canister = new ItemStack(TCItems.CANISTER.get());
        traincraft.items.ItemCanister.fill(canister,
                new net.neoforged.neoforge.fluids.FluidStack(
                        traincraft.liquids.TCLiquids.REFINED_FUEL.get(), 1000),
                1000);
        var player = TCGameTests.fakePlayer(helper, "tc-miner");
        player.setItemInHand(InteractionHand.MAIN_HAND, canister);
        digger.interact(player, InteractionHand.MAIN_HAND);
        if (digger.getFuel() <= 0) {
            helper.fail("canister did not refuel");
            return;
        }
        digger.pressKey(9);
        helper.runAfterDelay(20, () -> {
            if (!helper.getLevel().getBlockState(helper.absolutePos(stone)).isAir()) {
                helper.fail("drill head did not bore");
                return;
            }
            helper.succeed();
        });
    }
}
