package dev.alder

import org.junit.Assert.assertTrue
import org.junit.Test

/** Search keeps waiting past a slow add-on's own timeout so its late results still appear. */
class SearchTimeoutTest {
    @Test fun uiWaitsPastTheAddonSearchTimeout() {
        assertTrue(SEARCH_TIMEOUT_MS >= 15_000)
        assertTrue(SEARCH_WAIT > SEARCH_TIMEOUT_MS)
    }
}
