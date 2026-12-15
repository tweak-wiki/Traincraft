/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.gametest;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import traincraft.items.TCItems;

public class WrenchGameTests {

    private static final String NS = "traincraft";
    private static final String PAD = "empty_pad";

    @GameTest(templateNamespace = NS, template = PAD, timeoutTicks = 100, required = true)
    public static void compositeRotates(GameTestHelper helper) {
        TCGameTests.layFloor(helper, 0, 0, 15, 0, 15);
        BlockPos rel = new BlockPos(2, 1, 2);
        helper.setBlock(rel, Blocks.OAK_LOG);
        var player = TCGameTests.fakePlayer(helper, "tc-fitter");
        ItemStack wrench = new ItemStack(TCItems.COMPOSITE_WRENCH.get());
        BlockPos abs = helper.absolutePos(rel);
        var hit = new BlockHitResult(Vec3.atCenterOf(abs), Direction.UP, abs, false);
        var context = new UseOnContext(player, InteractionHand.MAIN_HAND, hit);
        player.setItemInHand(InteractionHand.MAIN_HAND, wrench);
        wrench.getItem().useOn(context);
        var axis = helper.getLevel().getBlockState(abs).getValue(BlockStateProperties.AXIS);
        if (axis != Direction.Axis.Z) {
            helper.fail("wrench did not rotate log, axis " + axis);
            return;
        }
        helper.succeed();
    }
}
