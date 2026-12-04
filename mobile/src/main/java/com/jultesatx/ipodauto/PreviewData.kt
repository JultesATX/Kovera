package com.jultesatx.ipodauto

import android.net.Uri
import com.jultesatx.ipodauto.shared.LocalAlbum
import com.jultesatx.ipodauto.shared.LocalTrack

object PreviewData {
    val sampleTracks = listOf(
        LocalTrack(
            id = 1L,
            title = "Come Together",
            artist = "The Beatles",
            album = "Abbey Road",
            albumId = 101L,
            durationMs = 259000L,
            contentUri = Uri.EMPTY,
            artworkBytes = null
        ),
        LocalTrack(
            id = 2L,
            title = "Something",
            artist = "The Beatles",
            album = "Abbey Road",
            albumId = 101L,
            durationMs = 182000L,
            contentUri = Uri.EMPTY,
            artworkBytes = null
        ),
        LocalTrack(
            id = 3L,
            title = "Over the Horizon",
            artist = "Samsung",
            album = "Brand Music 2023",
            albumId = 102L,
            durationMs = 205000L,
            contentUri = Uri.EMPTY,
            artworkBytes = null
        ),
        LocalTrack(
            id = 4L,
            title = "Promiscuous",
            artist = "Nelly Furtado",
            album = "Loose",
            albumId = 103L,
            durationMs = 242000L,
            contentUri = Uri.EMPTY,
            artworkBytes = null
        ),
        LocalTrack(
            id = 5L,
            title = "Stronger",
            artist = "Kanye West",
            album = "Graduation",
            albumId = 104L,
            durationMs = 312000L,
            contentUri = Uri.EMPTY,
            artworkBytes = null
        ),
        LocalTrack(
            id = 6L,
            title = "Money",
            artist = "Pink Floyd",
            album = "The Dark Side of the Moon",
            albumId = 105L,
            durationMs = 382000L,
            contentUri = Uri.EMPTY,
            artworkBytes = null
        ),
        LocalTrack(
            id = 7L,
            title = "Billie Jean",
            artist = "Michael Jackson",
            album = "Thriller",
            albumId = 106L,
            durationMs = 294000L,
            contentUri = Uri.EMPTY,
            artworkBytes = null
        ),
        LocalTrack(
            id = 8L,
            title = "Go Your Own Way",
            artist = "Fleetwood Mac",
            album = "Rumours",
            albumId = 107L,
            durationMs = 218000L,
            contentUri = Uri.EMPTY,
            artworkBytes = null
        ),
        LocalTrack(
            id = 9L,
            title = "Hotel California",
            artist = "Eagles",
            album = "Hotel California",
            albumId = 108L,
            durationMs = 391000L,
            contentUri = Uri.EMPTY,
            artworkBytes = null
        )
    )

    val sampleAlbums = listOf(
        LocalAlbum(
            id = 101L,
            name = "Abbey Road",
            artist = "The Beatles",
            artworkBytes = null,
            tracks = sampleTracks.subList(0, 2)
        ),
        LocalAlbum(
            id = 102L,
            name = "Brand Music 2023",
            artist = "Samsung",
            artworkBytes = null,
            tracks = sampleTracks.subList(2, 3)
        ),
        LocalAlbum(
            id = 103L,
            name = "Loose",
            artist = "Nelly Furtado",
            artworkBytes = null,
            tracks = sampleTracks.subList(3, 4)
        ),
        LocalAlbum(
            id = 104L,
            name = "Graduation",
            artist = "Kanye West",
            artworkBytes = null,
            tracks = sampleTracks.subList(4, 5)
        ),
        LocalAlbum(
            id = 105L,
            name = "The Dark Side of the Moon",
            artist = "Pink Floyd",
            artworkBytes = null,
            tracks = sampleTracks.subList(5, 6)
        ),
        LocalAlbum(
            id = 106L,
            name = "Thriller",
            artist = "Michael Jackson",
            artworkBytes = null,
            tracks = sampleTracks.subList(6, 7)
        ),
        LocalAlbum(
            id = 107L,
            name = "Rumours",
            artist = "Fleetwood Mac",
            artworkBytes = null,
            tracks = sampleTracks.subList(7, 8)
        ),
        LocalAlbum(
            id = 108L,
            name = "Hotel California",
            artist = "Eagles",
            artworkBytes = null,
            tracks = sampleTracks.subList(8, 9)
        )
    )
}
