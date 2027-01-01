package dev.alder

import android.content.Context
import android.content.Intent
import android.media.MediaMetadata
import android.media.session.MediaSession
import android.media.session.PlaybackState
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.view.KeyEvent

/** Activity-owned platform session. All calls and callbacks run on the main thread. */
@Suppress("DEPRECATION")
internal class AlderMediaSession(
    context: Context,
    private val canControl: () -> Boolean,
    private val pauseBufferedToggle: () -> Boolean,
    private val play: () -> Unit,
    private val pause: () -> Unit,
    private val seek: (Long) -> Unit,
    private val stop: () -> Unit,
) {
    private val session = MediaSession(context, "AlderPlayback")
    private var active = false
    private var released = false
    private var metadataKey: Pair<String, Long>? = null
    private var consumedBufferedToggle = false

    init {
        session.setFlags(MediaSession.FLAG_HANDLES_MEDIA_BUTTONS or MediaSession.FLAG_HANDLES_TRANSPORT_CONTROLS)
        session.setCallback(object : MediaSession.Callback() {
            override fun onMediaButtonEvent(intent: Intent): Boolean {
                val event = intent.getParcelableExtra<KeyEvent>(Intent.EXTRA_KEY_EVENT)
                if (event?.keyCode == KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE) {
                    if (consumedBufferedToggle) {
                        if (event.action == KeyEvent.ACTION_UP) consumedBufferedToggle = false
                        return true
                    }
                    if (event.action == KeyEvent.ACTION_DOWN && event.repeatCount == 0 &&
                        active && canControl() && pauseBufferedToggle()) {
                        consumedBufferedToggle = true
                        pause()
                        return true
                    }
                }
                return super.onMediaButtonEvent(intent)
            }
            override fun onPlay() { if (active && canControl()) play() }
            override fun onPause() { if (active && canControl()) pause() }
            override fun onSeekTo(pos: Long) { if (active && canControl()) seek(pos) }
            override fun onStop() { if (active && canControl()) stop() }
        }, Handler(Looper.getMainLooper()))
    }

    fun publish(
        state: SessionState, title: String, duration: Long, position: Long, speed: Float, seekable: Boolean,
    ) {
        check(Looper.myLooper() == Looper.getMainLooper())
        if (released) return
        if (state == SessionState.INACTIVE) {
            if (active) {
                session.setPlaybackState(PlaybackState.Builder().setState(PlaybackState.STATE_STOPPED, 0, 0f).build())
                session.isActive = false
                active = false
            }
            return
        }
        val key = title to duration
        if (metadataKey != key) {
            val metadata = MediaMetadata.Builder().putString(MediaMetadata.METADATA_KEY_TITLE, title)
            if (duration > 0) metadata.putLong(MediaMetadata.METADATA_KEY_DURATION, duration)
            session.setMetadata(metadata.build())
            metadataKey = key
        }
        val platformState = when (state) {
            SessionState.PLAYING -> PlaybackState.STATE_PLAYING
            SessionState.PAUSED -> PlaybackState.STATE_PAUSED
            SessionState.BUFFERING -> PlaybackState.STATE_BUFFERING
            SessionState.INACTIVE -> PlaybackState.STATE_STOPPED
        }
        var actions = PlaybackState.ACTION_PLAY or PlaybackState.ACTION_PAUSE or
            PlaybackState.ACTION_PLAY_PAUSE or PlaybackState.ACTION_STOP
        if (seekable) actions = actions or PlaybackState.ACTION_SEEK_TO
        session.setPlaybackState(PlaybackState.Builder().setActions(actions)
            .setState(platformState, position.coerceAtLeast(0), if (state == SessionState.PLAYING) speed else 0f,
                SystemClock.elapsedRealtime()).build())
        if (!active) {
            session.isActive = true
            active = true
        }
    }

    fun release() {
        if (released) return
        publish(SessionState.INACTIVE, "", 0, 0, 0f, false)
        released = true
        session.release()
    }
}
