package com.jultesatx.ipodauto

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.filled.Airplay
import androidx.compose.material.icons.filled.FormatQuote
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
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jultesatx.ipodauto.shared.LocalTrack
import com.jultesatx.ipodauto.ui.theme.IPodAutoTheme
import java.util.Locale

private fun enrichColor(rawColor: Color, isDarkTheme: Boolean): Color {
    val hsv = FloatArray(3)
    android.graphics.Color.colorToHSV(rawColor.toArgb(), hsv)
    val sat = (hsv[1] * 1.35f).coerceIn(0.32f, 0.92f)
    val value = if (isDarkTheme) {
        hsv[2].coerceIn(0.24f, 0.68f)
    } else {
        hsv[2].coerceIn(0.38f, 0.86f)
    }
    return Color(android.graphics.Color.HSVToColor(floatArrayOf(hsv[0], sat, value)))
}

private fun extractArtworkPalette(
    bitmap: Bitmap?,
    isDarkTheme: Boolean
): List<Color> {
    if (bitmap == null || bitmap.width <= 0 || bitmap.height <= 0) {
        return if (isDarkTheme) {
            listOf(Color(0xFF42183B), Color(0xFF1D1842), Color(0xFF0C0A14))
        } else {
            listOf(Color(0xFFE9C4D0), Color(0xFFCFD9F7), Color(0xFFF3ECEF))
        }
    }

    return try {
        val w = bitmap.width
        val h = bitmap.height
        val fractions = listOf(0.16f, 0.34f, 0.50f, 0.68f, 0.84f)
        val samples = mutableListOf<Color>()

        for (fx in fractions) {
            for (fy in fractions) {
                val px = (w * fx).toInt().coerceIn(0, w - 1)
                val py = (h * fy).toInt().coerceIn(0, h - 1)
                samples.add(Color(bitmap.getPixel(px, py)))
            }
        }

        val ranked = samples.sortedByDescending { c ->
            val hsv = FloatArray(3)
            android.graphics.Color.colorToHSV(c.toArgb(), hsv)
            hsv[1] * 1.5f + (1f - kotlin.math.abs(hsv[2] - 0.52f)) * 0.45f
        }

        val c1 = enrichColor(ranked.firstOrNull() ?: Color(0xFF7A2226), isDarkTheme)
        val c2 = enrichColor(ranked.getOrNull(4) ?: c1, isDarkTheme)
        val c3 = enrichColor(ranked.getOrNull(9) ?: c2, isDarkTheme)

        val a1 = if (isDarkTheme) 0.72f else 0.58f
        val a2 = if (isDarkTheme) 0.54f else 0.42f
        val a3 = if (isDarkTheme) 0.34f else 0.24f

        listOf(
            c1.copy(alpha = a1),
            c2.copy(alpha = a2),
            c3.copy(alpha = a3)
        )
    } catch (_: Exception) {
        if (isDarkTheme) {
            listOf(Color(0xFF42183B), Color(0xFF1D1842), Color(0xFF0C0A14))
        } else {
            listOf(Color(0xFFE9C4D0), Color(0xFFCFD9F7), Color(0xFFF3ECEF))
        }
    }
}

@Composable
private fun GlassOrBorderCircleButton(
    onClick: () -> Unit,
    contentDescription: String,
    icon: ImageVector,
    iconSize: Dp,
    buttonSize: Dp,
    iconTint: Color,
    borderColor: Color,
    isGlassActive: Boolean,
    glassTint: Float,
    isDarkTheme: Boolean,
    materialStyle: AppMaterialStyle,
    modifier: Modifier = Modifier,
    highlightFill: Color? = null
) {
    val t = glassTint.coerceIn(0f, 1f)
    val diffusedAlpha = (0.14f + t * 0.46f).coerceIn(0.14f, 0.60f)
    val diffusedFill = if (isDarkTheme) {
        Color(0xFF222733).copy(alpha = diffusedAlpha)
    } else {
        Color.White.copy(alpha = (0.35f + t * 0.50f).coerceIn(0.35f, 0.85f))
    }

    Box(
        modifier = modifier
            .size(buttonSize)
            .clip(CircleShape)
            .then(
                if (highlightFill != null) {
                    Modifier.background(highlightFill)
                } else if (isGlassActive) {
                    Modifier
                        .background(diffusedFill, CircleShape)
                        .liquidGlass(
                            tintAmount = t,
                            shape = CircleShape,
                            isDarkTheme = isDarkTheme,
                            materialStyle = materialStyle
                        )
                } else {
                    Modifier.background(
                        if (isDarkTheme) Color.White.copy(alpha = 0.14f)
                        else Color.White.copy(alpha = 0.78f)
                    )
                }
            )
            .border(
                width = 1.5.dp,
                color = borderColor,
                shape = CircleShape
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = iconTint,
            modifier = Modifier.size(iconSize)
        )
    }
}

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
    queueTracks: List<LocalTrack> = emptyList(),
    materialStyle: AppMaterialStyle = AppMaterialStyle.CLASSIC,
    visualScheme: AppVisualScheme = AppVisualScheme.CLASSIC,
    glassTint: Float = 0.25f,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onToggleShuffle: () -> Unit,
    onSeek: (Long) -> Unit,
    onSelectQueueTrack: (Int) -> Unit = {},
    onBackToCoverFlow: () -> Unit,
) {
    var showLyricsDialog by remember { mutableStateOf(false) }
    var showQueueDialog by remember { mutableStateOf(false) }
    var showAudioOutputDialog by remember { mutableStateOf(false) }

    val activeAccent = if (visualScheme == AppVisualScheme.MODERN) AppleMusicAccent else Color(0xFF007AFF)
    val isGlassActive = materialStyle == AppMaterialStyle.LIQUID_GLASS
    val showArtworkGradient = isGlassActive || visualScheme == AppVisualScheme.MODERN
    val clampedTint = glassTint.coerceIn(0f, 1f)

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

    val artworkGradientColors = remember(bitmap, isDarkTheme, showArtworkGradient) {
        if (showArtworkGradient) {
            extractArtworkPalette(bitmap, isDarkTheme)
        } else {
            emptyList()
        }
    }

    // Con glassTint bajo = más transparente (se ve más el color de portada)
    // Con glassTint alto = más opaco/difuminado (velo esmerilado más cargado)
    val glassFrostColor = remember(isGlassActive, clampedTint, isDarkTheme) {
        if (!isGlassActive) {
            Color.Transparent
        } else {
            val frostAlpha = (0.06f + clampedTint * 0.54f).coerceIn(0.06f, 0.60f)
            if (isDarkTheme) {
                Color(0xFF181C26).copy(alpha = frostAlpha)
            } else {
                Color.White.copy(alpha = frostAlpha)
            }
        }
    }

    val textColor = if (isDarkTheme) Color.White else Color(0xFF111111)
    val subTextColor = if (isDarkTheme) Color(0xFFE0E0E0) else Color(0xFF3A3A3A)

    val buttonBorderColor = if (isGlassActive) {
        Color.White.copy(alpha = if (isDarkTheme) 0.80f else 0.96f)
    } else {
        if (isDarkTheme) Color.White.copy(alpha = 0.55f) else Color.Black.copy(alpha = 0.45f)
    }

    val headerGradient = if (isDarkTheme) {
        listOf(Color(0xFF3A3D42), Color(0xFF1F2124))
    } else {
        listOf(Color(0xFFE6EBF0), Color(0xFFBCC6D0))
    }
    val headerBorder = if (isDarkTheme) Color(0xFF4A4D52) else Color(0xFF99A5B3)
    val density = LocalDensity.current

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = if (showArtworkGradient) Color.Transparent else {
            if (isDarkTheme) Color(0xFF000000) else Color(0xFFF2F4F7)
        },
        tonalElevation = 0.dp
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            if (showArtworkGradient && artworkGradientColors.isNotEmpty()) {
                val baseWash = if (isDarkTheme) Color(0xFF0C0C12) else Color(0xFFF5F2F4)
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(baseWash)
                        .background(Brush.verticalGradient(artworkGradientColors))
                )
                if (isGlassActive) {
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(glassFrostColor)
                    )
                }
            }

            Column(modifier = Modifier.fillMaxSize()) {
                // Header Bar
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .then(
                            if (isGlassActive) {
                                Modifier.liquidGlass(
                                    tintAmount = clampedTint,
                                    shape = RoundedCornerShape(0.dp),
                                    isDarkTheme = isDarkTheme,
                                    materialStyle = materialStyle
                                )
                            } else {
                                Modifier
                                    .background(Brush.verticalGradient(colors = headerGradient))
                                    .border(0.5.dp, headerBorder)
                            }
                        )
                        .padding(horizontal = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (language == AppLanguage.SPANISH) "En reproducción" else "Now Playing",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = if (visualScheme == AppVisualScheme.MODERN) activeAccent else (if (isDarkTheme) Color.White else Color(0xFF222222)),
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
                                tint = if (visualScheme == AppVisualScheme.MODERN) activeAccent else (if (isDarkTheme) Color.White else Color(0xFF333333)),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (language == AppLanguage.SPANISH) "Atrás" else "Back",
                                color = if (visualScheme == AppVisualScheme.MODERN) activeAccent else (if (isDarkTheme) Color.White else Color(0xFF333333)),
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
                            tint = activeAccent,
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

                    if (visualScheme == AppVisualScheme.MODERN) {
                        // ESQUEMA MODERNO (APPLE MUSIC STYLE)
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 24.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.SpaceBetween,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            BoxWithConstraints(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f)
                            ) {
                                val coverSide = minOf(maxWidth * 0.78f, maxHeight * 0.72f).coerceAtLeast(150.dp)

                                Card(
                                    shape = RoundedCornerShape(16.dp),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 12.dp),
                                    modifier = Modifier.size(coverSide)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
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
                                }
                            }

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = currentTrack?.title ?: (if (language == AppLanguage.SPANISH) "Sin canción" else "No track"),
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = textColor,
                                    textAlign = TextAlign.Center,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = currentTrack?.artist ?: (if (language == AppLanguage.SPANISH) "Artista desconocido" else "Unknown Artist"),
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = subTextColor,
                                    textAlign = TextAlign.Center,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            // Botones rápidos: Letras, A continuación, Salida de Audio
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                GlassOrBorderCircleButton(
                                    onClick = { showLyricsDialog = true },
                                    contentDescription = "Lyrics",
                                    icon = Icons.Default.FormatQuote,
                                    iconSize = 20.dp,
                                    buttonSize = 44.dp,
                                    iconTint = textColor,
                                    borderColor = buttonBorderColor,
                                    isGlassActive = isGlassActive,
                                    glassTint = clampedTint,
                                    isDarkTheme = isDarkTheme,
                                    materialStyle = materialStyle
                                )

                                Spacer(modifier = Modifier.width(20.dp))

                                GlassOrBorderCircleButton(
                                    onClick = { showQueueDialog = true },
                                    contentDescription = "Queue",
                                    icon = Icons.AutoMirrored.Filled.QueueMusic,
                                    iconSize = 20.dp,
                                    buttonSize = 44.dp,
                                    iconTint = textColor,
                                    borderColor = buttonBorderColor,
                                    isGlassActive = isGlassActive,
                                    glassTint = clampedTint,
                                    isDarkTheme = isDarkTheme,
                                    materialStyle = materialStyle
                                )

                                Spacer(modifier = Modifier.width(20.dp))

                                GlassOrBorderCircleButton(
                                    onClick = { showAudioOutputDialog = true },
                                    contentDescription = "Audio Output",
                                    icon = Icons.Default.Airplay,
                                    iconSize = 20.dp,
                                    buttonSize = 44.dp,
                                    iconTint = textColor,
                                    borderColor = buttonBorderColor,
                                    isGlassActive = isGlassActive,
                                    glassTint = clampedTint,
                                    isDarkTheme = isDarkTheme,
                                    materialStyle = materialStyle
                                )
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
                                        .padding(vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = formatDuration(positionMs),
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = textColor
                                    )

                                    Spacer(modifier = Modifier.width(8.dp))

                                    Slider(
                                        value = progress.coerceIn(0f, 1f),
                                        onValueChange = { newValue -> sliderPosition = newValue },
                                        onValueChangeFinished = {
                                            sliderPosition?.let { pos -> onSeek((pos * durationMs).toLong()) }
                                            sliderPosition = null
                                        },
                                        colors = SliderDefaults.colors(
                                            thumbColor = activeAccent,
                                            activeTrackColor = activeAccent,
                                            inactiveTrackColor = if (isDarkTheme) Color.White.copy(alpha = 0.25f) else Color.Black.copy(alpha = 0.15f)
                                        ),
                                        modifier = Modifier.weight(1f)
                                    )

                                    Spacer(modifier = Modifier.width(8.dp))

                                    Text(
                                        text = formatRemainingDuration(durationMs, positionMs),
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = textColor
                                    )
                                }

                                Spacer(modifier = Modifier.height(6.dp))

                                // 5 botones inferiores uniformes (Shuffle + 3 centrados)
                                Box(
                                    modifier = Modifier.fillMaxWidth(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    GlassOrBorderCircleButton(
                                        onClick = onToggleShuffle,
                                        contentDescription = "Shuffle",
                                        icon = Icons.Default.Shuffle,
                                        iconSize = 22.dp,
                                        buttonSize = 48.dp,
                                        iconTint = if (isShuffleMode) activeAccent else textColor.copy(alpha = 0.85f),
                                        borderColor = if (isShuffleMode) activeAccent else buttonBorderColor,
                                        isGlassActive = isGlassActive,
                                        glassTint = clampedTint,
                                        isDarkTheme = isDarkTheme,
                                        materialStyle = materialStyle,
                                        modifier = Modifier.align(Alignment.CenterStart)
                                    )

                                    Row(
                                        modifier = Modifier.align(Alignment.Center),
                                        horizontalArrangement = Arrangement.spacedBy(24.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        GlassOrBorderCircleButton(
                                            onClick = onPrevious,
                                            contentDescription = "Anterior",
                                            icon = Icons.Default.SkipPrevious,
                                            iconSize = 28.dp,
                                            buttonSize = 52.dp,
                                            iconTint = textColor,
                                            borderColor = buttonBorderColor,
                                            isGlassActive = isGlassActive,
                                            glassTint = clampedTint,
                                            isDarkTheme = isDarkTheme,
                                            materialStyle = materialStyle
                                        )

                                        GlassOrBorderCircleButton(
                                            onClick = onPlayPause,
                                            contentDescription = if (isPlaying) "Pausar" else "Reproducir",
                                            icon = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                            iconSize = 30.dp,
                                            buttonSize = 56.dp,
                                            iconTint = Color.White,
                                            borderColor = Color.White.copy(alpha = 0.92f),
                                            isGlassActive = isGlassActive,
                                            glassTint = clampedTint,
                                            isDarkTheme = isDarkTheme,
                                            materialStyle = materialStyle,
                                            highlightFill = activeAccent
                                        )

                                        GlassOrBorderCircleButton(
                                            onClick = onNext,
                                            contentDescription = "Siguiente",
                                            icon = Icons.Default.SkipNext,
                                            iconSize = 28.dp,
                                            buttonSize = 52.dp,
                                            iconTint = textColor,
                                            borderColor = buttonBorderColor,
                                            isGlassActive = isGlassActive,
                                            glassTint = clampedTint,
                                            isDarkTheme = isDarkTheme,
                                            materialStyle = materialStyle
                                        )
                                    }
                                }
                            }
                        }
                    } else if (isPortrait) {
                        // ESQUEMA CLÁSICO: VERTICAL
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 24.dp, vertical = 14.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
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

                                Box(
                                    modifier = Modifier.fillMaxWidth(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    GlassOrBorderCircleButton(
                                        onClick = onToggleShuffle,
                                        contentDescription = "Shuffle",
                                        icon = Icons.Default.Shuffle,
                                        iconSize = 22.dp,
                                        buttonSize = 48.dp,
                                        iconTint = if (isShuffleMode) Color(0xFF007AFF) else textColor.copy(alpha = 0.85f),
                                        borderColor = if (isShuffleMode) Color(0xFF007AFF) else buttonBorderColor,
                                        isGlassActive = isGlassActive,
                                        glassTint = clampedTint,
                                        isDarkTheme = isDarkTheme,
                                        materialStyle = materialStyle,
                                        modifier = Modifier.align(Alignment.CenterStart)
                                    )

                                    Row(
                                        modifier = Modifier.align(Alignment.Center),
                                        horizontalArrangement = Arrangement.spacedBy(24.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        GlassOrBorderCircleButton(
                                            onClick = onPrevious,
                                            contentDescription = "Anterior",
                                            icon = Icons.Default.SkipPrevious,
                                            iconSize = 30.dp,
                                            buttonSize = 54.dp,
                                            iconTint = textColor,
                                            borderColor = buttonBorderColor,
                                            isGlassActive = isGlassActive,
                                            glassTint = clampedTint,
                                            isDarkTheme = isDarkTheme,
                                            materialStyle = materialStyle
                                        )

                                        GlassOrBorderCircleButton(
                                            onClick = onPlayPause,
                                            contentDescription = if (isPlaying) "Pausar" else "Reproducir",
                                            icon = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                            iconSize = 34.dp,
                                            buttonSize = 58.dp,
                                            iconTint = textColor,
                                            borderColor = buttonBorderColor,
                                            isGlassActive = isGlassActive,
                                            glassTint = clampedTint,
                                            isDarkTheme = isDarkTheme,
                                            materialStyle = materialStyle
                                        )

                                        GlassOrBorderCircleButton(
                                            onClick = onNext,
                                            contentDescription = "Siguiente",
                                            icon = Icons.Default.SkipNext,
                                            iconSize = 30.dp,
                                            buttonSize = 54.dp,
                                            iconTint = textColor,
                                            borderColor = buttonBorderColor,
                                            isGlassActive = isGlassActive,
                                            glassTint = clampedTint,
                                            isDarkTheme = isDarkTheme,
                                            materialStyle = materialStyle
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        // ESQUEMA CLÁSICO: HORIZONTAL (LANDSCAPE)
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

                                Box(
                                    modifier = Modifier.fillMaxWidth(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    GlassOrBorderCircleButton(
                                        onClick = onToggleShuffle,
                                        contentDescription = "Shuffle",
                                        icon = Icons.Default.Shuffle,
                                        iconSize = 22.dp,
                                        buttonSize = 48.dp,
                                        iconTint = if (isShuffleMode) Color(0xFF007AFF) else textColor.copy(alpha = 0.85f),
                                        borderColor = if (isShuffleMode) Color(0xFF007AFF) else buttonBorderColor,
                                        isGlassActive = isGlassActive,
                                        glassTint = clampedTint,
                                        isDarkTheme = isDarkTheme,
                                        materialStyle = materialStyle,
                                        modifier = Modifier.align(Alignment.CenterStart)
                                    )

                                    Row(
                                        modifier = Modifier.align(Alignment.Center),
                                        horizontalArrangement = Arrangement.spacedBy(32.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        GlassOrBorderCircleButton(
                                            onClick = onPrevious,
                                            contentDescription = "Anterior",
                                            icon = Icons.Default.SkipPrevious,
                                            iconSize = 30.dp,
                                            buttonSize = 54.dp,
                                            iconTint = textColor,
                                            borderColor = buttonBorderColor,
                                            isGlassActive = isGlassActive,
                                            glassTint = clampedTint,
                                            isDarkTheme = isDarkTheme,
                                            materialStyle = materialStyle
                                        )

                                        GlassOrBorderCircleButton(
                                            onClick = onPlayPause,
                                            contentDescription = if (isPlaying) "Pausar" else "Reproducir",
                                            icon = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                            iconSize = 34.dp,
                                            buttonSize = 58.dp,
                                            iconTint = textColor,
                                            borderColor = buttonBorderColor,
                                            isGlassActive = isGlassActive,
                                            glassTint = clampedTint,
                                            isDarkTheme = isDarkTheme,
                                            materialStyle = materialStyle
                                        )

                                        GlassOrBorderCircleButton(
                                            onClick = onNext,
                                            contentDescription = "Siguiente",
                                            icon = Icons.Default.SkipNext,
                                            iconSize = 30.dp,
                                            buttonSize = 54.dp,
                                            iconTint = textColor,
                                            borderColor = buttonBorderColor,
                                            isGlassActive = isGlassActive,
                                            glassTint = clampedTint,
                                            isDarkTheme = isDarkTheme,
                                            materialStyle = materialStyle
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (showLyricsDialog) {
            AlertDialog(
                onDismissRequest = { showLyricsDialog = false },
                icon = {
                    Icon(
                        imageVector = Icons.Default.FormatQuote,
                        contentDescription = null,
                        tint = activeAccent
                    )
                },
                title = {
                    Text(
                        text = if (language == AppLanguage.SPANISH) "Letras" else "Lyrics",
                        fontWeight = FontWeight.Bold
                    )
                },
                text = {
                    Text(
                        text = if (language == AppLanguage.SPANISH)
                            "Las letras en tiempo real no están disponibles para archivos de audio locales en este momento."
                        else
                            "Real-time synchronized lyrics are not available for local audio files at this time.",
                        fontSize = 14.sp
                    )
                },
                confirmButton = {
                    Button(
                        onClick = { showLyricsDialog = false },
                        colors = ButtonDefaults.buttonColors(containerColor = activeAccent)
                    ) {
                        Text(if (language == AppLanguage.SPANISH) "Aceptar" else "OK")
                    }
                }
            )
        }

        if (showQueueDialog) {
            AlertDialog(
                onDismissRequest = { showQueueDialog = false },
                icon = {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.QueueMusic,
                        contentDescription = null,
                        tint = activeAccent
                    )
                },
                title = {
                    Text(
                        text = if (language == AppLanguage.SPANISH) "A continuación" else "Playing Next",
                        fontWeight = FontWeight.Bold
                    )
                },
                text = {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 280.dp)
                    ) {
                        if (queueTracks.isNotEmpty()) {
                            LazyColumn {
                                itemsIndexed(queueTracks) { idx, track ->
                                    val isCurrent = track.id == currentTrack?.id
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                onSelectQueueTrack(idx)
                                                showQueueDialog = false
                                            }
                                            .padding(vertical = 8.dp, horizontal = 4.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = track.title,
                                                fontSize = 14.sp,
                                                fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                                                color = if (isCurrent) activeAccent else textColor,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = track.artist,
                                                fontSize = 12.sp,
                                                color = Color.Gray,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Text(
                                            text = formatDuration(track.durationMs),
                                            fontSize = 12.sp,
                                            color = Color.Gray
                                        )
                                    }
                                    HorizontalDivider(color = Color.Gray.copy(alpha = 0.2f))
                                }
                            }
                        } else {
                            Text(
                                text = if (language == AppLanguage.SPANISH) "La cola está vacía." else "Queue is empty.",
                                fontSize = 14.sp,
                                color = Color.Gray
                            )
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = { showQueueDialog = false },
                        colors = ButtonDefaults.buttonColors(containerColor = activeAccent)
                    ) {
                        Text(if (language == AppLanguage.SPANISH) "Cerrar" else "Close")
                    }
                }
            )
        }

        if (showAudioOutputDialog) {
            AlertDialog(
                onDismissRequest = { showAudioOutputDialog = false },
                icon = {
                    Icon(
                        imageVector = Icons.Default.Airplay,
                        contentDescription = null,
                        tint = activeAccent
                    )
                },
                title = {
                    Text(
                        text = if (language == AppLanguage.SPANISH) "Salida de Audio" else "Audio Output",
                        fontWeight = FontWeight.Bold
                    )
                },
                text = {
                    Text(
                        text = if (language == AppLanguage.SPANISH)
                            "Dispositivo de reproducción activo: Altavoces / Salida de Audio del Sistema (Bluetooth o Vehículo)."
                        else
                            "Active playback device: System Speakers / Audio Output (Bluetooth or Vehicle).",
                        fontSize = 14.sp
                    )
                },
                confirmButton = {
                    Button(
                        onClick = { showAudioOutputDialog = false },
                        colors = ButtonDefaults.buttonColors(containerColor = activeAccent)
                    ) {
                        Text(if (language == AppLanguage.SPANISH) "Entendido" else "Got it")
                    }
                }
            )
        }
    }
}

private fun formatDuration(ms: Long): String {
    val totalSeconds = ms / 1000
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return String.format(Locale.getDefault(), "%d:%02d", minutes, seconds)
}

private fun formatRemainingDuration(totalMs: Long, currentMs: Long): String {
    val remainingMs = (totalMs - currentMs).coerceAtLeast(0L)
    return "-${formatDuration(remainingMs)}"
}

@Preview(name = "Now Playing - Modern Light", showBackground = true, widthDp = 800, heightDp = 450)
@Composable
fun NowPlayingScreenPreviewLight() {
    IPodAutoTheme {
        NowPlayingScreen(
            currentTrack = PreviewData.sampleTracks.first(),
            totalTracksInQueue = 10,
            currentTrackIndex = 0,
            isPlaying = true,
            isShuffleMode = false,
            isDarkTheme = false,
            language = AppLanguage.SPANISH,
            batteryLevelPercent = 85,
            batteryDisplayMode = BatteryDisplayMode.ICON,
            positionMs = 65000L,
            durationMs = 210000L,
            materialStyle = AppMaterialStyle.CLASSIC,
            visualScheme = AppVisualScheme.MODERN,
            onPlayPause = {},
            onNext = {},
            onPrevious = {},
            onToggleShuffle = {},
            onSeek = {},
            onBackToCoverFlow = {}
        )
    }
}