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
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import traincraft.api.AbstractRollingStock;
import traincraft.blocks.TCBlocks;
import traincraft.blocks.rail.TcRailPlacer;
import traincraft.blocks.rail.TrackType;
import traincraft.entity.TCEntities;
import traincraft.items.TCItems;
import traincraft.tile.TileTCRail;
import traincraft.tile.TileTCRailGag;

public class TcRailGameTests {

    private static final String NS = "traincraft";
    private static final String PAD = "empty_pad";

    @GameTest(templateNamespace = NS, template = PAD, timeoutTicks = 100, required = true)
    public static void placesStraight(GameTestHelper helper) {
        TCGameTests.layFloor(helper, 0, 0, 15, 0, 15);
        var level = helper.getLevel();
        var player = helper.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);
        player.setYRot(180);
        BlockPos ground = helper.absolutePos(new BlockPos(8, 0, 8));
        ItemStack stack = new ItemStack(TCItems.RAIL_MEDIUM_STRAIGHT.get(), 2);
        var hit = new BlockHitResult(Vec3.atCenterOf(ground), Direction.UP, ground, false);
        var result = stack.getItem().useOn(new UseOnContext(level, player,
                InteractionHand.MAIN_HAND, stack, hit));
        if (!result.consumesAction()) {
            helper.fail("rail item did not place: " + result);
            return;
        }
        if (stack.getCount() != 1) {
            helper.fail("rail item not consumed");
            return;
        }
        BlockPos master = ground.above();
        if (!(level.getBlockEntity(master) instanceof TileTCRail tile)
                || !tile.railType().equals(TrackType.MEDIUM_STRAIGHT.label())) {
            helper.fail("master missing or wrong type");
            return;
        }
        for (int i = 1; i <= 2; i++) {
            BlockPos gagPos = master.north(i);
            if (!(level.getBlockEntity(gagPos) instanceof TileTCRailGag gag)
                    || !gag.origin().equals(master)) {
                helper.fail("gag " + i + " missing or not linked");
                return;
            }
        }
        helper.succeed();
    }

    @GameTest(templateNamespace = NS, template = PAD, timeoutTicks = 100, required = true)
    public static void gagFollowsMaster(GameTestHelper helper) {
        TCGameTests.layFloor(helper, 0, 0, 15, 0, 15);
        var level = helper.getLevel();
        BlockPos ground = helper.absolutePos(new BlockPos(8, 0, 8));
        boolean placed = TcRailPlacer.place(null, level, ground,
                TrackType.MEDIUM_STRAIGHT, 2,
                new ItemStack(TCItems.RAIL_MEDIUM_STRAIGHT.get()));
        if (!placed) {
            helper.fail("straight did not place");
            return;
        }
        BlockPos master = ground.above();
        level.destroyBlock(master, true);
        for (int i = 1; i <= 2; i++) {
            if (!level.getBlockState(master.north(i)).isAir()) {
                helper.fail("gag " + i + " survived its master");
                return;
            }
        }
        helper.succeed();
    }

    @GameTest(templateNamespace = NS, template = PAD, timeoutTicks = 200, required = true)
    public static void followsStraight(GameTestHelper helper) {
        TCGameTests.layFloor(helper, 0, 0, 15, 0, 15);
        var level = helper.getLevel();
        BlockPos ground = helper.absolutePos(new BlockPos(8, 0, 8));
        boolean placed = TcRailPlacer.place(null, level, ground,
                TrackType.MEDIUM_STRAIGHT, 2,
                new ItemStack(TCItems.RAIL_MEDIUM_STRAIGHT.get()));
        if (!placed) {
            helper.fail("straight did not place");
            return;
        }
        AbstractRollingStock<?> cart = (AbstractRollingStock<?>) helper.spawn(
                TCEntities.FREIGHT_CART.get(), new BlockPos(8, 2, 8));
        cart.setDeltaMovement(new Vec3(0.1, 0, -0.5));
        helper.runAfterDelay(40, () -> {
            if (Math.abs(cart.getX() - (ground.getX() + 0.5)) > 0.05) {
                helper.fail("cart not snapped to rail axis, x=" + cart.getX());
                return;
            }
            if (cart.getZ() > ground.getZ() - 1.0) {
                helper.fail("cart did not advance, z=" + cart.getZ());
                return;
            }
            helper.succeed();
        });
    }
}
