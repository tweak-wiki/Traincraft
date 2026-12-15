/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.client;

import java.io.BufferedReader;
import java.io.StringReader;
import org.junit.jupiter.api.Test;
import traincraft.client.MP3Player;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

/** Offline playlist parsing for the jukebox cart. */
public class MP3PlayerTest {

    @Test
    void directUrlPassesThrough() throws Exception {
        assertEquals("http://x/cast.mp3", MP3Player.resolve("http://x/cast.mp3"));
    }

    @Test
    void m3uSkipsComments() throws Exception {
        var reader = new BufferedReader(new StringReader("#EXTM3U\n\nhttp://x/a.mp3\nhttp://x/b.mp3\n"));
        assertEquals("http://x/a.mp3", MP3Player.parsePlaylist(reader, false));
    }

    @Test
    void plsTakesFirstFile() throws Exception {
        var reader = new BufferedReader(new StringReader(
                "[playlist]\nFile1=http://x/a.mp3\nFile2=http://x/b.mp3\n"));
        assertEquals("http://x/a.mp3", MP3Player.parsePlaylist(reader, true));
    }

    @Test
    void emptyPlaylistYieldsNull() throws Exception {
        var reader = new BufferedReader(new StringReader("# nothing here\n"));
        assertNull(MP3Player.parsePlaylist(reader, false));
    }
}
