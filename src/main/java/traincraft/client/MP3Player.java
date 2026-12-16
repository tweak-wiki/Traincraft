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

    private static final int CONNECT_TIMEOUT_MS = 10_000;
    private static final int READ_TIMEOUT_MS = 10_000;

    private volatile Player player;
    private volatile Thread thread;
    private volatile long generation;

    public synchronized void play(String url) {
        stop();
        long gen = ++this.generation;
        Thread worker = new Thread(() -> {
            try (InputStream in = open(resolve(url))) {
                if (gen != this.generation) {
                    return;
                }
                Player active = new Player(in);
                if (gen != this.generation) {
                    active.close();
                    return;
                }
                this.player = active;
                active.play();
            } catch (Exception ignored) {
                // Dead station or dropped stream: silence, not a crash.
            } finally {
                if (gen == this.generation) {
                    this.player = null;
                }
            }
        }, "Traincraft-MP3");
        worker.setDaemon(true);
        this.thread = worker;
        worker.start();
    }

    public synchronized void stop() {
        this.generation++;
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

    /** True while the worker is still connecting or playing. */
    public boolean isActive() {
        Thread worker = this.thread;
        return (worker != null && worker.isAlive()) || this.player != null;
    }

    private static InputStream open(String url) throws Exception {
        requirePublicHttp(url);
        var connection = new URI(url).toURL().openConnection();
        connection.setConnectTimeout(CONNECT_TIMEOUT_MS);
        connection.setReadTimeout(READ_TIMEOUT_MS);
        return connection.getInputStream();
    }

    /** Only public http(s) hosts: blocks file:/ftp: and loopback/LAN targets. */
    private static void requirePublicHttp(String url) throws Exception {
        var uri = new URI(url);
        String scheme = uri.getScheme();
        if (!"http".equalsIgnoreCase(scheme) && !"https".equalsIgnoreCase(scheme)) {
            throw new java.io.IOException("Blocked stream scheme: " + scheme);
        }
        String host = uri.getHost();
        if (host == null) {
            throw new java.io.IOException("Stream URL has no host");
        }
        var address = java.net.InetAddress.getByName(host);
        if (address.isLoopbackAddress() || address.isLinkLocalAddress()
                || address.isSiteLocalAddress() || address.isAnyLocalAddress()) {
            throw new java.io.IOException("Blocked non-public stream host");
        }
    }

    /** First playable entry of a playlist, or the URL itself. Testable core. */
    public static String resolve(String url) throws Exception {
        String path;
        try {
            path = new URI(url).getPath();
        } catch (Exception e) {
            path = url;
        }
        String lower = (path == null ? url : path).toLowerCase(java.util.Locale.ROOT);
        if (!lower.endsWith(".m3u") && !lower.endsWith(".pls")) {
            return url;
        }
        requirePublicHttp(url);
        var connection = new URI(url).toURL().openConnection();
        connection.setConnectTimeout(CONNECT_TIMEOUT_MS);
        connection.setReadTimeout(READ_TIMEOUT_MS);
        try (InputStream in = connection.getInputStream();
             BufferedReader reader = new BufferedReader(
                     new InputStreamReader(in, StandardCharsets.UTF_8))) {
            String entry = parsePlaylist(reader, lower.endsWith(".pls"));
            if (entry == null) {
                return url;
            }
            String resolved = new URI(url).resolve(entry).toString();
            try {
                requirePublicHttp(resolved);
            } catch (Exception e) {
                return url; // fall back to the (validated) playlist URL, rejected at open()
            }
            return resolved;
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
                if (isPlsFileKey(line)) {
                    int equals = line.indexOf('=');
                    String value = line.substring(equals + 1).trim();
                    if (!value.isEmpty()) {
                        return value;
                    }
                }
            } else {
                return line;
            }
        }
        return null;
    }

    /** Matches File<digits>= (case-insensitive), not Filename= or stray comments. */
    private static boolean isPlsFileKey(String line) {
        int equals = line.indexOf('=');
        if (equals <= 4) {
            return false;
        }
        if (!line.regionMatches(true, 0, "File", 0, 4)) {
            return false;
        }
        for (int i = 4; i < equals; i++) {
            if (!Character.isDigit(line.charAt(i))) {
                return false;
            }
        }
        return true;
    }
}
