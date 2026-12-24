package dev.alder

import org.junit.Assert.assertEquals
import org.junit.Test

/** Which id the metadata lookup uses for a library entry and its saved video. */
class MetadataIdTest {
    @Test fun aTmdbMovieUsesItsImdbVideoId() {
        assertEquals("tt36586020", metadataId("tmdb:1400837", "tt36586020"))
    }

    @Test fun aTmdbSeriesUsesTheImdbIdFromItsEpisodeVideoId() {
        assertEquals("tt1234567", metadataId("tmdb:42", "tt1234567:1:2"))
    }

    @Test fun anImdbEntryIsUnchanged() {
        assertEquals("tt36586020", metadataId("tt36586020", "tt9999999"))
        assertEquals("tt36586020", metadataId("tt36586020", "tt36586020"))
    }

    @Test fun aTmdbEntryWithNoImdbVideoIdIsUnchanged() {
        assertEquals("tmdb:1400837", metadataId("tmdb:1400837", null))
        assertEquals("tmdb:1400837", metadataId("tmdb:1400837", "tmdb:999"))
    }

    @Test fun anotherAddonIdIsUnchanged() {
        assertEquals("kitsu:123", metadataId("kitsu:123", "tt36586020"))
    }
}
