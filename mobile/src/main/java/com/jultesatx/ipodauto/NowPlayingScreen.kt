package com.jultesatx.ipodauto

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jultesatx.ipodauto.shared.LocalTrack
import com.jultesatx.ipodauto.ui.theme.IPodAutoTheme
import java.util.Locale

@Composable
fun NowPlayingScreen(
    currentTrack: LocalTrack?,
    totalTracksInQueue: Int,
    currentTrackIndex: Int,
    isPlaying: Boolean,
    isShuffleMode: Boolean,
    isDarkTheme: Boolean,
    language: AppLanguage,
    batteryLevelPercent: Int,
    batteryDisplayMode: BatteryDisplayMode,
    positionMs: Long,
    durationMs: Long,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onToggleShuffle: () -> Unit,
    onSeek: (Long) -> Unit,
    onBackToCoverFlow: () -> Unit,
) {
    val bgColor = if (isDarkTheme) Color(0xFF000000) else Color(0xFFF2F4F7)
    val textColor = if (isDarkTheme) Color.White else Color(0xFF111111)
    val subTextColor = if (isDarkTheme) Color(0xFFAAAAAA) else Color(0xFF555555)

    val headerGradient = if (isDarkTheme) {
        listOf(Color(0xFF3A3D42), Color(0xFF1F2124))
    } else {
        listOf(Color(0xFFE6EBF0), Color(0xFFBCC6D0))
    }
    val headerBorder = if (isDarkTheme) Color(0xFF4A4D52) else Color(0xFF99A5B3)
    val density = LocalDensity.current

    val artBytes = currentTrack?.artworkBytes
    val bitmap = remember(artBytes) {
        artBytes?.let {
            try {
                BitmapFactory.decodeByteArray(it, 0, it.size)
            } catch (_: Exception) {
                null
            }
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = bgColor,
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
        ) {
            // Header Bar (Centered Title)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .background(Brush.verticalGradient(colors = headerGradient))
                    .border(0.5.dp, headerBorder)
                    .padding(horizontal = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (language == AppLanguage.SPANISH) "En reproducción" else "Now Playing",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = if (isDarkTheme) Color.White else Color(0xFF222222),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Start
                ) {
                    TextButton(
                        onClick = onBackToCoverFlow,
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = if (isDarkTheme) Color.White else Color(0xFF333333),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (language == AppLanguage.SPANISH) "Atrás" else "Back",
                            color = if (isDarkTheme) Color.White else Color(0xFF333333),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.End
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Default.PlayArrow else Icons.Default.Pause,
                        contentDescription = null,
                        tint = Color(0xFF007AFF),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    HorizontalBatteryIcon(
                        batteryLevelPercent = batteryLevelPercent,
                        displayMode = batteryDisplayMode,
                        isDarkTheme = isDarkTheme
                    )
                }
            }

            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                val isPortrait = maxHeight > maxWidth

                if (isPortrait) {
                    // MODO VERTICAL CLÁSICO: portada grande arriba, metadata limpia abajo y controles al pie
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 24.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Portada grande arriba con reflejo suave clásico
                        BoxWithConstraints(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                        ) {
                            val coverSide = minOf(maxWidth * 0.84f, maxHeight * 0.78f).coerceAtLeast(160.dp)
                            val reflectionHeight = coverSide * 0.16f

                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(coverSide)
                                        .clip(RoundedCornerShape(6.dp))
                                        .border(1.dp, Color(0xFF999999), RoundedCornerShape(6.dp))
                                        .background(if (isDarkTheme) Color(0xFF111111) else Color.White),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (bitmap != null) {
                                        Image(
                                            bitmap = bitmap.asImageBitmap(),
                                            contentDescription = currentTrack?.album,
                                            modifier = Modifier.fillMaxSize(),
                                            contentScale = ContentScale.Crop
                                        )
                                    } else {
                                        Image(
                                            painter = painterResource(id = R.drawable.default_album_cover),
                                            contentDescription = currentTrack?.album,
                                            modifier = Modifier.fillMaxSize(),
                                            contentScale = ContentScale.Crop
                                        )
                                    }
                                }

                                Box(
                                    modifier = Modifier
                                        .size(width = coverSide, height = reflectionHeight)
                                        .graphicsLayer {
                                            scaleY = -1f
                                            compositingStrategy = CompositingStrategy.Offscreen
                                        }
                                        .drawWithCache {
                                            val fadeMask = Brush.verticalGradient(
                                                colors = listOf(
                                                    Color.Transparent,
                                                    Color.Black.copy(alpha = 0.05f),
                                                    Color.Black.copy(alpha = 0.24f)
                                                )
                                            )
                                            onDrawWithContent {
                                                drawContent()
                                                drawRect(
                                                    brush = fadeMask,
                                                    blendMode = BlendMode.DstIn
                                                )
                                            }
                                        }
                                ) {
                                    if (bitmap != null) {
                                        Image(
                                            bitmap = bitmap.asImageBitmap(),
                                            contentDescription = null,
                                            modifier = Modifier.fillMaxSize(),
                                            contentScale = ContentScale.Crop
                                        )
                                    } else {
                                        Image(
                                            painter = painterResource(id = R.drawable.default_album_cover),
                                            contentDescription = null,
                                            modifier = Modifier.fillMaxSize(),
                                            contentScale = ContentScale.Crop
                                        )
                                    }
                                }
                            }
                        }

                        // Títulos y datos de la canción abajo
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 6.dp, bottom = 10.dp),
                            horizontalAlignment = Alignment.Start
                        ) {
                            Text(
                                text = currentTrack?.title ?: (if (language == AppLanguage.SPANISH) "Sin canción" else "No track"),
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                color = textColor,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = currentTrack?.artist ?: (if (language == AppLanguage.SPANISH) "Artista desconocido" else "Unknown Artist"),
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Medium,
                                color = subTextColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = currentTrack?.album ?: (if (language == AppLanguage.SPANISH) "Álbum desconocido" else "Unknown Album"),
                                fontSize = 16.sp,
                                color = subTextColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (totalTracksInQueue > 0) {
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = "${currentTrackIndex + 1} of $totalTracksInQueue",
                                    fontSize = 15.sp,
                                    color = subTextColor,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        // Barra de progreso y botones de control
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            var sliderPosition by remember { mutableStateOf<Float?>(null) }
                            val progress = sliderPosition ?: if (durationMs > 0) positionMs.toFloat() / durationMs.toFloat() else 0f

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = formatDuration(positionMs),
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = textColor
                                )

                                Spacer(modifier = Modifier.width(10.dp))

                                Slider(
                                    value = progress.coerceIn(0f, 1f),
                                    onValueChange = { newValue -> sliderPosition = newValue },
                                    onValueChangeFinished = {
                                        sliderPosition?.let { pos -> onSeek((pos * durationMs).toLong()) }
                                        sliderPosition = null
                                    },
                                    colors = SliderDefaults.colors(
                                        thumbColor = Color(0xFF007AFF),
                                        activeTrackColor = Color(0xFF007AFF),
                                        inactiveTrackColor = Color(0xFFD0D7DE)
                                    ),
                                    modifier = Modifier.weight(1f)
                                )

                                Spacer(modifier = Modifier.width(10.dp))

                                Text(
                                    text = formatRemainingDuration(durationMs, positionMs),
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = textColor
                                )
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(
                                    onClick = onToggleShuffle,
                                    modifier = Modifier.size(44.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Shuffle,
                                        contentDescription = "Shuffle",
                                        tint = if (isShuffleMode) Color(0xFF007AFF) else Color.Gray,
                                        modifier = Modifier.size(26.dp)
                                    )
                                }

                                IconButton(onClick = onPrevious) {
                                    Icon(
                                        imageVector = Icons.Default.SkipPrevious,
                                        contentDescription = "Anterior",
                                        tint = textColor,
                                        modifier = Modifier.size(46.dp)
                                    )
                                }

                                IconButton(
                                    onClick = onPlayPause,
                                    modifier = Modifier.size(62.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                        contentDescription = if (isPlaying) "Pausar" else "Reproducir",
                                        tint = textColor,
                                        modifier = Modifier.size(54.dp)
                                    )
                                }

                                IconButton(onClick = onNext) {
                                    Icon(
                                        imageVector = Icons.Default.SkipNext,
                                        contentDescription = "Siguiente",
                                        tint = textColor,
                                        modifier = Modifier.size(46.dp)
                                    )
                                }
                            }
                        }
                    }
                } else {
                    // MODO HORIZONTAL: diseño clásico lado a lado (tablet / auto)
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 24.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            BoxWithConstraints(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .weight(0.42f)
                                    .fillMaxHeight()
                                    .padding(end = 24.dp)
                            ) {
                                val coverSide = (maxHeight * 0.64f).coerceAtMost(maxWidth * 0.85f)
                                val reflectionSideHeight = coverSide * 0.36f

                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center,
                                    modifier = Modifier.graphicsLayer {
                                        rotationY = 18f
                                        rotationX = 2.5f
                                        cameraDistance = 16f * density.density
                                    }
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(coverSide)
                                            .clip(RoundedCornerShape(6.dp))
                                            .border(1.dp, Color(0xFF999999), RoundedCornerShape(6.dp))
                                            .background(if (isDarkTheme) Color(0xFF111111) else Color.White),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (bitmap != null) {
                                            Image(
                                                bitmap = bitmap.asImageBitmap(),
                                                contentDescription = currentTrack?.album,
                                                modifier = Modifier.fillMaxSize(),
                                                contentScale = ContentScale.Crop
                                            )
                                        } else {
                                            Image(
                                                painter = painterResource(id = R.drawable.default_album_cover),
                                                contentDescription = currentTrack?.album,
                                                modifier = Modifier.fillMaxSize(),
                                                contentScale = ContentScale.Crop
                                            )
                                        }
                                    }

                                    Box(
                                        modifier = Modifier
                                            .size(width = coverSide, height = reflectionSideHeight)
                                            .graphicsLayer {
                                                scaleY = -1f
                                                compositingStrategy = CompositingStrategy.Offscreen
                                            }
                                            .drawWithCache {
                                                val fadeMask = Brush.verticalGradient(
                                                    colors = listOf(
                                                        Color.Transparent,
                                                        Color.Black.copy(alpha = 0.08f),
                                                        Color.Black.copy(alpha = 0.32f)
                                                    )
                                                )
                                                onDrawWithContent {
                                                    drawContent()
                                                    drawRect(
                                                        brush = fadeMask,
                                                        blendMode = BlendMode.DstIn
                                                    )
                                                }
                                            }
                                    ) {
                                        if (bitmap != null) {
                                            Image(
                                                bitmap = bitmap.asImageBitmap(),
                                                contentDescription = null,
                                                modifier = Modifier.fillMaxSize(),
                                                contentScale = ContentScale.Crop
                                            )
                                        } else {
                                            Image(
                                                painter = painterResource(id = R.drawable.default_album_cover),
                                                contentDescription = null,
                                                modifier = Modifier.fillMaxSize(),
                                                contentScale = ContentScale.Crop
                                            )
                                        }
                                    }
                                }
                            }

                            Column(
                                modifier = Modifier
                                    .weight(0.58f)
                                    .fillMaxHeight(),
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = currentTrack?.title ?: (if (language == AppLanguage.SPANISH) "Sin canción" else "No track"),
                                    fontSize = 26.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = textColor,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = currentTrack?.artist ?: (if (language == AppLanguage.SPANISH) "Artista desconocido" else "Unknown Artist"),
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = subTextColor,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = currentTrack?.album ?: (if (language == AppLanguage.SPANISH) "Álbum desconocido" else "Unknown Album"),
                                    fontSize = 17.sp,
                                    color = subTextColor,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(18.dp))
                                if (totalTracksInQueue > 0) {
                                    Text(
                                        text = "${currentTrackIndex + 1} of $totalTracksInQueue",
                                        fontSize = 16.sp,
                                        color = subTextColor,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }

                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            var sliderPosition by remember { mutableStateOf<Float?>(null) }
                            val progress = sliderPosition ?: if (durationMs > 0) positionMs.toFloat() / durationMs.toFloat() else 0f

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = formatDuration(positionMs),
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = textColor
                                )

                                Spacer(modifier = Modifier.width(12.dp))

                                Slider(
                                    value = progress.coerceIn(0f, 1f),
                                    onValueChange = { newValue -> sliderPosition = newValue },
                                    onValueChangeFinished = {
                                        sliderPosition?.let { pos -> onSeek((pos * durationMs).toLong()) }
                                        sliderPosition = null
                                    },
                                    colors = SliderDefaults.colors(
                                        thumbColor = Color(0xFF007AFF),
                                        activeTrackColor = Color(0xFF007AFF),
                                        inactiveTrackColor = Color(0xFFD0D7DE)
                                    ),
                                    modifier = Modifier.weight(1f)
                                )

                                Spacer(modifier = Modifier.width(12.dp))

                                Text(
                                    text = formatRemainingDuration(durationMs, positionMs),
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = textColor
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(
                                    onClick = onToggleShuffle,
                                    modifier = Modifier.size(44.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Shuffle,
                                        contentDescription = "Shuffle",
                                        tint = if (isShuffleMode) Color(0xFF007AFF) else Color.Gray,
                                        modifier = Modifier.size(26.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.width(36.dp))

                                IconButton(onClick = onPrevious) {
                                    Icon(
                                        imageVector = Icons.Default.SkipPrevious,
                                        contentDescription = "Anterior",
                                        tint = textColor,
                                        modifier = Modifier.size(48.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.width(40.dp))

                                IconButton(
                                    onClick = onPlayPause,
                                    modifier = Modifier.size(64.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                        contentDescription = if (isPlaying) "Pausar" else "Reproducir",
                                        tint = textColor,
                                        modifier = Modifier.size(56.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.width(40.dp))

                                IconButton(onClick = onNext) {
                                    Icon(
                                        imageVector = Icons.Default.SkipNext,
                                        contentDescription = "Siguiente",
                                        tint = textColor,
                                        modifier = Modifier.size(48.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun formatDuration(ms: Long): String {
    val totalSeconds = ms / 1000
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return String.format(Locale.getDefault(), "%d:%02d", minutes, seconds)
}

private fun formatRemainingDuration(durationMs: Long, positionMs: Long): String {
    val remainingMs = (durationMs - positionMs).coerceAtLeast(0L)
    val totalSeconds = remainingMs / 1000
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return String.format(Locale.getDefault(), "-%d:%02d", minutes, seconds)
}

@Preview(name = "Now Playing - Portrait Phone", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
fun NowPlayingScreenPreviewPortrait() {
    IPodAutoTheme {
        NowPlayingScreen(
            currentTrack = PreviewData.sampleTracks.first(),
            totalTracksInQueue = 12,
            currentTrackIndex = 0,
            isPlaying = true,
            isShuffleMode = false,
            isDarkTheme = false,
            language = AppLanguage.SPANISH,
            batteryLevelPercent = 85,
            batteryDisplayMode = BatteryDisplayMode.ICON,
            positionMs = 4000L,
            durationMs = 142000L,
            onPlayPause = {},
            onNext = {},
            onPrevious = {},
            onToggleShuffle = {},
            onSeek = {},
            onBackToCoverFlow = {},
        )
    }
}

@Preview(name = "Now Playing - Tablet/Car Light", showBackground = true, widthDp = 1024, heightDp = 600)
@Composable
fun NowPlayingScreenPreviewLight() {
    IPodAutoTheme {
        NowPlayingScreen(
            currentTrack = PreviewData.sampleTracks.first(),
            totalTracksInQueue = 12,
            currentTrackIndex = 0,
            isPlaying = true,
            isShuffleMode = false,
            isDarkTheme = false,
            language = AppLanguage.SPANISH,
            batteryLevelPercent = 85,
            batteryDisplayMode = BatteryDisplayMode.ICON,
            positionMs = 4000L,
            durationMs = 142000L,
            onPlayPause = {},
            onNext = {},
            onPrevious = {},
            onToggleShuffle = {},
            onSeek = {},
            onBackToCoverFlow = {},
        )
    }
}

@Preview(name = "Now Playing - Tablet/Car Dark", showBackground = true, widthDp = 800, heightDp = 450)
@Composable
fun NowPlayingScreenPreviewDark() {
    IPodAutoTheme {
        NowPlayingScreen(
            currentTrack = PreviewData.sampleTracks.first(),
            totalTracksInQueue = 12,
            currentTrackIndex = 0,
            isPlaying = true,
            isShuffleMode = true,
            isDarkTheme = true,
            language = AppLanguage.SPANISH,
            batteryLevelPercent = 85,
            batteryDisplayMode = BatteryDisplayMode.ICON,
            positionMs = 4000L,
            durationMs = 142000L,
            onPlayPause = {},
            onNext = {},
            onPrevious = {},
            onToggleShuffle = {},
            onSeek = {},
            onBackToCoverFlow = {},
        )
    }
}