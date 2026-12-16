/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.client;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import traincraft.Traincraft;
import traincraft.entity.stock.JukeBoxBase;

/**
 * One MP3 stream per jukebox cart in earshot. Starts carts that gained a
 * URL, stops carts that lost theirs, died, unloaded, or moved away.
 */
@EventBusSubscriber(modid = Traincraft.MOD_ID, value = Dist.CLIENT)
public class ClientJukebox {

    private static final double RANGE_SQR = 64.0 * 64.0;
    private static final double STOP_RANGE_SQR = 72.0 * 72.0;
    private static final int MAX_STREAMS = 8;
    private static final long RETRY_COOLDOWN_MS = 10_000L;

    private static final Map<Integer, MP3Player> PLAYERS = new HashMap<>();
    private static final Map<Integer, String> URLS = new HashMap<>();
    private static final Map<Integer, Long> BACKOFF = new HashMap<>();

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null || minecraft.player == null) {
            stopAll();
            return;
        }
        for (var entry : PLAYERS.entrySet().stream().toList()) {
            int id = entry.getKey();
            boolean alive = minecraft.level.getEntity(id) instanceof JukeBoxBase jukebox
                    && jukebox.isAlive()
                    && entry.getValue().isActive()
                    && URLS.getOrDefault(id, "").equals(jukebox.getStreamURL())
                    && !jukebox.getStreamURL().isEmpty()
                    && minecraft.player.distanceToSqr(jukebox) <= STOP_RANGE_SQR;
            if (!alive) {
                entry.getValue().stop();
                PLAYERS.remove(id);
                URLS.remove(id);
                BACKOFF.put(id, System.currentTimeMillis());
            }
        }
        for (var entity : minecraft.level.entitiesForRendering()) {
            if (!(entity instanceof JukeBoxBase jukebox) || jukebox.getStreamURL().isEmpty()) {
                continue;
            }
            if (minecraft.player.distanceToSqr(jukebox) > RANGE_SQR) {
                continue;
            }
            int id = jukebox.getId();
            if (PLAYERS.containsKey(id) || PLAYERS.size() >= MAX_STREAMS) {
                continue;
            }
            Long lastStop = BACKOFF.get(id);
            if (lastStop != null && System.currentTimeMillis() - lastStop < RETRY_COOLDOWN_MS) {
                continue;
            }
            String url = jukebox.getStreamURL().trim();
            if (!isHttpUrl(url)) {
                continue;
            }
            BACKOFF.remove(id);
            MP3Player player = new MP3Player();
            PLAYERS.put(id, player);
            URLS.put(id, url);
            player.play(url);
        }
    }

    private static boolean isHttpUrl(String url) {
        try {
            var uri = new java.net.URI(url);
            String scheme = uri.getScheme();
            return ("http".equalsIgnoreCase(scheme) || "https".equalsIgnoreCase(scheme))
                    && uri.getHost() != null;
        } catch (Exception e) {
            return false;
        }
    }

    /** Silence a cart (GUI closed or cart removed). */
    public static void stop(JukeBoxBase jukebox) {
        int id = jukebox.getId();
        MP3Player player = PLAYERS.remove(id);
        URLS.remove(id);
        if (player != null) {
            player.stop();
        }
    }

    private static void stopAll() {
        PLAYERS.values().forEach(MP3Player::stop);
        PLAYERS.clear();
        URLS.clear();
    }
}
