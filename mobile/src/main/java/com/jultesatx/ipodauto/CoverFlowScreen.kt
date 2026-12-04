package com.jultesatx.ipodauto

import android.annotation.SuppressLint
import android.graphics.BitmapFactory
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PageSize
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.*
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.jultesatx.ipodauto.shared.LocalAlbum
import com.jultesatx.ipodauto.shared.LocalTrack
import com.jultesatx.ipodauto.ui.theme.IPodAutoTheme
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.abs
import kotlin.math.sign

@SuppressLint("FrequentlyChangingValue")
@Composable
fun CoverFlowScreen(
    albums: List<LocalAlbum>,
    currentTrack: LocalTrack?,
    isDarkTheme: Boolean,
    language: AppLanguage,
    batteryLevelPercent: Int,
    batteryDisplayMode: BatteryDisplayMode,
    hasPermission: Boolean,
    materialStyle: AppMaterialStyle = AppMaterialStyle.CLASSIC,
    visualScheme: AppVisualScheme = AppVisualScheme.CLASSIC,
    glassTint: Float = 0.25f,
    onRequestPermission: () -> Unit,
    onPlayAlbum: (album: LocalAlbum, initialTrackIndex: Int) -> Unit,
    onOpenNowPlaying: () -> Unit,
    onBackToMenu: () -> Unit,
) {
    var flippedAlbumId by remember { mutableStateOf<Long?>(null) }
    val coroutineScope = rememberCoroutineScope()

    val activeAccent = if (visualScheme == AppVisualScheme.MODERN) AppleMusicAccent else Color(0xFF007AFF)

    val bgColor = if (isDarkTheme) Color(0xFF000000) else Color(0xFFF2F4F7)
    val textColor = if (isDarkTheme) Color.White else Color(0xFF111111)
    val subTextColor = if (isDarkTheme) Color(0xFFAAAAAA) else Color(0xFF555555)

    val headerGradient = if (isDarkTheme) {
        listOf(Color(0xFF3A3D42), Color(0xFF1F2124))
    } else {
        listOf(Color(0xFFE6EBF0), Color(0xFFBCC6D0))
    }
    val headerBorder = if (isDarkTheme) Color(0xFF4A4D52) else Color(0xFF99A5B3)

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = bgColor,
    ) {
        if (!hasPermission) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = if (language == AppLanguage.SPANISH)
                        "Se requiere permiso de almacenamiento/audio para reproducir tu música local."
                    else
                        "Audio permission is required to access your local music.",
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center,
                    color = textColor
                )
                Spacer(modifier = Modifier.height(16.dp))
                Button(onClick = onRequestPermission) {
                    Text(if (language == AppLanguage.SPANISH) "Conceder Permiso" else "Grant Permission")
                }
            }
            return@Surface
        }

        if (albums.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (language == AppLanguage.SPANISH) "No se encontraron canciones." else "No songs found.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = textColor
                )
            }
            return@Surface
        }

        val initialPage = remember(albums.size) {
            if (albums.size >= 5) 4 else (albums.size / 2)
        }
        val pagerState = rememberPagerState(initialPage = initialPage) { albums.size }
        val density = LocalDensity.current

        LaunchedEffect(pagerState.currentPage) {
            if (flippedAlbumId != null &&
                albums.getOrNull(pagerState.currentPage)?.id != flippedAlbumId
            ) {
                flippedAlbumId = null
            }
        }

        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Status / Header Bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .then(
                        if (materialStyle == AppMaterialStyle.LIQUID_GLASS) {
                            Modifier.liquidGlass(tintAmount = glassTint, isDarkTheme = isDarkTheme, materialStyle = materialStyle)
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
                    text = "Kover Flow",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = if (visualScheme == AppVisualScheme.MODERN) activeAccent else (if (isDarkTheme) Color.White else Color(0xFF222222))
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Start
                ) {
                    TextButton(
                        onClick = onBackToMenu,
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Menu",
                            tint = if (visualScheme == AppVisualScheme.MODERN) activeAccent else (if (isDarkTheme) Color.White else Color(0xFF333333)),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Menu",
                            color = if (visualScheme == AppVisualScheme.MODERN) activeAccent else (if (isDarkTheme) Color.White else Color(0xFF333333)),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.End
                ) {
                    if (currentTrack != null) {
                        TextButton(
                            onClick = onOpenNowPlaying,
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = "Now Playing",
                                tint = activeAccent,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (language == AppLanguage.SPANISH) "Reproduciendo" else "Now Playing",
                                fontSize = 13.sp,
                                color = activeAccent,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                    }

                    HorizontalBatteryIcon(
                        batteryLevelPercent = batteryLevelPercent,
                        displayMode = batteryDisplayMode,
                        isDarkTheme = isDarkTheme
                    )
                }
            }

            // Kover Flow 3D Stacking Multi-Cover Area (Wide-screen friendly stack)
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                val cardSize = ((maxHeight * 0.72f).coerceIn(230.dp, 350.dp))
                    .coerceAtMost(maxWidth * 0.38f)
                val expandedWidth = (maxWidth * 0.58f).coerceIn(cardSize, 540.dp)
                val expandedHeight = (maxHeight * 0.88f).coerceIn(cardSize, 450.dp)

                val cardSizePx = with(density) { cardSize.toPx() }
                val reflectionHeight = cardSize * 0.36f
                // Desplazamiento vertical hacia abajo casi a la altura del título inferior
                val verticalDropPx = with(density) { (maxHeight * 0.12f).coerceAtLeast(24.dp).toPx() }

                val centerStepPx = cardSizePx * 0.54f
                val sideStepPx = cardSizePx * 0.16f

                val horizontalPadding = ((maxWidth - cardSize) / 2).coerceAtLeast(0.dp)

                HorizontalPager(
                    state = pagerState,
                    beyondViewportPageCount = 6,
                    pageSize = PageSize.Fixed(cardSize),
                    contentPadding = PaddingValues(horizontal = horizontalPadding),
                    modifier = Modifier.fillMaxSize()
                ) { page ->
                    val album = albums[page]
                    val isFlipped = flippedAlbumId == album.id

                    val albumBitmap = remember(album.artworkBytes) {
                        album.artworkBytes?.let { bytes ->
                            try {
                                BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
                            } catch (_: Exception) {
                                null
                            }
                        }
                    }

                    val currentPos = pagerState.currentPage + pagerState.currentPageOffsetFraction
                    val offset = page - currentPos
                    val absOffset = abs(offset)
                    val signOffset = sign(offset)

                    if (absOffset > 5.5f) {
                        Box(modifier = Modifier.size(cardSize))
                        return@HorizontalPager
                    }

                    // Entrada/salida suave de carátulas acompañantes para que no aparezcan de golpe
                    val sideEdgeAlpha = if (isFlipped || absOffset <= 2.2f) {
                        1f
                    } else {
                        (1f - ((absOffset - 2.2f) / 3.3f)).coerceIn(0f, 1f)
                    }

                    val targetXPx = if (absOffset == 0f) {
                        0f
                    } else if (absOffset <= 1f) {
                        signOffset * (absOffset * centerStepPx)
                    } else {
                        signOffset * (centerStepPx + (absOffset - 1f) * sideStepPx)
                    }

                    val pagerDefaultXPx = offset * cardSizePx
                    val translationXPx = targetXPx - pagerDefaultXPx

                    val zIndexVal = if (isFlipped) 150f else (100f - absOffset * 10f)
                    val rotationYAngle = if (isFlipped) 0f else (-58f * signOffset * absOffset.coerceIn(0f, 1f))
                    val scaleVal = if (isFlipped) {
                        1f
                    } else {
                        (1f - 0.13f * absOffset.coerceIn(0f, 1f) - 0.02f * (absOffset - 1f).coerceAtLeast(0f))
                            .coerceAtLeast(0.55f)
                    }

                    val darkOverlayAlpha = if (absOffset <= 1f) {
                        0f
                    } else {
                        ((absOffset - 1f) * 0.03f).coerceIn(0f, 0.10f)
                    }

                    val flipRotationY by animateFloatAsState(
                        targetValue = if (isFlipped) 180f else 0f,
                        animationSpec = tween(durationMillis = 480),
                        label = "albumFlipRotation"
                    )

                    val animatedWidth by animateDpAsState(
                        targetValue = if (isFlipped) expandedWidth else cardSize,
                        animationSpec = tween(durationMillis = 480),
                        label = "cardExpandWidth"
                    )

                    val animatedHeight by animateDpAsState(
                        targetValue = if (isFlipped) expandedHeight else cardSize,
                        animationSpec = tween(durationMillis = 480),
                        label = "cardExpandHeight"
                    )

                    val isCenter = absOffset < 0.5f

                    Column(
                        modifier = Modifier
                            .zIndex(zIndexVal)
                            .graphicsLayer {
                                translationX = translationXPx
                                translationY = verticalDropPx
                                scaleX = scaleVal
                                scaleY = scaleVal
                                rotationY = rotationYAngle
                                alpha = sideEdgeAlpha
                                cameraDistance = 14f * density.density
                            }
                            .fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        // 3D Flippable & Expanding Card
                        Box(
                            modifier = Modifier
                                .size(width = animatedWidth, height = animatedHeight)
                                .graphicsLayer {
                                    this.rotationY = flipRotationY
                                    cameraDistance = 14f * density.density
                                }
                                .pointerInput(album, isCenter, isFlipped) {
                                    detectTapGestures(
                                        onTap = {
                                            if (!isCenter) {
                                                flippedAlbumId = null
                                                coroutineScope.launch {
                                                    pagerState.animateScrollToPage(page)
                                                }
                                            } else if (!isFlipped) {
                                                flippedAlbumId = album.id
                                            }
                                        },
                                        onLongPress = {
                                            if (isCenter) {
                                                flippedAlbumId = null
                                                onPlayAlbum(album, 0)
                                                onOpenNowPlaying()
                                            }
                                        }
                                    )
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            if (flipRotationY <= 90f) {
                                // Front Side: Album Cover
                                Card(
                                    modifier = Modifier.fillMaxSize(),
                                    shape = RoundedCornerShape(6.dp),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(if (isDarkTheme) Color(0xFF1E1E1E) else Color.White),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (albumBitmap != null) {
                                            Image(
                                                bitmap = albumBitmap,
                                                contentDescription = album.name,
                                                modifier = Modifier.fillMaxSize(),
                                                contentScale = ContentScale.Crop
                                            )
                                        } else {
                                            Image(
                                                painter = painterResource(id = R.drawable.default_album_cover),
                                                contentDescription = album.name,
                                                modifier = Modifier.fillMaxSize(),
                                                contentScale = ContentScale.Crop
                                            )
                                        }

                                        if (darkOverlayAlpha > 0f) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .background(Color.Black.copy(alpha = darkOverlayAlpha))
                                            )
                                        }
                                    }
                                }
                            } else {
                                // Back Side: Expanded Track List with Strong Celeste Header
                                Card(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .graphicsLayer { scaleX = -1f },
                                    shape = RoundedCornerShape(6.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (isDarkTheme) Color(0xFF141820) else Color(0xFFF7F9FC)
                                    ),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 12.dp)
                                ) {
                                    Column(
                                        modifier = Modifier.fillMaxSize()
                                    ) {
                                        // Strong Celeste Header with Album & Artist
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .background(
                                                    Brush.verticalGradient(
                                                        colors = listOf(
                                                            Color(0xFF38BDF8),
                                                            Color(0xFF0284C7)
                                                        )
                                                    )
                                                )
                                                .padding(horizontal = 12.dp, vertical = 8.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column(
                                                    modifier = Modifier.weight(1f),
                                                    horizontalAlignment = Alignment.CenterHorizontally
                                                ) {
                                                    Text(
                                                        text = album.name,
                                                        fontSize = 14.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = Color.White,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    Text(
                                                        text = album.artist,
                                                        fontSize = 12.sp,
                                                        color = Color(0xFFE0F2FE),
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                                IconButton(
                                                    onClick = { flippedAlbumId = null },
                                                    modifier = Modifier.size(24.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.Close,
                                                        contentDescription = if (language == AppLanguage.SPANISH) "Cerrar" else "Close",
                                                        tint = Color.White,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                }
                                            }
                                        }

                                        // Tracks List
                                        LazyColumn(
                                            modifier = Modifier
                                                .weight(1f)
                                                .padding(horizontal = 10.dp, vertical = 6.dp)
                                        ) {
                                            itemsIndexed(album.tracks) { index, track ->
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .clip(RoundedCornerShape(4.dp))
                                                        .clickable {
                                                            flippedAlbumId = null
                                                            onPlayAlbum(album, index)
                                                            onOpenNowPlaying()
                                                        }
                                                        .padding(horizontal = 6.dp, vertical = 7.dp),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(
                                                        text = track.title,
                                                        fontSize = 13.sp,
                                                        fontWeight = FontWeight.Medium,
                                                        color = textColor,
                                                        modifier = Modifier.weight(1f),
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    Spacer(modifier = Modifier.width(8.dp))
                                                    Text(
                                                        text = formatTrackDuration(track.durationMs),
                                                        fontSize = 12.sp,
                                                        color = subTextColor
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Isolated Crystalline Reflection synced with rotation & flip (difuminado hacia abajo)
                        val reflectionAlpha = (0.30f - 0.04f * absOffset.coerceAtLeast(0f))
                            .coerceIn(0.10f, 0.30f)
                        val flipFade = if (flipRotationY < 90f) {
                            (1f - flipRotationY / 90f).coerceIn(0f, 1f)
                        } else {
                            0f
                        }

                        if (flipFade > 0.01f) {
                            Box(
                                modifier = Modifier
                                    .size(width = cardSize, height = reflectionHeight)
                                    .clipToBounds()
                                    .graphicsLayer {
                                        scaleY = -1f
                                        rotationY = flipRotationY
                                        cameraDistance = 14f * density.density
                                        alpha = flipFade
                                        compositingStrategy = CompositingStrategy.Offscreen
                                    }
                                    .drawWithCache {
                                        val maskBrush = Brush.verticalGradient(
                                            colors = listOf(
                                                Color.Transparent,
                                                Color.Black.copy(alpha = reflectionAlpha * 0.25f),
                                                Color.Black.copy(alpha = reflectionAlpha)
                                            )
                                        )
                                        onDrawWithContent {
                                            drawContent()
                                            drawRect(
                                                brush = maskBrush,
                                                blendMode = BlendMode.DstIn
                                            )
                                        }
                                    }
                            ) {
                                if (albumBitmap != null) {
                                    Image(
                                        bitmap = albumBitmap,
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
                }
            }

            // Bottom Album Title & Artist Name
            val currentAlbum = albums.getOrNull(pagerState.currentPage)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 18.dp)
            ) {
                Text(
                    text = currentAlbum?.name ?: "",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = textColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = currentAlbum?.artist ?: "",
                    fontSize = 16.sp,
                    color = subTextColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

private fun formatTrackDuration(ms: Long): String {
    val totalSeconds = ms / 1000
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return String.format(Locale.getDefault(), "%d:%02d", minutes, seconds)
}

@Preview(name = "Kover Flow - Light", showBackground = true, widthDp = 800, heightDp = 450)
@Composable
fun CoverFlowScreenPreviewLight() {
    IPodAutoTheme {
        CoverFlowScreen(
            albums = PreviewData.sampleAlbums,
            currentTrack = PreviewData.sampleTracks.first(),
            isDarkTheme = false,
            language = AppLanguage.SPANISH,
            batteryLevelPercent = 85,
            batteryDisplayMode = BatteryDisplayMode.ICON,
            hasPermission = true,
            onRequestPermission = {},
            onPlayAlbum = { _, _ -> },
            onOpenNowPlaying = {},
            onBackToMenu = {}
        )
    }
}

@Preview(name = "Kover Flow - Dark", showBackground = true, widthDp = 800, heightDp = 450)
@Composable
fun CoverFlowScreenPreviewDark() {
    IPodAutoTheme {
        CoverFlowScreen(
            albums = PreviewData.sampleAlbums,
            currentTrack = PreviewData.sampleTracks.first(),
            isDarkTheme = true,
            language = AppLanguage.SPANISH,
            batteryLevelPercent = 85,
            batteryDisplayMode = BatteryDisplayMode.ICON,
            hasPermission = true,
            onRequestPermission = {},
            onPlayAlbum = { _, _ -> },
            onOpenNowPlaying = {},
            onBackToMenu = {}
        )
    }
}