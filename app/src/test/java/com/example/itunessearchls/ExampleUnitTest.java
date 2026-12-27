package com.example.itunessearchls;

import com.example.itunessearchls.Model.Album;
import com.example.itunessearchls.Model.Song;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

public class ExampleUnitTest {

    @Test
    public void isAnswerMatch_handlesCaseWhitespaceAndParentheses() {
        assertTrue(GuessSongFragment.isAnswerMatch("  bohemian rhapsody ", "Bohemian Rhapsody"));
        assertTrue(GuessSongFragment.isAnswerMatch("Blinding Lights", "Blinding Lights (Remix)"));
        assertTrue(GuessSongFragment.isAnswerMatch("Blinding Lights (Remix)", "Blinding Lights (Remix)"));
        assertFalse(GuessSongFragment.isAnswerMatch("Wrong Song", "Blinding Lights"));
        assertFalse(GuessSongFragment.isAnswerMatch(null, "Blinding Lights"));
    }

    @Test
    public void formatReleaseDate_formatsIsoDateAndHandlesInvalidInput() {
        assertEquals("January 5, 2023", SongDetailFragment.formatReleaseDate("2023-01-05T08:00:00Z"));
        assertEquals("December 25, 2020", SongDetailFragment.formatReleaseDate("2020-12-25T00:00:00Z"));
        assertEquals("", SongDetailFragment.formatReleaseDate(null));
        assertEquals("", SongDetailFragment.formatReleaseDate("2023"));
    }

    @Test
    public void songEquality_comparesByTrackId() {
        Song songA = new Song(101L, "Artist", "Album", "Track", "Pop", "", "", 1.29, "2023-01-01T00:00:00Z");
        Song songB = new Song(101L, "Other", "Other", "Other", "Rock", "", "", 0.99, "2020-01-01T00:00:00Z");
        Song songC = new Song(202L, "Artist", "Album", "Track", "Pop", "", "", 1.29, "2023-01-01T00:00:00Z");

        assertEquals(songA, songB);
        assertEquals(songA.hashCode(), songB.hashCode());
        assertNotEquals(songA, songC);
    }

    @Test
    public void albumEquality_comparesByCollectionId() {
        Album albumA = new Album("collection", "Album", 1L, 500L, 0L, "Artist", "Album", "Album", "", "", "", 9.99, "", "", 10, "", "US", "USD", "Pop", "2023-01-01T00:00:00Z");
        Album albumB = new Album("collection", "Album", 1L, 500L, 0L, "Artist", "Album", "Album", "", "", "", 9.99, "", "", 10, "", "US", "USD", "Pop", "2023-01-01T00:00:00Z");
        Album albumC = new Album("collection", "Album", 1L, 501L, 0L, "Artist", "Album", "Album", "", "", "", 9.99, "", "", 10, "", "US", "USD", "Pop", "2023-01-01T00:00:00Z");

        assertEquals(albumA, albumB);
        assertEquals(albumA.hashCode(), albumB.hashCode());
        assertNotEquals(albumA, albumC);
    }
}
