package dev.alder

import org.junit.Assert.assertEquals
import org.junit.Test

/** A later subtitle request must not erase files an earlier request already found. */
class SubtitleRoundsTest {
    private fun sub(url: String) = Subtitle(url, "eng", "OpenSubtitles")

    @Test fun failedOrEmptyLaterRoundKeepsEarlierSubtitles() {
        val first = listOf(sub("https://subs.example/en.srt"))
        val second = listOf(sub("https://subs.example/en2.srt"))

        assertEquals(first, subtitleListForRound(first, Result.failure(java.io.IOException("offline"))))
        assertEquals(first, subtitleListForRound(first, Result.success(emptyList())))
        assertEquals(second, subtitleListForRound(first, Result.success(second)))
        assertEquals(emptyList<Subtitle>(), subtitleListForRound(emptyList(), Result.failure(java.io.IOException("offline"))))
        assertEquals(emptyList<Subtitle>(), subtitleListForRound(emptyList(), Result.success(emptyList())))
    }
}
