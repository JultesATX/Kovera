package com.jultesatx.ipodauto.shared

import android.content.Intent
import androidx.annotation.OptIn
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.LibraryResult
import androidx.media3.session.MediaLibraryService
import androidx.media3.session.MediaSession
import com.google.common.collect.ImmutableList
import com.google.common.util.concurrent.Futures
import com.google.common.util.concurrent.ListenableFuture

@OptIn(UnstableApi::class)
class PlaybackService : MediaLibraryService() {

    private var player: ExoPlayer? = null
    private var mediaLibrarySession: MediaLibrarySession? = null
    private lateinit var repository: LocalMusicRepository

    private var allTracks: List<LocalTrack> = emptyList()
    private var albums: List<LocalAlbum> = emptyList()

    private val libraryCallback = object : MediaLibrarySession.Callback {

        override fun onGetLibraryRoot(
            session: MediaLibrarySession,
            browser: MediaSession.ControllerInfo,
            params: LibraryParams?
        ): ListenableFuture<LibraryResult<MediaItem>> {
            val rootItem = MediaItem.Builder()
                .setMediaId("root")
                .setMediaMetadata(
                    MediaMetadata.Builder()
                        .setTitle("iPodAuto")
                        .setIsBrowsable(true)
                        .setIsPlayable(false)
                        .setMediaType(MediaMetadata.MEDIA_TYPE_FOLDER_MIXED)
                        .build()
                )
                .build()
            return Futures.immediateFuture(LibraryResult.ofItem(rootItem, params))
        }

        override fun onGetChildren(
            session: MediaLibrarySession,
            browser: MediaSession.ControllerInfo,
            parentId: String,
            page: Int,
            pageSize: Int,
            params: LibraryParams?
        ): ListenableFuture<LibraryResult<ImmutableList<MediaItem>>> {
            refreshLibraryIfNeeded()

            val children: List<MediaItem> = when (parentId) {
                "root" -> listOf(
                    folderItem(
                        id = "albums",
                        title = "Álbumes",
                        mediaType = MediaMetadata.MEDIA_TYPE_FOLDER_ALBUMS
                    ),
                    folderItem(
                        id = "tracks",
                        title = "Todas las canciones",
                        mediaType = MediaMetadata.MEDIA_TYPE_FOLDER_MIXED
                    )
                )

                "albums" -> albums.map { album ->
                    MediaItem.Builder()
                        .setMediaId("album_${album.id}")
                        .setMediaMetadata(
                            MediaMetadata.Builder()
                                .setTitle(album.name)
                                .setArtist(album.artist)
                                .setAlbumTitle(album.name)
                                .setArtworkData(album.artworkBytes, MediaMetadata.PICTURE_TYPE_FRONT_COVER)
                                .setIsBrowsable(true)
                                .setIsPlayable(false)
                                .setMediaType(MediaMetadata.MEDIA_TYPE_ALBUM)
                                .build()
                        )
                        .build()
                }

                "tracks" -> allTracks.map { it.toMediaItem() }

                else -> {
                    if (parentId.startsWith("album_")) {
                        val albumId = parentId.removePrefix("album_").toLongOrNull()
                        val album = albums.find { it.id == albumId }
                        album?.tracks?.map { it.toMediaItem() } ?: emptyList()
                    } else {
                        emptyList()
                    }
                }
            }

            return Futures.immediateFuture(
                LibraryResult.ofItemList(ImmutableList.copyOf(children), params)
            )
        }
    }

    override fun onCreate() {
        super.onCreate()
        repository = LocalMusicRepository(this)

        val exoPlayer = ExoPlayer.Builder(this)
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(C.USAGE_MEDIA)
                    .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
                    .build(),
                true
            )
            .setHandleAudioBecomingNoisy(true)
            .build()

        player = exoPlayer
        mediaLibrarySession = MediaLibrarySession.Builder(this, exoPlayer, libraryCallback)
            .build()
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaLibrarySession? {
        return mediaLibrarySession
    }

    override fun onTaskRemoved(rootIntent: Intent?) {
        val currentPlayer = player
        if (currentPlayer == null || !currentPlayer.playWhenReady || currentPlayer.mediaItemCount == 0) {
            stopSelf()
        }
    }

    override fun onDestroy() {
        mediaLibrarySession?.release()
        mediaLibrarySession = null
        player?.release()
        player = null
        super.onDestroy()
    }

    private fun refreshLibraryIfNeeded() {
        if (allTracks.isEmpty()) {
            allTracks = repository.loadTracks()
            albums = repository.groupByAlbum(allTracks)
        }
    }

    private fun folderItem(id: String, title: String, mediaType: @MediaMetadata.MediaType Int): MediaItem {
        return MediaItem.Builder()
            .setMediaId(id)
            .setMediaMetadata(
                MediaMetadata.Builder()
                    .setTitle(title)
                    .setIsBrowsable(true)
                    .setIsPlayable(false)
                    .setMediaType(mediaType)
                    .build()
            )
            .build()
    }

    private fun LocalTrack.toMediaItem(): MediaItem {
        return MediaItem.Builder()
            .setMediaId("track_$id")
            .setUri(contentUri)
            .setMediaMetadata(
                MediaMetadata.Builder()
                    .setTitle(title)
                    .setArtist(artist)
                    .setAlbumTitle(album)
                    .setArtworkData(artworkBytes, MediaMetadata.PICTURE_TYPE_FRONT_COVER)
                    .setIsBrowsable(false)
                    .setIsPlayable(true)
                    .setMediaType(MediaMetadata.MEDIA_TYPE_MUSIC)
                    .build()
            )
            .build()
    }
}