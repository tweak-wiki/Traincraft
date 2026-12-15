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

    private static final Map<Integer, MP3Player> PLAYERS = new HashMap<>();
    private static final Map<Integer, String> URLS = new HashMap<>();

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
                    && URLS.getOrDefault(id, "").equals(jukebox.getStreamURL())
                    && !jukebox.getStreamURL().isEmpty()
                    && minecraft.player.distanceToSqr(jukebox) <= RANGE_SQR;
            if (!alive) {
                entry.getValue().stop();
                PLAYERS.remove(id);
                URLS.remove(id);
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
            if (PLAYERS.containsKey(id)) {
                continue;
            }
            MP3Player player = new MP3Player();
            PLAYERS.put(id, player);
            URLS.put(id, jukebox.getStreamURL());
            player.play(jukebox.getStreamURL());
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
