package dev.alder

/** Pure state mapping for the platform session. */
internal enum class SessionEngine { IDLE, BUFFERING, READY, ENDED }
internal enum class SessionState { INACTIVE, BUFFERING, PLAYING, PAUSED }

internal enum class SessionPlayAction { DISMISS_PROMPT, PLAY_NEXT, PREPARE_AND_PLAY, PLAY }

internal fun sessionPlayAction(stillPromptVisible: Boolean, nextEpisodePrompt: Boolean, idle: Boolean, prepared: Boolean) =
    when {
        stillPromptVisible && nextEpisodePrompt -> SessionPlayAction.PLAY_NEXT
        stillPromptVisible -> SessionPlayAction.DISMISS_PROMPT
        idle && prepared -> SessionPlayAction.PREPARE_AND_PLAY
        else -> SessionPlayAction.PLAY
    }

internal fun pauseBufferedSessionToggle(engine: SessionEngine, playWhenReady: Boolean) =
    engine == SessionEngine.BUFFERING && playWhenReady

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
