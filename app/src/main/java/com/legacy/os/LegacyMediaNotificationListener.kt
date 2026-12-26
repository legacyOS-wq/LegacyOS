package com.legacy.os

import android.content.ComponentName
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import androidx.compose.runtime.mutableStateOf

internal data class MediaPlaybackSnapshot(
    val accessEnabled: Boolean = false,
    val title: String = "",
    val artist: String = "",
    val isPlaying: Boolean = false,
    val canSkipPrevious: Boolean = false,
    val canSkipNext: Boolean = false,
    val hasSession: Boolean = false
)

internal object LegacyMediaSessionState {
    val snapshot = mutableStateOf(MediaPlaybackSnapshot())
    private var activeController: MediaController? = null

    fun setController(controller: MediaController?) {
        activeController = controller
        publish(controller, accessEnabled = true)
    }

    fun clearController() {
        activeController = null
        snapshot.value = MediaPlaybackSnapshot(accessEnabled = false)
    }

    private fun publish(controller: MediaController?, accessEnabled: Boolean) {
        val metadata = controller?.metadata
        val playback = controller?.playbackState
        val actions = playback?.actions ?: 0L
        snapshot.value = MediaPlaybackSnapshot(
            accessEnabled = accessEnabled,
            title = metadata?.getString(MediaMetadata.METADATA_KEY_TITLE).orEmpty(),
            artist = metadata?.getString(MediaMetadata.METADATA_KEY_ARTIST)
                ?: metadata?.getString(MediaMetadata.METADATA_KEY_ALBUM_ARTIST).orEmpty(),
            isPlaying = playback?.state == PlaybackState.STATE_PLAYING,
            canSkipPrevious = actions and PlaybackState.ACTION_SKIP_TO_PREVIOUS != 0L,
            canSkipNext = actions and PlaybackState.ACTION_SKIP_TO_NEXT != 0L,
            hasSession = controller != null
        )
    }

    fun refresh() = publish(activeController, snapshot.value.accessEnabled)

    fun togglePlayback() {
        val controller = activeController ?: return
        if (controller.playbackState?.state == PlaybackState.STATE_PLAYING) {
            controller.transportControls.pause()
        } else {
            controller.transportControls.play()
        }
    }

    fun skipPrevious() {
        activeController?.transportControls?.skipToPrevious()
    }

    fun skipNext() {
        activeController?.transportControls?.skipToNext()
    }
}

class LegacyMediaNotificationListener : NotificationListenerService() {
    private var sessionManager: MediaSessionManager? = null
    private var controllers = emptyList<MediaController>()

    private val callback = object : MediaController.Callback() {
        override fun onMetadataChanged(metadata: MediaMetadata?) {
            LegacyMediaSessionState.refresh()
        }

        override fun onPlaybackStateChanged(state: PlaybackState?) {
            LegacyMediaSessionState.refresh()
        }

        override fun onSessionDestroyed() {
            refreshSessions()
        }
    }

    override fun onListenerConnected() {
        super.onListenerConnected()
        sessionManager = getSystemService(MediaSessionManager::class.java)
        refreshSessions()
    }

    override fun onListenerDisconnected() {
        unregisterControllers()
        LegacyMediaSessionState.clearController()
        sessionManager = null
        super.onListenerDisconnected()
    }

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        refreshSessions()
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification) {
        refreshSessions()
    }

    private fun refreshSessions() {
        val manager = sessionManager ?: return
        val listener = ComponentName(this, LegacyMediaNotificationListener::class.java)
        val active = runCatching { manager.getActiveSessions(listener) }.getOrDefault(emptyList())
        controllers.filterNot { old -> active.any { it.sessionToken == old.sessionToken } }
            .forEach { runCatching { it.unregisterCallback(callback) } }
        active.filterNot { fresh -> controllers.any { it.sessionToken == fresh.sessionToken } }
            .forEach { runCatching { it.registerCallback(callback) } }
        controllers = active
        val selected = active.firstOrNull {
            it.playbackState?.state == PlaybackState.STATE_PLAYING
        } ?: active.firstOrNull()
        LegacyMediaSessionState.setController(selected)
    }

    private fun unregisterControllers() {
        controllers.forEach { runCatching { it.unregisterCallback(callback) } }
        controllers = emptyList()
    }
}
