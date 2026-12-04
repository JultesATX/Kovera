package com.jultesatx.ipodauto

import android.Manifest
import android.content.ComponentName
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.BatteryManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.ListenableFuture
import com.google.common.util.concurrent.MoreExecutors
import com.jultesatx.ipodauto.shared.LocalAlbum
import com.jultesatx.ipodauto.shared.LocalMusicRepository
import com.jultesatx.ipodauto.shared.LocalTrack
import com.jultesatx.ipodauto.shared.PlaybackService
import com.jultesatx.ipodauto.ui.theme.IPodAutoTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.util.Locale
import kotlin.time.Duration.Companion.milliseconds

enum class AppLanguage {
    SPANISH,
    ENGLISH
}

enum class IPodScreen {
    MAIN_MENU,
    MUSIC_MENU,
    COVER_FLOW,
    SONGS_LIST,
    BLUETOOTH,
    NOW_PLAYING,
    SETTINGS
}

class MainActivity : ComponentActivity() {

    private val audioPermission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        Manifest.permission.READ_MEDIA_AUDIO
    } else {
        Manifest.permission.READ_EXTERNAL_STORAGE
    }

    private var mediaControllerFuture: ListenableFuture<MediaController>? = null
    private var mediaController: MediaController? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Hide Android system status and navigation bars for immersive fullscreen
        val windowInsetsController = WindowCompat.getInsetsController(window, window.decorView)
        windowInsetsController.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        windowInsetsController.hide(WindowInsetsCompat.Type.systemBars())

        setContent {
            IPodAutoTheme {
                val appContext = applicationContext
                val systemDefaultLang = if (Locale.getDefault().language == "es") AppLanguage.SPANISH else AppLanguage.ENGLISH
                var language by rememberSaveable { mutableStateOf(systemDefaultLang) }
                var isDarkTheme by rememberSaveable { mutableStateOf(false) }
                var customDeviceName by rememberSaveable { mutableStateOf("iPod") }
                var batteryDisplayMode by rememberSaveable { mutableStateOf(BatteryDisplayMode.ICON) }
                var selectedIconStyle by rememberSaveable { mutableStateOf(AppIconStyle.MODERN) }
                var materialStyle by remember { mutableStateOf(PreferencesManager.getMaterialStyle(appContext)) }
                var visualScheme by remember { mutableStateOf(PreferencesManager.getVisualScheme(appContext)) }
                var glassTint by remember { mutableStateOf(PreferencesManager.getGlassTint(appContext)) }

                val screenHistorySaver = listSaver<SnapshotStateList<IPodScreen>, String>(
                    save = { list -> list.toList().map { it.name } },
                    restore = { saved ->
                        val restored = saved.mapNotNull { name ->
                            runCatching { IPodScreen.valueOf(name) }.getOrNull()
                        }
                        if (restored.isEmpty()) {
                            mutableStateListOf(IPodScreen.MAIN_MENU)
                        } else {
                            restored.toMutableStateList()
                        }
                    }
                )
                val screenHistory = rememberSaveable(saver = screenHistorySaver) {
                    mutableStateListOf(IPodScreen.MAIN_MENU)
                }
                val currentScreen = screenHistory.lastOrNull() ?: IPodScreen.MAIN_MENU

                fun navigateTo(screen: IPodScreen) {
                    if (screenHistory.lastOrNull() != screen) {
                        screenHistory.add(screen)
                    }
                }

                fun navigateBack() {
                    if (screenHistory.size > 1) {
                        screenHistory.removeAt(screenHistory.lastIndex)
                    } else {
                        screenHistory.clear()
                        screenHistory.add(IPodScreen.MAIN_MENU)
                    }
                }

                val batteryLevelPercent = remember { getBatteryPercentage() }

                BackHandler(enabled = screenHistory.size > 1) {
                    navigateBack()
                }

                var hasPermission by remember {
                    mutableStateOf(
                        value = ContextCompat.checkSelfPermission(this, audioPermission) == PackageManager.PERMISSION_GRANTED,
                    )
                }

                val permissionLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.RequestPermission(),
                ) { granted: Boolean ->
                    hasPermission = granted
                }

                var tracks by remember { mutableStateOf<List<LocalTrack>>(emptyList()) }
                var albums by remember { mutableStateOf<List<LocalAlbum>>(emptyList()) }
                var currentQueueTracks by remember { mutableStateOf<List<LocalTrack>>(emptyList()) }
                var currentTrack by remember { mutableStateOf<LocalTrack?>(null) }
                var isPlaying by remember { mutableStateOf(value = false) }
                var isShuffleMode by remember { mutableStateOf(value = false) }
                var positionMs by remember { mutableLongStateOf(0L) }
                var durationMs by remember { mutableLongStateOf(0L) }

                // Load tracks when permission is granted
                LaunchedEffect(hasPermission) {
                    if (hasPermission) {
                        withContext(Dispatchers.IO) {
                            val repository = LocalMusicRepository(applicationContext)
                            val loadedTracks = repository.loadTracks()
                            val loadedAlbums = repository.groupByAlbum(loadedTracks)
                            withContext(Dispatchers.Main) {
                                tracks = loadedTracks
                                albums = loadedAlbums
                            }
                        }
                    }
                }

                // Re-sync currentTrack once tracks are loaded if a session is already active
                LaunchedEffect(tracks) {
                    if (tracks.isNotEmpty() && currentTrack == null) {
                        val activeId = mediaController?.currentMediaItem?.mediaId
                            ?.takeIf { it.startsWith("track_") }
                            ?.removePrefix("track_")
                            ?.toLongOrNull()
                        if (activeId != null) {
                            currentTrack = tracks.find { it.id == activeId }
                        }
                    }
                }

                // Connect to PlaybackService via MediaController
                DisposableEffect(Unit) {
                    val sessionToken = SessionToken(
                        applicationContext,
                        ComponentName(applicationContext, PlaybackService::class.java),
                    )
                    val controllerFuture = MediaController.Builder(applicationContext, sessionToken).buildAsync()
                    mediaControllerFuture = controllerFuture

                    val listener = object : Player.Listener {
                        override fun onIsPlayingChanged(playing: Boolean) {
                            isPlaying = playing
                        }

                        override fun onShuffleModeEnabledChanged(shuffleModeEnabled: Boolean) {
                            isShuffleMode = shuffleModeEnabled
                        }

                        override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                            val mediaId = mediaItem?.mediaId
                            if (mediaId?.startsWith("track_") == true) {
                                val trackId = mediaId.removePrefix("track_").toLongOrNull()
                                currentTrack = tracks.find { track -> track.id == trackId }
                            }
                        }
                    }

                    controllerFuture.addListener(
                        {
                            try {
                                val controller = controllerFuture.get()
                                mediaController = controller
                                controller.addListener(listener)
                                isPlaying = controller.isPlaying
                                isShuffleMode = controller.shuffleModeEnabled
                                durationMs = controller.duration.coerceAtLeast(0L)
                                positionMs = controller.currentPosition.coerceAtLeast(0L)
                                val currentItem = controller.currentMediaItem
                                val mediaId = currentItem?.mediaId
                                if (mediaId?.startsWith("track_") == true) {
                                    val trackId = mediaId.removePrefix("track_").toLongOrNull()
                                    currentTrack = tracks.find { track -> track.id == trackId }
                                }
                            } catch (_: Exception) {}
                        },
                        MoreExecutors.directExecutor()
                    )

                    onDispose {
                        mediaController?.removeListener(listener)
                        MediaController.releaseFuture(controllerFuture)
                        mediaController = null
                    }
                }

                // Position ticker
                LaunchedEffect(isPlaying) {
                    while (isPlaying) {
                        mediaController?.let {
                            positionMs = it.currentPosition.coerceAtLeast(0L)
                            durationMs = it.duration.coerceAtLeast(0L)
                        }
                        delay(500.milliseconds)
                    }
                }

                val playTrackList: (List<LocalTrack>, Int) -> Unit = { listToPlay, startIndex ->
                    val targetTrack = listToPlay.getOrNull(startIndex)
                    currentQueueTracks = listToPlay
                    if (targetTrack != null) {
                        currentTrack = targetTrack
                    }
                    mediaController?.let { controller ->
                        val mediaItems = listToPlay.map { track ->
                            MediaItem.Builder()
                                .setMediaId("track_${track.id}")
                                .setUri(track.contentUri)
                                .setMediaMetadata(
                                    MediaMetadata.Builder()
                                        .setTitle(track.title)
                                        .setArtist(track.artist)
                                        .setAlbumTitle(track.album)
                                        .build()
                                )
                                .build()
                        }
                        val alreadyPlayingSameTrack = targetTrack != null &&
                                controller.currentMediaItem?.mediaId == "track_${targetTrack.id}"

                        if (alreadyPlayingSameTrack) {
                            positionMs = controller.currentPosition.coerceAtLeast(0L)
                            durationMs = controller.duration.coerceAtLeast(0L)
                            if (!controller.isPlaying) {
                                controller.play()
                            }
                        } else {
                            controller.setMediaItems(mediaItems, startIndex, 0L)
                            controller.prepare()
                            controller.play()
                        }
                    }
                }

                val themeBgColor = if (isDarkTheme) Color(0xFF000000) else Color(0xFFF2F4F7)

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(themeBgColor)
                ) {
                    AnimatedContent(
                        targetState = currentScreen,
                        transitionSpec = {
                            fun rank(screen: IPodScreen): Int = when (screen) {
                                IPodScreen.MAIN_MENU -> 0
                                IPodScreen.MUSIC_MENU, IPodScreen.SETTINGS -> 1
                                IPodScreen.COVER_FLOW, IPodScreen.SONGS_LIST, IPodScreen.BLUETOOTH -> 2
                                IPodScreen.NOW_PLAYING -> 3
                            }
                            val targetRank = rank(targetState)
                            val initialRank = rank(initialState)
                            val isMovingForward = targetRank > initialRank || (targetRank == initialRank && targetState != IPodScreen.MAIN_MENU && initialState == IPodScreen.MAIN_MENU)

                            if (isMovingForward) {
                                (slideInHorizontally(
                                    animationSpec = tween(280),
                                    initialOffsetX = { fullWidth -> fullWidth }
                                ) + fadeIn(animationSpec = tween(280)))
                                    .togetherWith(
                                        slideOutHorizontally(
                                            animationSpec = tween(280),
                                            targetOffsetX = { fullWidth -> -fullWidth / 3 }
                                        ) + fadeOut(animationSpec = tween(280))
                                    )
                            } else {
                                (slideInHorizontally(
                                    animationSpec = tween(280),
                                    initialOffsetX = { fullWidth -> -fullWidth / 3 }
                                ) + fadeIn(animationSpec = tween(280)))
                                    .togetherWith(
                                        slideOutHorizontally(
                                            animationSpec = tween(280),
                                            targetOffsetX = { fullWidth -> fullWidth }
                                        ) + fadeOut(animationSpec = tween(280))
                                    )
                            }
                        },
                        label = "MainScreenTransitions",
                        modifier = Modifier.fillMaxSize()
                    ) { screen ->
                        when (screen) {
                            IPodScreen.MAIN_MENU -> {
                                MainMenuView(
                                    albums = albums,
                                    currentTrack = currentTrack,
                                    isPlaying = isPlaying,
                                    isDarkTheme = isDarkTheme,
                                    language = language,
                                    customDeviceName = customDeviceName,
                                    batteryLevelPercent = batteryLevelPercent,
                                    batteryDisplayMode = batteryDisplayMode,
                                    materialStyle = materialStyle,
                                    visualScheme = visualScheme,
                                    glassTint = glassTint,
                                    onNavigateToMusicMenu = { navigateTo(IPodScreen.MUSIC_MENU) },
                                    onNavigateToSettings = { navigateTo(IPodScreen.SETTINGS) },
                                    onNavigateToNowPlaying = { navigateTo(IPodScreen.NOW_PLAYING) }
                                )
                            }
                            IPodScreen.MUSIC_MENU -> {
                                MusicMenuView(
                                    albums = albums,
                                    currentTrack = currentTrack,
                                    isPlaying = isPlaying,
                                    isDarkTheme = isDarkTheme,
                                    language = language,
                                    batteryLevelPercent = batteryLevelPercent,
                                    batteryDisplayMode = batteryDisplayMode,
                                    materialStyle = materialStyle,
                                    visualScheme = visualScheme,
                                    glassTint = glassTint,
                                    onNavigateToCoverFlow = { navigateTo(IPodScreen.COVER_FLOW) },
                                    onNavigateToSongs = { navigateTo(IPodScreen.SONGS_LIST) },
                                    onNavigateToBluetooth = { navigateTo(IPodScreen.BLUETOOTH) },
                                    onShuffleAllSongs = {
                                        if (tracks.isNotEmpty()) {
                                            val shuffled = tracks.shuffled()
                                            mediaController?.shuffleModeEnabled = true
                                            playTrackList(shuffled, 0)
                                            navigateTo(IPodScreen.NOW_PLAYING)
                                        }
                                    },
                                    onNavigateToNowPlaying = { navigateTo(IPodScreen.NOW_PLAYING) },
                                    onBackToMainMenu = { navigateBack() }
                                )
                            }
                            IPodScreen.COVER_FLOW -> {
                                CoverFlowScreen(
                                    albums = albums,
                                    currentTrack = currentTrack,
                                    isDarkTheme = isDarkTheme,
                                    language = language,
                                    batteryLevelPercent = batteryLevelPercent,
                                    batteryDisplayMode = batteryDisplayMode,
                                    hasPermission = hasPermission,
                                    materialStyle = materialStyle,
                                    visualScheme = visualScheme,
                                    glassTint = glassTint,
                                    onRequestPermission = { permissionLauncher.launch(audioPermission) },
                                    onPlayAlbum = { album, initialIndex ->
                                        playTrackList(album.tracks, initialIndex)
                                    },
                                    onOpenNowPlaying = { navigateTo(IPodScreen.NOW_PLAYING) },
                                    onBackToMenu = { navigateBack() }
                                )
                            }
                            IPodScreen.SONGS_LIST -> {
                                SongsListScreen(
                                    tracks = tracks,
                                    isDarkTheme = isDarkTheme,
                                    language = language,
                                    batteryLevelPercent = batteryLevelPercent,
                                    batteryDisplayMode = batteryDisplayMode,
                                    materialStyle = materialStyle,
                                    visualScheme = visualScheme,
                                    glassTint = glassTint,
                                    onPlayTrack = { index ->
                                        playTrackList(tracks, index)
                                        navigateTo(IPodScreen.NOW_PLAYING)
                                    },
                                    onBackToMenu = { navigateBack() }
                                )
                            }
                            IPodScreen.BLUETOOTH -> {
                                BluetoothScreen(
                                    isDarkTheme = isDarkTheme,
                                    language = language,
                                    batteryLevelPercent = batteryLevelPercent,
                                    batteryDisplayMode = batteryDisplayMode,
                                    materialStyle = materialStyle,
                                    visualScheme = visualScheme,
                                    glassTint = glassTint,
                                    onBackToMenu = { navigateBack() }
                                )
                            }
                            IPodScreen.NOW_PLAYING -> {
                                val currentIndex = currentQueueTracks.indexOfFirst { it.id == currentTrack?.id }.coerceAtLeast(0)
                                NowPlayingScreen(
                                    currentTrack = currentTrack,
                                    totalTracksInQueue = currentQueueTracks.size,
                                    currentTrackIndex = currentIndex,
                                    isPlaying = isPlaying,
                                    isShuffleMode = isShuffleMode,
                                    isDarkTheme = isDarkTheme,
                                    language = language,
                                    batteryLevelPercent = batteryLevelPercent,
                                    batteryDisplayMode = batteryDisplayMode,
                                    positionMs = positionMs,
                                    durationMs = durationMs,
                                    queueTracks = currentQueueTracks,
                                    materialStyle = materialStyle,
                                    visualScheme = visualScheme,
                                    glassTint = glassTint,
                                    onPlayPause = {
                                        mediaController?.let { controller ->
                                            if (controller.isPlaying) controller.pause() else controller.play()
                                        }
                                    },
                                    onNext = { mediaController?.seekToNextMediaItem() },
                                    onPrevious = { mediaController?.seekToPreviousMediaItem() },
                                    onToggleShuffle = {
                                        mediaController?.let { controller ->
                                            val nextShuffle = !controller.shuffleModeEnabled
                                            controller.shuffleModeEnabled = nextShuffle
                                            isShuffleMode = nextShuffle
                                        }
                                    },
                                    onSeek = { pos -> mediaController?.seekTo(pos) },
                                    onSelectQueueTrack = { index ->
                                        playTrackList(currentQueueTracks, index)
                                    },
                                    onBackToCoverFlow = { navigateBack() }
                                )
                            }
                            IPodScreen.SETTINGS -> {
                                SettingsScreen(
                                    isDarkTheme = isDarkTheme,
                                    language = language,
                                    customDeviceName = customDeviceName,
                                    batteryLevelPercent = batteryLevelPercent,
                                    batteryDisplayMode = batteryDisplayMode,
                                    selectedIconStyle = selectedIconStyle,
                                    materialStyle = materialStyle,
                                    visualScheme = visualScheme,
                                    glassTint = glassTint,
                                    onSelectIconStyle = { selectedIconStyle = it },
                                    onSelectMaterialStyle = {
                                        materialStyle = it
                                        PreferencesManager.saveMaterialStyle(appContext, it)
                                    },
                                    onSelectVisualScheme = {
                                        visualScheme = it
                                        PreferencesManager.saveVisualScheme(appContext, it)
                                    },
                                    onSelectGlassTint = {
                                        glassTint = it
                                        PreferencesManager.saveGlassTint(appContext, it)
                                    },
                                    onToggleTheme = { isDarkTheme = it },
                                    onToggleLanguage = { language = it },
                                    onUpdateDeviceName = { customDeviceName = it },
                                    onCycleBatteryDisplayMode = {
                                        batteryDisplayMode = when (batteryDisplayMode) {
                                            BatteryDisplayMode.ICON -> BatteryDisplayMode.PERCENTAGE
                                            BatteryDisplayMode.PERCENTAGE -> BatteryDisplayMode.OFF
                                            BatteryDisplayMode.OFF -> BatteryDisplayMode.ICON
                                        }
                                    },
                                    onBackToMenu = { navigateBack() }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    private fun getBatteryPercentage(): Int {
        val batteryManager = getSystemService(BATTERY_SERVICE) as? BatteryManager
        val capacity = batteryManager?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY) ?: -1
        if (capacity in 0..100) return capacity

        val intent = registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = intent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = intent?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
        return if (level >= 0 && scale > 0) (level * 100) / scale else 85
    }
}