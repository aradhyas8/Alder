package dev.alder

/** Pure state mapping for the platform session. */
internal enum class SessionEngine { IDLE, BUFFERING, READY, ENDED }
internal enum class SessionState { INACTIVE, BUFFERING, PLAYING, PAUSED }

internal fun sessionState(
    foreground: Boolean,
    armed: Boolean,
    engine: SessionEngine,
    playWhenReady: Boolean,
    playing: Boolean,
): SessionState {
    if (!foreground || !armed || engine == SessionEngine.ENDED) return SessionState.INACTIVE
    return when (engine) {
        SessionEngine.IDLE -> if (playWhenReady) SessionState.BUFFERING else SessionState.INACTIVE
        SessionEngine.BUFFERING -> if (playWhenReady) SessionState.BUFFERING else SessionState.PAUSED
        SessionEngine.READY -> when {
            !playWhenReady -> SessionState.PAUSED
            playing -> SessionState.PLAYING
            else -> SessionState.BUFFERING
        }
        SessionEngine.ENDED -> SessionState.INACTIVE
    }
}
