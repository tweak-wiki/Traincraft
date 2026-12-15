/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.client;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import javazoom.jl.player.Player;

/**
 * Single radio stream on a daemon thread. Direct MP3 URLs play as-is;
 * .m3u and .pls playlists resolve to their first stream entry.
 */
public class MP3Player {

    private volatile Player player;
    private volatile Thread thread;

    public synchronized void play(String url) {
        stop();
        Thread worker = new Thread(() -> {
            try (InputStream in = new URI(resolve(url)).toURL().openStream()) {
                Player active = new Player(in);
                this.player = active;
                active.play();
            } catch (Exception ignored) {
                // Dead station or dropped stream: silence, not a crash.
            } finally {
                this.player = null;
            }
        }, "Traincraft-MP3");
        worker.setDaemon(true);
        this.thread = worker;
        worker.start();
    }

    public synchronized void stop() {
        this.thread = null;
        Player active = this.player;
        this.player = null;
        if (active != null) {
            active.close();
        }
    }

    public boolean playing() {
        return this.player != null;
    }

    /** First playable entry of a playlist, or the URL itself. Testable core. */
    public static String resolve(String url) throws Exception {
        String lower = url.toLowerCase(java.util.Locale.ROOT);
        if (!lower.endsWith(".m3u") && !lower.endsWith(".pls")) {
            return url;
        }
        try (InputStream in = new URI(url).toURL().openStream();
             BufferedReader reader = new BufferedReader(
                     new InputStreamReader(in, StandardCharsets.UTF_8))) {
            String entry = parsePlaylist(reader, lower.endsWith(".pls"));
            return entry == null ? url : entry;
        }
    }

    /** First stream entry, or null when the playlist holds none. */
    static String parsePlaylist(BufferedReader reader, boolean pls) throws Exception {
        String line;
        while ((line = reader.readLine()) != null) {
            line = line.trim();
            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }
            if (pls) {
                if (line.regionMatches(true, 0, "File", 0, 4)) {
                    int equals = line.indexOf('=');
                    if (equals > 0) {
                        return line.substring(equals + 1).trim();
                    }
                }
            } else {
                return line;
            }
        }
        return null;
    }
}
