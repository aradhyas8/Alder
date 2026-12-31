package dev.alder

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Test

class AfrRetryScheduleTest {
    @Test fun retriesAreBoundedAndAllowTheDisplayListToRecover() {
        val delays = (0..3).map { AfrRetrySchedule.delay(it)!! }
        assertEquals(listOf(250L, 1000L, 3000L, 8000L), delays)
        assertEquals(12250L, delays.sum())
        assertNull(AfrRetrySchedule.delay(-1))
        assertNull(AfrRetrySchedule.delay(4))
    }

    @Test fun sourcePickerResumeAfterPlaybackAlreadyStarted() {
        val retry = Any()
        val state = AfrRetryState<Any>()
        state.schedule(retry)
        assertSame(retry, state.defer())
        // onActivityResult can start playback before onResume clears the paused flag.
        assertNull(state.resume(foreground = false, playing = true))
        assertSame(retry, state.resume(foreground = true, playing = true))
        assertNull(state.resume(foreground = true, playing = true))
        assertSame(retry, state.pending)
    }

    @Test fun recoverableIdleKeepsTheSamePendingAttemptUntilPlaying() {
        val retry = Any()
        val state = AfrRetryState<Any>()
        state.schedule(retry)
        assertSame(retry, state.defer())
        assertNull(state.resume(foreground = true, playing = false))
        assertSame(retry, state.resume(foreground = true, playing = true))
        assertSame(retry, state.cancel())
        assertNull(state.pending)
    }

    @Test fun canceledOrReplacedWorkCannotResume() {
        val old = Any()
        val replacement = Any()
        val state = AfrRetryState<Any>()
        state.schedule(old)
        state.defer()
        assertSame(old, state.cancel())
        assertNull(state.resume(foreground = true, playing = true))
        state.schedule(replacement)
        assertNull(state.resume(foreground = true, playing = true))
        assertSame(replacement, state.pending)
    }
}
