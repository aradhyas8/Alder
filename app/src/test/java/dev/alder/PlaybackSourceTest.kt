package dev.alder

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** Media3's DefaultMediaSourceFactory reflects into the DASH module, which Alder does not ship (#191). */
class PlaybackSourceTest {
    private val source = File("src/main/java/dev/alder/PlayerActivity.kt")
        .takeIf { it.exists() } ?: File("app/src/main/java/dev/alder/PlayerActivity.kt")

    @Test fun playbackBuildsSourcesWithoutDefaultMediaSourceFactory() {
        val code = source.readText()
        assertFalse(code.contains("DefaultMediaSourceFactory("))
        assertTrue(code.contains("ProgressiveMediaSource.Factory"))
        assertTrue(code.contains("HlsMediaSource.Factory"))
        assertTrue(code.contains("SubtitleExtractor"))
    }
}
