package dev.alder

import org.junit.Assert.assertEquals
import org.junit.Test

class MediaSessionPolicyTest {
    private fun state(engine: SessionEngine, ready: Boolean = true, playing: Boolean = false,
                      foreground: Boolean = true, armed: Boolean = true) =
        sessionState(foreground, armed, engine, ready, playing)

    @Test fun playingIsPublishedOnlyWhenActuallyPlaying() {
        assertEquals(SessionState.PLAYING, state(SessionEngine.READY, playing = true))
        assertEquals(SessionState.BUFFERING, state(SessionEngine.READY, playing = false))
    }
    @Test fun bufferingDoesNotBecomePaused() {
        assertEquals(SessionState.BUFFERING, state(SessionEngine.BUFFERING))
        assertEquals(SessionState.BUFFERING, state(SessionEngine.IDLE))
        assertEquals(SessionState.PAUSED, state(SessionEngine.BUFFERING, ready = false))
    }
    @Test fun explicitPauseWins() {
        assertEquals(SessionState.PAUSED, state(SessionEngine.READY, ready = false))
        assertEquals(SessionState.PAUSED, state(SessionEngine.READY, ready = false, playing = true))
        assertEquals(SessionState.INACTIVE, state(SessionEngine.IDLE, ready = false))
    }
    @Test fun backgroundAndUnstartedSessionsAreInactive() {
        for (engine in SessionEngine.values()) {
            assertEquals(SessionState.INACTIVE, state(engine, playing = true, foreground = false))
            assertEquals(SessionState.INACTIVE, state(engine, playing = true, armed = false))
        }
    }
    @Test fun endDoesNotLeavePlayingState() {
        assertEquals(SessionState.INACTIVE, state(SessionEngine.ENDED, playing = true))
    }

    @Test fun nativePlayDismissesPromptBeforeStartingPlayback() {
        assertEquals(SessionPlayAction.DISMISS_PROMPT, sessionPlayAction(true, false, false, true))
        assertEquals(SessionPlayAction.DISMISS_PROMPT, sessionPlayAction(true, false, true, true))
        assertEquals(SessionPlayAction.PLAY_NEXT, sessionPlayAction(true, true, false, true))
        assertEquals(SessionPlayAction.PREPARE_AND_PLAY, sessionPlayAction(false, false, true, true))
        assertEquals(SessionPlayAction.PLAY, sessionPlayAction(false, false, false, true))
    }

    @Test fun togglePausesOnlyWhenBufferingWithPlaybackRequested() {
        assertEquals(true, pauseBufferedSessionToggle(SessionEngine.BUFFERING, true))
        assertEquals(false, pauseBufferedSessionToggle(SessionEngine.BUFFERING, false))
        assertEquals(false, pauseBufferedSessionToggle(SessionEngine.READY, true))
        assertEquals(false, pauseBufferedSessionToggle(SessionEngine.IDLE, true))
    }

    @Test fun terminalDisarmStopsSessionWhileTemporaryIdleCanRecover() {
        assertEquals(SessionState.INACTIVE, state(SessionEngine.IDLE, ready = true, armed = false))
        assertEquals(SessionState.BUFFERING, state(SessionEngine.IDLE, ready = true, armed = true))
        assertEquals(SessionState.PLAYING, state(SessionEngine.READY, playing = true, armed = true))
    }
}
