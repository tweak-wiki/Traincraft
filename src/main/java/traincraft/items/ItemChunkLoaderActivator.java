/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.items;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class ItemChunkLoaderActivator extends Item {

    /** Max chunks one player may force at once. */
    private static final int MAX_FORCED_PER_PLAYER = 25;

    /** Chunks this item is currently forcing, keyed by dimension so tracking never leaks across levels. */
    private static final Set<TrackedChunk> forcedChunks = ConcurrentHashMap.newKeySet();

    private record TrackedChunk(ResourceKey<Level> dimension, ChunkPos pos, UUID owner) {}

    public ItemChunkLoaderActivator() {
        super(new Properties().stacksTo(1));
    }

    /** Release every chunk this item forced for a logging-out player, in all dimensions. */
    public static void releasePlayerChunks(net.minecraft.server.level.ServerPlayer player) {
        for (net.minecraft.server.level.ServerLevel level : player.getServer().getAllLevels()) {
            forcedChunks.removeIf(t -> {
                if (!t.owner().equals(player.getUUID()) || !t.dimension().equals(level.dimension())) return false;
                level.setChunkForced(t.pos().x, t.pos().z, false);
                return true;
            });
        }
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (!level.isClientSide && level instanceof net.minecraft.server.level.ServerLevel server) {
            if (!traincraft.config.TCConfig.ENABLE_CHUNK_LOADING.get()) {
                player.sendSystemMessage(Component.literal("§cChunk loading is disabled in the config."));
                return InteractionResultHolder.success(player.getItemInHand(hand));
            }
            ChunkPos chunkPos = new ChunkPos(player.blockPosition());
            TrackedChunk key = new TrackedChunk(level.dimension(), chunkPos, player.getUUID());
            if (forcedChunks.contains(key)) {
                // shortcut: vanilla setChunkForced is not refcounted, so toggling off releases
                // the chunk even if /forceload or another mod also forces it. Revisit if shared
                // forcing becomes a real conflict. (TicketController removal was tried first: its
                // remove path returns true but leaves the vanilla forced-set untouched in 21.1.2.)
                server.setChunkForced(chunkPos.x, chunkPos.z, false);
                forcedChunks.remove(key);
                player.sendSystemMessage(Component.literal("§7Chunk force removed."));
            } else {
                long owned = forcedChunks.stream().filter(t -> t.owner().equals(player.getUUID())).count();
                if (owned >= MAX_FORCED_PER_PLAYER) {
                    player.sendSystemMessage(Component.literal("§cChunk force failed (limit reached)."));
                } else {
                    server.setChunkForced(chunkPos.x, chunkPos.z, true);
                    forcedChunks.add(key);
                    player.sendSystemMessage(Component.literal("§7Chunk force added."));
                }
            }
        }
        return InteractionResultHolder.success(player.getItemInHand(hand));
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal("§7Right-click to toggle chunk force loading."));
    }

}
