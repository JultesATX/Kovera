package com.jultesatx.ipodauto

import android.content.ComponentName
import android.content.Context
import android.graphics.Bitmap
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.service.notification.NotificationListenerService
import androidx.core.app.NotificationManagerCompat
import com.jultesatx.ipodauto.shared.LocalTrack
import java.io.ByteArrayOutputStream

/**
 * Service extending [NotificationListenerService] strictly to obtain the required
 * [ComponentName] token for [MediaSessionManager.getActiveSessions].
 *
 * PRIVACY & GOOGLE PLAY COMPLIANCE:
 * - This service DOES NOT override or implement `onNotificationPosted` or `onNotificationRemoved`.
 * - It DOES NOT inspect, process, read, store, or transmit private notification texts, messages, or user data.
 * - It ONLY accesses active media sessions in memory to retrieve audio metadata (title, artist, album,
 *   duration, album cover bitmap) and transport controls for current Bluetooth / Spotify playback.
 */
class BluetoothMediaNotificationListener : NotificationListenerService() {

    companion object {
        var instance: BluetoothMediaNotificationListener? = null

        fun isPermissionGranted(context: Context): Boolean {
            val enabledPackages = NotificationManagerCompat.getEnabledListenerPackages(context)
            return enabledPackages.contains(context.packageName)
        }

        fun getActiveExternalController(context: Context): MediaController? {
            if (!isPermissionGranted(context)) return null
            val manager = context.getSystemService(Context.MEDIA_SESSION_SERVICE) as? MediaSessionManager ?: return null
            val component = ComponentName(context, BluetoothMediaNotificationListener::class.java)
            return try {
                val sessions = manager.getActiveSessions(component)
                val controllers = sessions?.filterNotNull() ?: emptyList()
                // Prioritize playing sessions with metadata, or fall back to any session with valid state/metadata
                controllers.firstOrNull { controller ->
                    controller.playbackState?.state == PlaybackState.STATE_PLAYING && controller.metadata != null
                } ?: controllers.firstOrNull { controller ->
                    controller.playbackState != null || controller.metadata != null
                }
            } catch (_: Exception) {
                null
            }
        }

        fun extractTrackFromController(controller: MediaController?): LocalTrack? {
            if (controller == null) return null
            val metadata = controller.metadata ?: return null

            val title = metadata.getString(MediaMetadata.METADATA_KEY_TITLE)?.takeIf { it.isNotBlank() }
                ?: metadata.getString(MediaMetadata.METADATA_KEY_DISPLAY_TITLE)?.takeIf { it.isNotBlank() }
                ?: "Audio Bluetooth"

            val artist = metadata.getString(MediaMetadata.METADATA_KEY_ARTIST)?.takeIf { it.isNotBlank() }
                ?: metadata.getString(MediaMetadata.METADATA_KEY_ALBUM_ARTIST)?.takeIf { it.isNotBlank() }
                ?: "Dispositivo Externo"

            val album = metadata.getString(MediaMetadata.METADATA_KEY_ALBUM)?.takeIf { it.isNotBlank() }
                ?: "Bluetooth / Spotify"

            val duration = metadata.getLong(MediaMetadata.METADATA_KEY_DURATION).coerceAtLeast(0L)

            var artworkBytes: ByteArray? = null
            val bitmap: Bitmap? = metadata.getBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART)
                ?: metadata.getBitmap(MediaMetadata.METADATA_KEY_ART)

            if (bitmap != null) {
                try {
                    val stream = ByteArrayOutputStream()
                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
                    artworkBytes = stream.toByteArray()
                } catch (_: Exception) {
                    // Ignore compression failure
                }
            }

            return LocalTrack(
                id = 999999L,
                title = title,
                artist = artist,
                album = album,
                albumId = 999999L,
                durationMs = duration,
                contentUri = android.net.Uri.EMPTY,
                artworkBytes = artworkBytes,
            )
        }
    }

    override fun onCreate() {
        super.onCreate()
        instance = this
    }

    override fun onDestroy() {
        instance = null
        super.onDestroy()
    }
}
