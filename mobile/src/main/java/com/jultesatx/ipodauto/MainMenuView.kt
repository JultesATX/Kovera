package com.jultesatx.ipodauto

import android.graphics.BitmapFactory
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Album
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jultesatx.ipodauto.shared.LocalAlbum
import com.jultesatx.ipodauto.shared.LocalTrack
import com.jultesatx.ipodauto.ui.theme.IPodAutoTheme
import kotlinx.coroutines.delay
import kotlin.math.floor
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun MainMenuView(
    albums: List<LocalAlbum>,
    currentTrack: LocalTrack?,
    isPlaying: Boolean,
    isDarkTheme: Boolean,
    language: AppLanguage,
    customDeviceName: String,
    batteryLevelPercent: Int,
    batteryDisplayMode: BatteryDisplayMode,
    materialStyle: AppMaterialStyle = AppMaterialStyle.CLASSIC,
    visualScheme: AppVisualScheme = AppVisualScheme.CLASSIC,
    glassTint: Float = 0.25f,
    onNavigateToMusicMenu: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToNowPlaying: () -> Unit,
) {
    val menuItems = remember(currentTrack, language) {
        buildList {
            add((if (language == AppLanguage.SPANISH) "Música" else "Music") to onNavigateToMusicMenu)
            add((if (language == AppLanguage.SPANISH) "Ajustes" else "Settings") to onNavigateToSettings)
            if (currentTrack != null) {
                add((if (language == AppLanguage.SPANISH) "Ahora suena" else "Now Playing") to onNavigateToNowPlaying)
            }
        }
    }

    IPodSplitLayoutMenu(
        headerTitle = customDeviceName,
        headerLeftContent = null,
        menuItems = menuItems,
        albums = albums,
        currentTrack = currentTrack,
        isPlaying = isPlaying,
        isDarkTheme = isDarkTheme,
        language = language,
        batteryLevelPercent = batteryLevelPercent,
        batteryDisplayMode = batteryDisplayMode,
        materialStyle = materialStyle,
        visualScheme = visualScheme,
        glassTint = glassTint
    )
}

@Composable
fun MusicMenuView(
    albums: List<LocalAlbum>,
    currentTrack: LocalTrack?,
    isPlaying: Boolean,
    isDarkTheme: Boolean,
    language: AppLanguage,
    batteryLevelPercent: Int,
    batteryDisplayMode: BatteryDisplayMode,
    materialStyle: AppMaterialStyle = AppMaterialStyle.CLASSIC,
    visualScheme: AppVisualScheme = AppVisualScheme.CLASSIC,
    glassTint: Float = 0.25f,
    onNavigateToCoverFlow: () -> Unit,
    onNavigateToSongs: () -> Unit,
    onNavigateToBluetooth: () -> Unit,
    onShuffleAllSongs: () -> Unit,
    onNavigateToNowPlaying: () -> Unit,
    onBackToMainMenu: () -> Unit,
) {
    val menuItems = remember(currentTrack, language) {
        buildList {
            add("Kover Flow" to onNavigateToCoverFlow)
            add((if (language == AppLanguage.SPANISH) "Álbumes" else "Albums") to onNavigateToSongs)
            add("Bluetooth" to onNavigateToBluetooth)
            add((if (language == AppLanguage.SPANISH) "Modo Aleatorio" else "Shuffle Songs") to onShuffleAllSongs)
            if (currentTrack != null) {
                add((if (language == AppLanguage.SPANISH) "Ahora suena" else "Now Playing") to onNavigateToNowPlaying)
            }
        }
    }

    val headerLeftAction = @Composable {
        TextButton(
            onClick = onBackToMainMenu,
            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Menu",
                tint = if (visualScheme == AppVisualScheme.MODERN) AppleMusicAccent else (if (isDarkTheme) Color.White else Color(0xFF333333)),
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(2.dp))
            Text(
                text = "Menu",
                color = if (visualScheme == AppVisualScheme.MODERN) AppleMusicAccent else (if (isDarkTheme) Color.White else Color(0xFF333333)),
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                softWrap = false
            )
        }
    }

    IPodSplitLayoutMenu(
        headerTitle = if (language == AppLanguage.SPANISH) "Música" else "Music",
        headerLeftContent = headerLeftAction,
        menuItems = menuItems,
        albums = albums,
        currentTrack = currentTrack,
        isPlaying = isPlaying,
        isDarkTheme = isDarkTheme,
        language = language,
        batteryLevelPercent = batteryLevelPercent,
        batteryDisplayMode = batteryDisplayMode,
        materialStyle = materialStyle,
        visualScheme = visualScheme,
        glassTint = glassTint
    )
}

private fun getMenuIcon(label: String): ImageVector {
    val lower = label.lowercase()
    return when {
        lower.contains("música") || lower.contains("music") -> Icons.Default.MusicNote
        lower.contains("ajustes") || lower.contains("settings") -> Icons.Default.Settings
        lower.contains("ahora") || lower.contains("now playing") || lower.contains("reproducción") -> Icons.Default.PlayArrow
        lower.contains("kover flow") || lower.contains("cover flow") -> Icons.Default.Album
        lower.contains("álbumes") || lower.contains("albums") -> Icons.Default.LibraryMusic
        lower.contains("bluetooth") -> Icons.Default.Bluetooth
        lower.contains("aleatorio") || lower.contains("shuffle") -> Icons.Default.Shuffle
        else -> Icons.Default.MusicNote
    }
}

@Composable
private fun IPodSplitLayoutMenu(
    headerTitle: String,
    headerLeftContent: (@Composable () -> Unit)?,
    menuItems: List<Pair<String, () -> Unit>>,
    albums: List<LocalAlbum>,
    currentTrack: LocalTrack?,
    isPlaying: Boolean,
    isDarkTheme: Boolean,
    language: AppLanguage,
    batteryLevelPercent: Int,
    batteryDisplayMode: BatteryDisplayMode,
    materialStyle: AppMaterialStyle,
    visualScheme: AppVisualScheme,
    glassTint: Float = 0.25f,
) {
    var selectedMenuItemIndex by remember { mutableIntStateOf(0) }
    var activePreviewIndex by remember { mutableIntStateOf(0) }

    LaunchedEffect(albums) {
        if (albums.size > 1) {
            while (true) {
                delay(5000.milliseconds)
                activePreviewIndex = (activePreviewIndex + 1) % albums.size
            }
        }
    }

    val currentPreviewAlbum = albums.getOrNull(activePreviewIndex)
    val selectedItemLabel = menuItems.getOrNull(selectedMenuItemIndex)?.first ?: ""
    val previewArtBytes = remember(selectedMenuItemIndex, activePreviewIndex, currentTrack, albums) {
        if (selectedItemLabel.contains("reproducción", ignoreCase = true) ||
            selectedItemLabel.contains("Ahora suena", ignoreCase = true) ||
            selectedItemLabel.contains("Now Playing", ignoreCase = true)
        ) {
            currentTrack?.artworkBytes ?: currentPreviewAlbum?.artworkBytes ?: albums.firstOrNull()?.artworkBytes
        } else {
            currentPreviewAlbum?.artworkBytes ?: currentTrack?.artworkBytes ?: albums.firstOrNull()?.artworkBytes
        }
    }

    val previewSlideKey = remember(activePreviewIndex, selectedMenuItemIndex, previewArtBytes) {
        "${activePreviewIndex}_${selectedMenuItemIndex}_${previewArtBytes?.size ?: 0}"
    }

    val infiniteTransition = rememberInfiniteTransition(label = "ipodClassicMotion")
    val motionScale by infiniteTransition.animateFloat(
        initialValue = 1.02f,
        targetValue = 1.11f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 7000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "motionScale"
    )
    val motionPanFraction by infiniteTransition.animateFloat(
        initialValue = -0.03f,
        targetValue = 0.03f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 6500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "motionPanFraction"
    )
    val motionVerticalFraction by infiniteTransition.animateFloat(
        initialValue = -0.015f,
        targetValue = 0.015f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 8000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "motionVerticalFraction"
    )

    var continuousSteps by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(albums.size) {
        var lastFrameTimeNanos = 0L
        val stepsPerSecond = 0.20f
        while (true) {
            withFrameNanos { frameTimeNanos ->
                if (lastFrameTimeNanos != 0L && albums.size > 1) {
                    val deltaSeconds = (frameTimeNanos - lastFrameTimeNanos) / 1_000_000_000f
                    continuousSteps += deltaSeconds.coerceAtMost(0.1f) * stepsPerSecond
                }
                lastFrameTimeNanos = frameTimeNanos
            }
        }
    }

    val shuffledAlbums = remember(albums) {
        if (albums.size <= 1) albums else albums.shuffled()
    }

    val headerGradient = if (isDarkTheme) {
        listOf(Color(0xFF3A3D42), Color(0xFF1F2124))
    } else {
        listOf(Color(0xFFE6EBF0), Color(0xFFBCC6D0))
    }
    val headerBorder = if (isDarkTheme) Color(0xFF4A4D52) else Color(0xFF99A5B3)
    val density = LocalDensity.current
    val screenWidthDp = LocalConfiguration.current.screenWidthDp.dp

    val activeAccent = if (visualScheme == AppVisualScheme.MODERN) AppleMusicAccent else Color(0xFF007AFF)
    val isGlassActive = materialStyle == AppMaterialStyle.LIQUID_GLASS
    val clampedTint = glassTint.coerceIn(0f, 1f)

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = if (isDarkTheme) Color(0xFF000000) else Color(0xFFF2F4F7),
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isPortrait = maxHeight > maxWidth

            if (isPortrait) {
                Column(modifier = Modifier.fillMaxSize()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp)
                            .then(
                                if (isGlassActive) {
                                    Modifier.liquidGlass(tintAmount = clampedTint, isDarkTheme = isDarkTheme, materialStyle = materialStyle)
                                } else {
                                    Modifier
                                        .background(Brush.verticalGradient(colors = headerGradient))
                                        .border(0.5.dp, headerBorder)
                                }
                            )
                            .padding(horizontal = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Start
                        ) {
                            if (headerLeftContent != null) {
                                headerLeftContent()
                            } else {
                                Text(
                                    text = headerTitle,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = if (isDarkTheme) Color.White else Color(0xFF222222),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        if (headerLeftContent != null) {
                            Text(
                                text = headerTitle,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = if (isDarkTheme) Color.White else Color(0xFF222222),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.End
                        ) {
                            if (isPlaying) {
                                Icon(
                                    imageVector = Icons.Default.PlayArrow,
                                    contentDescription = null,
                                    tint = activeAccent,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                            }
                            HorizontalBatteryIcon(
                                batteryLevelPercent = batteryLevelPercent,
                                displayMode = batteryDisplayMode,
                                isDarkTheme = isDarkTheme
                            )
                        }
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .background(if (isDarkTheme) Color(0xFF181818) else Color.White)
                            .verticalScroll(rememberScrollState())
                    ) {
                        menuItems.forEachIndexed { index, (label, action) ->
                            val isSelected = selectedMenuItemIndex == index

                            val itemModifier = if (visualScheme == AppVisualScheme.MODERN) {
                                Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 4.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isSelected) activeAccent else Color.Transparent)
                                    .clickable {
                                        selectedMenuItemIndex = index
                                        action()
                                    }
                                    .padding(horizontal = 14.dp, vertical = 12.dp)
                            } else {
                                val itemBg = if (isSelected) {
                                    Brush.verticalGradient(
                                        colors = listOf(Color(0xFF38B2FF), Color(0xFF007AFF))
                                    )
                                } else {
                                    SolidColor(Color.Transparent)
                                }
                                Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .background(itemBg)
                                    .clickable {
                                        selectedMenuItemIndex = index
                                        action()
                                    }
                                    .padding(horizontal = 16.dp)
                            }

                            Row(
                                modifier = itemModifier,
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    if (visualScheme == AppVisualScheme.MODERN) {
                                        Icon(
                                            imageVector = getMenuIcon(label),
                                            contentDescription = null,
                                            tint = if (isSelected) Color.White else (if (isDarkTheme) Color.White.copy(alpha = 0.8f) else Color(0xFF555555)),
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(modifier = Modifier.width(12.dp))
                                    }
                                    Text(
                                        text = label,
                                        fontSize = 17.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                                        color = if (isSelected) Color.White else (if (isDarkTheme) Color.White else Color(0xFF111111))
                                    )
                                }
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                    contentDescription = null,
                                    tint = if (isSelected) Color.White else Color(0xFF888888),
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            if (visualScheme != AppVisualScheme.MODERN) {
                                HorizontalDivider(
                                    color = if (isDarkTheme) Color(0xFF2C2C2E) else Color(0xFFE0E0E0),
                                    thickness = 0.6.dp
                                )
                            }
                        }
                    }

                    val stripHeight = (screenWidthDp / 3f).coerceIn(115.dp, 180.dp)
                    BoxWithConstraints(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(stripHeight)
                            .background(if (isDarkTheme) Color(0xFF0A0A0A) else Color(0xFFD8DCE2))
                            .border(0.5.dp, headerBorder)
                            .clipToBounds()
                    ) {
                        val tileWidth = maxWidth / 3f
                        val tileWidthPx = with(density) { tileWidth.toPx() }
                        val simultaneousCount = 6

                        val wholeSteps = floor(continuousSteps).toInt()
                        val fractionalStep = continuousSteps - wholeSteps

                        val visibleTiles = remember(shuffledAlbums, wholeSteps) {
                            if (shuffledAlbums.isEmpty()) emptyList()
                            else List(simultaneousCount) { i ->
                                val idx = ((wholeSteps + i) % shuffledAlbums.size + shuffledAlbums.size) % shuffledAlbums.size
                                shuffledAlbums[idx]
                            }
                        }

                        if (visibleTiles.isNotEmpty()) {
                            Row(
                                modifier = Modifier
                                    .requiredWidth(tileWidth * simultaneousCount)
                                    .fillMaxHeight()
                                    .align(Alignment.CenterStart)
                                    .graphicsLayer {
                                        translationX = -fractionalStep * tileWidthPx
                                    }
                            ) {
                                visibleTiles.forEach { albumItem ->
                                    val artBitmap = remember(albumItem.artworkBytes) {
                                        albumItem.artworkBytes?.let {
                                            try {
                                                BitmapFactory.decodeByteArray(it, 0, it.size)?.asImageBitmap()
                                            } catch (_: Exception) {
                                                null
                                            }
                                        }
                                    }

                                    Box(
                                        modifier = Modifier
                                            .width(tileWidth)
                                            .fillMaxHeight()
                                    ) {
                                        if (artBitmap != null) {
                                            Image(
                                                bitmap = artBitmap,
                                                contentDescription = albumItem.name,
                                                modifier = Modifier.fillMaxSize(),
                                                contentScale = ContentScale.Crop
                                            )
                                        } else {
                                            Image(
                                                painter = painterResource(id = R.drawable.default_album_cover),
                                                contentDescription = albumItem.name,
                                                modifier = Modifier.fillMaxSize(),
                                                contentScale = ContentScale.Crop
                                            )
                                        }
                                    }
                                }
                            }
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
            } else {
                Row(modifier = Modifier.fillMaxSize()) {
                    Column(
                        modifier = Modifier
                            .weight(0.45f)
                            .fillMaxHeight()
                            .background(if (isDarkTheme) Color(0xFF181818) else Color.White)
                            .border(0.5.dp, Color(0xFFB0B0B0))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(44.dp)
                                .then(
                                    if (isGlassActive) {
                                        Modifier.liquidGlass(tintAmount = clampedTint, isDarkTheme = isDarkTheme, materialStyle = materialStyle)
                                    } else {
                                        Modifier
                                            .background(Brush.verticalGradient(colors = headerGradient))
                                            .border(0.5.dp, headerBorder)
                                    }
                                )
                                .padding(horizontal = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            if (headerLeftContent != null) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Start
                                ) {
                                    headerLeftContent()
                                }
                            } else {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Start
                                ) {
                                    Text(
                                        text = headerTitle,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        color = if (isDarkTheme) Color.White else Color(0xFF222222),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            if (headerLeftContent != null) {
                                Text(
                                    text = headerTitle,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = if (isDarkTheme) Color.White else Color(0xFF222222),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.End
                            ) {
                                if (isPlaying) {
                                    Icon(
                                        imageVector = Icons.Default.PlayArrow,
                                        contentDescription = null,
                                        tint = activeAccent,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                }
                                HorizontalBatteryIcon(
                                    batteryLevelPercent = batteryLevelPercent,
                                    displayMode = batteryDisplayMode,
                                    isDarkTheme = isDarkTheme
                                )
                            }
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .padding(vertical = if (visualScheme == AppVisualScheme.MODERN) 6.dp else 0.dp)
                        ) {
                            menuItems.forEachIndexed { index, (label, action) ->
                                val isSelected = selectedMenuItemIndex == index

                                val itemModifier = if (visualScheme == AppVisualScheme.MODERN) {
                                    Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp, vertical = 3.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (isSelected) activeAccent else Color.Transparent)
                                        .clickable {
                                            selectedMenuItemIndex = index
                                            action()
                                        }
                                        .padding(horizontal = 12.dp, vertical = 10.dp)
                                } else {
                                    val itemBg = if (isSelected) {
                                        Brush.verticalGradient(
                                            colors = listOf(Color(0xFF38B2FF), Color(0xFF007AFF))
                                        )
                                    } else {
                                        SolidColor(Color.Transparent)
                                    }
                                    Modifier
                                        .fillMaxWidth()
                                        .height(46.dp)
                                        .background(itemBg)
                                        .clickable {
                                            selectedMenuItemIndex = index
                                            action()
                                        }
                                        .padding(horizontal = 14.dp)
                                }

                                Row(
                                    modifier = itemModifier,
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        if (visualScheme == AppVisualScheme.MODERN) {
                                            Icon(
                                                imageVector = getMenuIcon(label),
                                                contentDescription = null,
                                                tint = if (isSelected) Color.White else (if (isDarkTheme) Color.White.copy(alpha = 0.8f) else Color(0xFF555555)),
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(10.dp))
                                        }
                                        Text(
                                            text = label,
                                            fontSize = 16.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                                            color = if (isSelected) Color.White else (if (isDarkTheme) Color.White else Color(0xFF111111))
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                        contentDescription = null,
                                        tint = if (isSelected) Color.White else Color(0xFF888888),
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                if (visualScheme != AppVisualScheme.MODERN) {
                                    HorizontalDivider(color = Color(0xFFE0E0E0), thickness = 0.5.dp)
                                }
                            }
                        }
                    }

                    BoxWithConstraints(
                        modifier = Modifier
                            .weight(0.55f)
                            .fillMaxHeight()
                            .clipToBounds()
                            .background(if (isDarkTheme) Color(0xFF050505) else Color(0xFFDCDFE3)),
                        contentAlignment = Alignment.Center
                    ) {
                        val panelWidthPx = with(density) { maxWidth.toPx() }
                        val panelHeightPx = with(density) { maxHeight.toPx() }

                        if (visualScheme == AppVisualScheme.MODERN) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(14.dp)
                            ) {
                                Text(
                                    text = if (language == AppLanguage.SPANISH) "Añadidos recientemente" else "Recently Added",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isDarkTheme) Color.White else Color(0xFF111111),
                                    modifier = Modifier.padding(bottom = 10.dp)
                                )

                                if (albums.isNotEmpty()) {
                                    LazyVerticalGrid(
                                        columns = GridCells.Fixed(2),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp),
                                        modifier = Modifier.fillMaxSize()
                                    ) {
                                        items(albums.take(6)) { album ->
                                            val bitmap = remember(album.artworkBytes) {
                                                album.artworkBytes?.let {
                                                    try {
                                                        BitmapFactory.decodeByteArray(it, 0, it.size)?.asImageBitmap()
                                                    } catch (_: Exception) {
                                                        null
                                                    }
                                                }
                                            }

                                            val topArtShape = if (isGlassActive) {
                                                RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp, bottomStart = 0.dp, bottomEnd = 0.dp)
                                            } else {
                                                RoundedCornerShape(8.dp)
                                            }
                                            val bottomLabelShape = RoundedCornerShape(
                                                topStart = 0.dp,
                                                topEnd = 0.dp,
                                                bottomStart = 8.dp,
                                                bottomEnd = 8.dp
                                            )

                                            Card(
                                                shape = RoundedCornerShape(10.dp),
                                                colors = CardDefaults.cardColors(
                                                    containerColor = if (isGlassActive) {
                                                        Color.Transparent
                                                    } else if (isDarkTheme) {
                                                        Color(0xFF1C1C1E)
                                                    } else {
                                                        Color.White
                                                    }
                                                ),
                                                elevation = CardDefaults.cardElevation(
                                                    defaultElevation = if (isGlassActive) 0.dp else 2.dp
                                                )
                                            ) {
                                                Column(modifier = Modifier.padding(6.dp)) {
                                                    Box(
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .aspectRatio(1f)
                                                            .clip(topArtShape)
                                                            .background(if (isDarkTheme) Color(0xFF222222) else Color(0xFFEEEEEE)),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        if (bitmap != null) {
                                                            Image(
                                                                bitmap = bitmap,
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
                                                    }

                                                    if (!isGlassActive) {
                                                        Spacer(modifier = Modifier.height(4.dp))
                                                    }

                                                    Column(
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .then(
                                                                if (isGlassActive) {
                                                                    Modifier
                                                                        .clip(bottomLabelShape)
                                                                        .liquidGlass(
                                                                            tintAmount = clampedTint,
                                                                            shape = bottomLabelShape,
                                                                            isDarkTheme = isDarkTheme,
                                                                            materialStyle = materialStyle
                                                                        )
                                                                        .padding(horizontal = 6.dp, vertical = 5.dp)
                                                                } else {
                                                                    Modifier
                                                                }
                                                            )
                                                    ) {
                                                        Text(
                                                            text = album.name,
                                                            fontSize = 12.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = if (isDarkTheme) Color.White else Color(0xFF111111),
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                        Text(
                                                            text = album.artist,
                                                            fontSize = 10.sp,
                                                            color = Color.Gray,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                } else {
                                    Box(
                                        modifier = Modifier.fillMaxSize(),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = if (language == AppLanguage.SPANISH) "No hay música" else "No music found",
                                            color = Color.Gray,
                                            fontSize = 14.sp
                                        )
                                    }
                                }
                            }
                        } else {
                            AnimatedContent(
                                targetState = previewSlideKey,
                                transitionSpec = {
                                    (fadeIn(animationSpec = tween(420)) + scaleIn(initialScale = 1.03f, animationSpec = tween(420)))
                                        .togetherWith(fadeOut(animationSpec = tween(420)) + scaleOut(targetScale = 0.99f, animationSpec = tween(420)))
                                },
                                label = "coverSlideFade",
                                modifier = Modifier.fillMaxSize()
                            ) { _ ->
                                val bitmap = remember(previewArtBytes) {
                                    previewArtBytes?.let {
                                        try {
                                            BitmapFactory.decodeByteArray(it, 0, it.size)
                                        } catch (_: Exception) {
                                            null
                                        }
                                    }
                                }

                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .graphicsLayer {
                                            scaleX = motionScale
                                            scaleY = motionScale
                                            translationX = panelWidthPx * motionPanFraction
                                            translationY = panelHeightPx * motionVerticalFraction
                                        },
                                    contentAlignment = Alignment.Center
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
                    }
                }
            }
        }
    }
}

@Preview(name = "Main Menu - Landscape", showBackground = true, widthDp = 800, heightDp = 450)
@Composable
fun MainMenuViewPreviewLight() {
    IPodAutoTheme {
        MainMenuView(
            albums = PreviewData.sampleAlbums,
            currentTrack = PreviewData.sampleTracks.first(),
            isPlaying = true,
            isDarkTheme = false,
            language = AppLanguage.SPANISH,
            customDeviceName = "Pod",
            batteryLevelPercent = 85,
            batteryDisplayMode = BatteryDisplayMode.ICON,
            materialStyle = AppMaterialStyle.CLASSIC,
            visualScheme = AppVisualScheme.CLASSIC,
            onNavigateToMusicMenu = {},
            onNavigateToSettings = {},
            onNavigateToNowPlaying = {},
        )
    }
}

@Preview(name = "Music Menu - Portrait Nano 5G", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
fun MusicMenuViewPreviewPortrait() {
    IPodAutoTheme {
        MusicMenuView(
            albums = PreviewData.sampleAlbums,
            currentTrack = PreviewData.sampleTracks.first(),
            isPlaying = true,
            isDarkTheme = false,
            language = AppLanguage.SPANISH,
            batteryLevelPercent = 85,
            batteryDisplayMode = BatteryDisplayMode.ICON,
            materialStyle = AppMaterialStyle.CLASSIC,
            visualScheme = AppVisualScheme.CLASSIC,
            onNavigateToCoverFlow = {},
            onNavigateToSongs = {},
            onNavigateToBluetooth = {},
            onShuffleAllSongs = {},
            onNavigateToNowPlaying = {},
            onBackToMainMenu = {},
        )
    }
}