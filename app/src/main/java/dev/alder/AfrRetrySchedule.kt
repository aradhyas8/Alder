package dev.alder

/** Bounded waits for the display's supported mode list to become available. */
internal object AfrRetrySchedule {
    private val delays = longArrayOf(250L, 1000L, 3000L, 8000L)

    fun delay(attempt: Int): Long? = delays.getOrNull(attempt)
}
