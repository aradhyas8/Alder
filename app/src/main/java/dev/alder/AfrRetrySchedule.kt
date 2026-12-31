package dev.alder

/** Bounded waits for the display's supported mode list to become available. */
internal object AfrRetrySchedule {
    private val delays = longArrayOf(250L, 1000L, 3000L, 8000L)

    fun delay(attempt: Int): Long? = delays.getOrNull(attempt)
}

/** Tracks one pending retry across playback and activity interruptions. */
internal class AfrRetryState<T : Any> {
    var pending: T? = null
        private set
    private var deferred = false

    fun schedule(work: T) {
        check(pending == null)
        pending = work
        deferred = false
    }

    fun defer(): T? {
        val work = pending ?: return null
        deferred = true
        return work
    }

    fun resume(foreground: Boolean, playing: Boolean): T? {
        if (!deferred || !foreground || !playing) return null
        val work = pending ?: return null
        deferred = false
        return work
    }

    fun cancel(): T? {
        val work = pending
        pending = null
        deferred = false
        return work
    }
}
