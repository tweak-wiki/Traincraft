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
import net.minecraft.world.level.ChunkPos;
import net.neoforged.neoforge.common.util.FakePlayer;
import traincraft.items.TCItems;

public class ChunkGameTests {

    private static final String NS = "traincraft";
    private static final String PAD = "empty_pad";

    @GameTest(templateNamespace = NS, template = PAD, timeoutTicks = 100, required = true)
    public static void forcesChunk(GameTestHelper helper) {
        TCGameTests.layFloor(helper, 0, 0, 15, 0, 15);
        FakePlayer player = TCGameTests.fakePlayer(helper, "tc-loader");
        BlockPos abs = helper.absolutePos(new BlockPos(8, 2, 8));
        player.setPos(abs.getX() + 0.5, abs.getY(), abs.getZ() + 0.5);
        ItemStack activator = new ItemStack(TCItems.CHUNK_LOADER_ACTIVATOR.get());
        player.setItemInHand(InteractionHand.MAIN_HAND, activator);
        TCItems.CHUNK_LOADER_ACTIVATOR.get().use(helper.getLevel(), player, InteractionHand.MAIN_HAND);
        long chunk = new ChunkPos(abs).toLong();
        if (!helper.getLevel().getForcedChunks().contains(chunk)) {
            helper.fail("chunk not force-loaded after toggle on");
            return;
        }
        TCItems.CHUNK_LOADER_ACTIVATOR.get().use(helper.getLevel(), player, InteractionHand.MAIN_HAND);
        helper.runAtTickTime(20, () -> {
            if (helper.getLevel().getForcedChunks().contains(chunk)) {
                helper.fail("chunk still forced after toggle off");
            } else {
                helper.succeed();
            }
        });
    }
}
