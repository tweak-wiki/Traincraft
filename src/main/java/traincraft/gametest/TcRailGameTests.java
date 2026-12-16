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
    private static final String PAD32 = "empty_pad_32";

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

    private record Case(String item, int facing, float yaw, int gags, int extent,
            int spread, boolean right) {
    }

    private static void placeAll(GameTestHelper helper, Case[] cases) {
        placeAll(helper, cases, 15);
    }

    private static void placeAll(GameTestHelper helper, Case[] cases, int span) {
        TCGameTests.layFloor(helper, 0, 0, span, 0, span);
        var level = helper.getLevel();
        var player = helper.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);
        for (Case c : cases) {
            // Center the footprint on the pad so every cell finds floor.
            int ox = 8;
            int oz = 8;
            switch (c.facing) {
                case 0 -> {
                    oz = span - c.extent;
                    ox = c.right ? c.spread : span - c.spread;
                }
                case 1 -> {
                    ox = c.extent;
                    oz = c.right ? c.spread : span - c.spread;
                }
                case 3 -> {
                    ox = span - c.extent;
                    oz = c.right ? span - c.spread : c.spread;
                }
                default -> {
                    oz = c.extent;
                    ox = c.right ? span - c.spread : c.spread;
                }
            }
            BlockPos ground = helper.absolutePos(new BlockPos(ox, 0, oz));
            BlockPos origin = ground.above();
            player.setYRot(c.yaw);
            var item = net.minecraft.core.registries.BuiltInRegistries.ITEM
                    .get(net.minecraft.resources.ResourceLocation.parse("traincraft:" + c.item));
            ItemStack stack = new ItemStack(item, 500);
            var hit = new BlockHitResult(Vec3.atCenterOf(ground), Direction.UP, ground, false);
            var result = stack.getItem().useOn(new UseOnContext(level, player,
                    InteractionHand.MAIN_HAND, stack, hit));
            if (!result.consumesAction()) {
                helper.fail("did not place: " + c.item + " facing " + c.facing);
                return;
            }
            int masters = 0;
            int gags = 0;
            String want = "traincraft:" + c.item;
            boolean dropOk = false;
            int reach = Math.max(c.extent, c.spread) + 2;
            for (BlockPos q : BlockPos.betweenClosed(
                    origin.offset(-reach, 0, -reach), origin.offset(reach, 0, reach))) {
                if (level.getBlockEntity(q) instanceof TileTCRail tile) {
                    masters++;
                    if (want.equals(tile.dropItem())) {
                        dropOk = true;
                    }
                } else if (level.getBlockEntity(q) instanceof TileTCRailGag) {
                    gags++;
                }
            }
            if (masters == 0 || !dropOk) {
                helper.fail("no dropping master: " + c.item + " facing " + c.facing);
                return;
            }
            if (gags != c.gags) {
                helper.fail("gag count " + gags + " != " + c.gags + ": "
                        + c.item + " facing " + c.facing);
                return;
            }
            for (BlockPos q : BlockPos.betweenClosed(
                    origin.offset(-reach, 0, -reach), origin.offset(reach, 0, reach))) {
                if (level.getBlockState(q).is(TCBlocks.TC_RAIL.get())
                        || level.getBlockState(q).is(TCBlocks.TC_RAIL_GAG.get())) {
                    level.removeBlock(q, false);
                }
            }
        }
        helper.succeed();
    }

    @GameTest(templateNamespace = NS, template = PAD, timeoutTicks = 400, required = true)
    public static void allStraightsPlace(GameTestHelper helper) {
        var cases = new java.util.ArrayList<Case>();
        String[] singles = {"rail_small_straight", "rail_road_crossing",
                "rail_road_crossing_1", "rail_road_crossing_2"};
        float[] yaws = {0, 90, 180, -90};
        int[] facings = {0, 1, 2, 3};
        for (String item : singles) {
            for (int i = 0; i < 4; i++) {
                cases.add(new Case(item, facings[i], yaws[i], 0, 0, 0, true));
            }
        }
        for (int i = 0; i < 4; i++) {
            cases.add(new Case("rail_medium_straight", facings[i], yaws[i], 2, 2, 0, true));
            cases.add(new Case("rail_long_straight", facings[i], yaws[i], 4, 5, 0, true));
        }
        placeAll(helper, cases.toArray(new Case[0]));
    }

    @GameTest(templateNamespace = NS, template = PAD, timeoutTicks = 400, required = true)
    public static void allTurnsPlace(GameTestHelper helper) {
        // yaw pairs per facing: first resolves left, second right.
        float[][] yaws = {{0, 44}, {90, 134}, {179, -180}, {-90, -46}};
        int[] facings = {0, 1, 2, 3};
        String[] items = {"rail_turn_medium", "rail_turn_large", "rail_turn_very_large"};
        int[] gags = {4, 11, 24};
        int[] size = {2, 4, 9};
        var cases = new java.util.ArrayList<Case>();
        for (int t = 0; t < 3; t++) {
            for (int i = 0; i < 4; i++) {
                cases.add(new Case(items[t], facings[i], yaws[i][0], gags[t],
                        size[t], size[t], false));
                cases.add(new Case(items[t], facings[i], yaws[i][1], gags[t],
                        size[t], size[t], true));
            }
        }
        placeAll(helper, cases.toArray(new Case[0]));
    }

    @GameTest(templateNamespace = NS, template = PAD, timeoutTicks = 400, required = true)
    public static void allSwitchesPlace(GameTestHelper helper) {
        float[][] yaws = {{0, 44}, {90, 134}, {179, -180}, {-90, -46}};
        int[] facings = {0, 1, 2, 3};
        String[] items = {"rail_switch_medium", "rail_switch_large", "rail_switch_parallel"};
        int[] gags = {2, 8, 11};
        int[] extent = {3, 5, 10};
        int[] spread = {3, 5, 3};
        var cases = new java.util.ArrayList<Case>();
        for (int t = 0; t < 3; t++) {
            for (int i = 0; i < 4; i++) {
                cases.add(new Case(items[t], facings[i], yaws[i][0], gags[t],
                        extent[t], spread[t], false));
                cases.add(new Case(items[t], facings[i], yaws[i][1], gags[t],
                        extent[t], spread[t], true));
            }
        }
        float[] single = {0, 90, 180, -90};
        for (int i = 0; i < 4; i++) {
            cases.add(new Case("rail_two_ways_crossing", facings[i], single[i], 0, 2, 1, true));
        }
        placeAll(helper, cases.toArray(new Case[0]));
    }

    @GameTest(templateNamespace = NS, template = PAD32, timeoutTicks = 400, required = true)
    public static void allSlopesPlace(GameTestHelper helper) {
        String[] items = {"rail_slope_wood", "rail_slope_gravel", "rail_slope_ballast",
                "rail_large_slope_wood", "rail_large_slope_gravel", "rail_large_slope_ballast",
                "rail_very_large_slope_wood", "rail_very_large_slope_gravel",
                "rail_very_large_slope_ballast"};
        int[] gags = {5, 5, 5, 11, 11, 11, 17, 17, 17};
        int[] extent = {5, 5, 5, 11, 11, 11, 17, 17, 17};
        float[] yaws = {0, 90, 180, -90};
        int[] facings = {0, 1, 2, 3};
        var cases = new java.util.ArrayList<Case>();
        for (int t = 0; t < 9; t++) {
            for (int i = 0; i < 4; i++) {
                cases.add(new Case(items[t], facings[i], yaws[i], gags[t],
                        extent[t], 0, true));
            }
        }
        placeAll(helper, cases.toArray(new Case[0]), 31);
    }
}
