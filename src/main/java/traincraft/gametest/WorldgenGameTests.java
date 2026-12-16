/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.gametest;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Blocks;
import traincraft.blocks.TCBlocks;

public class WorldgenGameTests {

    private static final String NS = "traincraft";
    private static final String PAD = "empty_pad";

    @GameTest(templateNamespace = NS, template = PAD, timeoutTicks = 100, required = true)
    public static void stationGenerates(GameTestHelper helper) {
        TCGameTests.layFloor(helper, 0, 0, 15, 0, 15);
        BlockPos origin = helper.absolutePos(new BlockPos(2, 1, 2));
        traincraft.world.StationBuilder.build(helper.getLevel(), origin,
                net.minecraft.util.RandomSource.create(42));
        assertBlock(helper, origin.offset(0, 0, 0), Blocks.BRICKS);
        assertBlock(helper, origin.offset(0, 0, 8), Blocks.RAIL);
        assertBlock(helper, origin.offset(7, 1, 1), TCBlocks.TRAIN_WORKBENCH.get());
        assertBlock(helper, origin.offset(0, 2, 6), TCBlocks.LANTERN.get());
        var box = new net.minecraft.world.phys.AABB(origin).expandTowards(9, 14, 10);
        if (helper.getLevel().getEntitiesOfClass(net.minecraft.world.entity.npc.Villager.class,
                box).isEmpty()) {
            helper.fail("no station chief spawned");
            return;
        }
        if (helper.getLevel().getEntitiesOfClass(traincraft.api.AbstractRollingStock.class,
                box).size() < 2) {
            helper.fail("station carts missing");
            return;
        }
        var trades = net.minecraft.world.entity.npc.VillagerTrades.TRADES.get(
                traincraft.world.TCProfession.STATION_CHIEF.get());
        Object level1 = trades == null ? null : trades.get(1);
        boolean hasTrades = level1 instanceof java.util.List<?> list ? !list.isEmpty()
                : level1 instanceof net.minecraft.world.entity.npc.VillagerTrades.ItemListing[]
                        arr && arr.length > 0;
        if (!hasTrades) {
            helper.fail("station chief has no trades");
            return;
        }
        helper.succeed();
    }

    private static void assertBlock(GameTestHelper helper, BlockPos abs,
                                    net.minecraft.world.level.block.Block expected) {
        if (!helper.getLevel().getBlockState(abs).is(expected)) {
            helper.fail("expected " + expected + " at " + abs + ", got "
                    + helper.getLevel().getBlockState(abs).getBlock());
        }
    }
    @GameTest(templateNamespace = NS, template = PAD, timeoutTicks = 200, required = true)
    public static void retrogenerates(GameTestHelper helper) {
        var level = helper.getLevel();
        var chunkPos = new net.minecraft.world.level.ChunkPos(helper.absolutePos(new BlockPos(0, 0, 0)));
        BlockPos min = new BlockPos(chunkPos.getMinBlockX(), 5, chunkPos.getMinBlockZ());
        for (BlockPos pos : BlockPos.betweenClosed(min.getX(), 5, min.getZ(),
                min.getX() + 15, 75, min.getZ() + 15)) {
            int y = pos.getY();
            level.setBlock(pos, (y >= 25 && y <= 30 ? Blocks.SAND : Blocks.STONE).defaultBlockState(), 2);
        }
        traincraft.world.TCRetrogen.retrofitChunk(level, chunkPos);
        int ores = 0;
        for (BlockPos pos : BlockPos.betweenClosed(chunkPos.getMinBlockX(), 5,
                chunkPos.getMinBlockZ(), chunkPos.getMaxBlockX(), 75, chunkPos.getMaxBlockZ())) {
            var block = level.getBlockState(pos).getBlock();
            if (block == TCBlocks.COPPER_ORE.get() || block == TCBlocks.PETROL_ORE.get()) {
                ores++;
            }
        }
        if (ores == 0) {
            helper.fail("retrogen placed no ores");
            return;
        }
        helper.succeed();
    }
}
