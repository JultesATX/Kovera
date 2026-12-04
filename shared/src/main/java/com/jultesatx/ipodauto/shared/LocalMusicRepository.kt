package com.jultesatx.ipodauto.shared

import android.content.ContentUris
import android.content.Context
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.provider.MediaStore

data class LocalTrack(
    val id: Long,
    val title: String,
    val artist: String,
    val album: String,
    val albumId: Long,
    val durationMs: Long,
    val contentUri: Uri,
    val artworkBytes: ByteArray?
)

data class LocalAlbum(
    val id: Long,
    val name: String,
    val artist: String,
    val artworkBytes: ByteArray?,
    val tracks: List<LocalTrack>
)

class LocalMusicRepository(private val context: Context) {

    fun loadTracks(): List<LocalTrack> {
        val tracks = mutableListOf<LocalTrack>()
        val collection = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI

        val projection = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.ALBUM,
            MediaStore.Audio.Media.ALBUM_ID,
            MediaStore.Audio.Media.DURATION
        )

        val selection = "${MediaStore.Audio.Media.IS_MUSIC} != 0"
        val sortOrder = "${MediaStore.Audio.Media.ALBUM} ASC, ${MediaStore.Audio.Media.TITLE} ASC"

        context.contentResolver.query(
            collection,
            projection,
            selection,
            null,
            sortOrder
        )?.use { cursor ->
            val idCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
            val titleCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
            val artistCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
            val albumCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM)
            val albumIdCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM_ID)
            val durationCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)

            val coverCacheByAlbum = mutableMapOf<Long, ByteArray?>()

            while (cursor.moveToNext()) {
                val id = cursor.getLong(idCol)
                val title = cursor.getString(titleCol) ?: "Sin título"
                val artist = cursor.getString(artistCol) ?: "Artista desconocido"
                val album = cursor.getString(albumCol) ?: "Álbum desconocido"
                val albumId = cursor.getLong(albumIdCol)
                val durationMs = cursor.getLong(durationCol)
                val contentUri = ContentUris.withAppendedId(collection, id)

                val artworkBytes = coverCacheByAlbum.getOrPut(albumId) {
                    extractEmbeddedArtwork(contentUri)
                }

                tracks.add(
                    LocalTrack(
                        id = id,
                        title = title,
                        artist = artist,
                        album = album,
                        albumId = albumId,
                        durationMs = durationMs,
                        contentUri = contentUri,
                        artworkBytes = artworkBytes
                    )
                )
            }
        }

        return tracks
    }

    fun groupByAlbum(tracks: List<LocalTrack>): List<LocalAlbum> {
        return tracks
            .groupBy { it.albumId }
            .map { (albumId, albumTracks) ->
                val first = albumTracks.first()
                val cover = albumTracks.firstNotNullOfOrNull { it.artworkBytes }
                LocalAlbum(
                    id = albumId,
                    name = first.album,
                    artist = first.artist,
                    artworkBytes = cover,
                    tracks = albumTracks
                )
            }
    }

    private fun extractEmbeddedArtwork(uri: Uri): ByteArray? {
        val retriever = MediaMetadataRetriever()
        return try {
            retriever.setDataSource(context, uri)
            retriever.embeddedPicture
        } catch (_: Exception) {
            null
        } finally {
            try {
                retriever.release()
            } catch (_: Exception) {
            }
        }
    }
}