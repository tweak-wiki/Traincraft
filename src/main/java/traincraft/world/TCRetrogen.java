/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.world;

import java.util.ArrayDeque;
import java.util.Deque;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.ChunkDataEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import traincraft.Traincraft;
import traincraft.blocks.TCBlocks;
import traincraft.config.TCConfig;

/**
 * Backfills Traincraft ores into pre-existing chunks. Counts, sizes, and
 * ranges mirror the placed features; overworld only, as the biome modifier.
 */
@EventBusSubscriber(modid = Traincraft.MOD_ID)
public class TCRetrogen {

    private static final byte VERSION = 1;
    private static final String FLAG = "TraincraftRetrogen";
    private static final int CHUNKS_PER_TICK = 4;

    private record Target(net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> dimension,
                          net.minecraft.world.level.ChunkPos pos) {
    }

    private static final Deque<Target> QUEUE = new ArrayDeque<>();
    @SubscribeEvent
    public static void onChunkLoad(ChunkDataEvent.Load event) {
        if (!(event.getLevel() instanceof ServerLevel level)) {
            return;
        }
        CompoundTag data = event.getData();
        // Only pre-existing chunks (loaded from disk have data; freshly
        // generated ones arrive with an empty tag and already got veins
        // from the placed features — retrofitting them would double ore).
        if (TCConfig.ENABLE_RETROGEN.get() && !data.isEmpty() && data.getByte(FLAG) < VERSION) {
            Target target = new Target(level.dimension(), event.getChunk().getPos());
            if (!QUEUE.contains(target)) {
                QUEUE.add(target);
            }
        }
    }

    @SubscribeEvent
    public static void onChunkSave(ChunkDataEvent.Save event) {
        // Don't flag chunks still awaiting retrofit, or a restart during
        // backlog would silently skip them forever.
        if (event.getLevel() instanceof ServerLevel level) {
            Target target = new Target(level.dimension(), event.getChunk().getPos());
            if (QUEUE.contains(target)) {
                return;
            }
        }
        event.getData().putByte(FLAG, VERSION);
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        if (!TCConfig.ENABLE_RETROGEN.get()) {
            QUEUE.clear();
            return;
        }
        for (int i = 0; i < CHUNKS_PER_TICK && !QUEUE.isEmpty(); i++) {
            Target target = QUEUE.removeFirst();
            ServerLevel level = event.getServer().getLevel(target.dimension());
            if (level == null || !level.hasChunk(target.pos().x, target.pos().z)) {
                continue;
            }
            retrofitChunk(level, target.pos());
        }
    }

    /** Deterministic ore backfill for one chunk. Testable core. */
    public static void retrofitChunk(ServerLevel level, ChunkPos chunkPos) {
        if (!level.dimension().equals(Level.OVERWORLD)) {
            return;
        }
        java.util.Random random = new java.util.Random(
                (long) chunkPos.x * 341873128712L + (long) chunkPos.z * 132897987541L);
        vein(level, chunkPos, random, 4, 6, 5, 50, Blocks.STONE, TCBlocks.COPPER_ORE.get());
        vein(level, chunkPos, random, 3, 14, 10, 50, Blocks.STONE, TCBlocks.PETROL_ORE.get());
        vein(level, chunkPos, random, 2, 10, 25, 75, Blocks.SAND, TCBlocks.OIL_SAND.get());
    }

    private static void vein(ServerLevel level, ChunkPos chunkPos, java.util.Random random,
                             int count, int size, int minY, int maxY,
                             net.minecraft.world.level.block.Block replace,
                             net.minecraft.world.level.block.Block ore) {
        for (int n = 0; n < count; n++) {
            BlockPos at = new BlockPos(chunkPos.getMinBlockX() + random.nextInt(16),
                    minY + random.nextInt(maxY - minY + 1),
                    chunkPos.getMinBlockZ() + random.nextInt(16));
            for (int i = 0; i < size; i++) {
                if (level.isLoaded(at) && level.getBlockState(at).is(replace)) {
                    level.setBlock(at, ore.defaultBlockState(), 2);
                }
                at = at.offset(random.nextInt(3) - 1, random.nextInt(3) - 1, random.nextInt(3) - 1);
            }
        }
    }
}
