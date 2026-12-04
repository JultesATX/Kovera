package com.jultesatx.ipodauto

import android.content.Intent
import android.media.session.MediaController
import android.media.session.PlaybackState
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jultesatx.ipodauto.shared.LocalTrack
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun BluetoothScreen(
    isDarkTheme: Boolean,
    language: AppLanguage,
    batteryLevelPercent: Int,
    batteryDisplayMode: BatteryDisplayMode,
    materialStyle: AppMaterialStyle = AppMaterialStyle.CLASSIC,
    visualScheme: AppVisualScheme = AppVisualScheme.CLASSIC,
    glassTint: Float = 0.25f,
    onBackToMenu: () -> Unit,
) {
    val context = LocalContext.current
    var hasPermission by remember { mutableStateOf(BluetoothMediaNotificationListener.isPermissionGranted(context)) }
    var showDisclosureDialog by remember { mutableStateOf(false) }

    var externalController by remember { mutableStateOf<MediaController?>(null) }
    var currentTrack by remember { mutableStateOf<LocalTrack?>(null) }
    var isPlaying by remember { mutableStateOf(value = false) }
    var positionMs by remember { mutableLongStateOf(0L) }
    var durationMs by remember { mutableLongStateOf(0L) }

    // Poll active session & metadata
    LaunchedEffect(hasPermission) {
        while (true) {
            hasPermission = BluetoothMediaNotificationListener.isPermissionGranted(context)
            if (hasPermission) {
                val controller = BluetoothMediaNotificationListener.getActiveExternalController(context)
                externalController = controller
                if (controller != null) {
                    val track = BluetoothMediaNotificationListener.extractTrackFromController(controller)
                    currentTrack = track
                    val pbState = controller.playbackState
                    isPlaying = pbState?.state == PlaybackState.STATE_PLAYING
                    positionMs = pbState?.position?.coerceAtLeast(0L) ?: 0L
                    durationMs = track?.durationMs ?: 0L
                } else {
                    currentTrack = null
                    isPlaying = false
                }
            }
            delay(800.milliseconds)
        }
    }

    val bgColor = if (isDarkTheme) Color(0xFF000000) else Color(0xFFF2F4F7)
    val cardBg = if (isDarkTheme) Color(0xFF1E1E1E) else Color.White
    val textColor = if (isDarkTheme) Color.White else Color(0xFF111111)

    val headerGradient = if (isDarkTheme) {
        listOf(Color(0xFF3A3D42), Color(0xFF1F2124))
    } else {
        listOf(Color(0xFFE6EBF0), Color(0xFFBCC6D0))
    }
    val headerBorder = if (isDarkTheme) Color(0xFF4A4D52) else Color(0xFF99A5B3)

    // Prominent Disclosure Dialog for Play Store Compliance
    if (showDisclosureDialog) {
        AlertDialog(
            onDismissRequest = { showDisclosureDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.Default.Security,
                    contentDescription = null,
                    tint = Color(0xFF007AFF)
                )
            },
            title = {
                Text(
                    text = if (language == AppLanguage.SPANISH)
                        "Divulgación de Privacidad y Acceso a Multimedia"
                    else
                        "Privacy Disclosure & Media Access",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            },
            text = {
                Text(
                    text = if (language == AppLanguage.SPANISH)
                        "Kovera solicita acceso a las sesiones multimedia del sistema EXCLUSIVAMENTE para:\n\n" +
                                "• Mostrar en pantalla el título, artista, álbum y la carátula del audio reproducido vía Bluetooth o Spotify.\n" +
                                "• Permitir pausar, reanudar o cambiar canciones desde los controles del reproductor.\n\n" +
                                "GARANTÍA DE PRIVACIDAD:\n" +
                                "• NO se leen, almacenan ni comparten mensajes personales, chats ni textos de notificaciones privadas.\n" +
                                "• Los datos de reproducción permanecen únicamente en memoria RAM en tiempo real durante la escucha."
                    else
                        "Kovera requests system media session access EXCLUSIVELY to:\n\n" +
                                "• Display track title, artist, album, and artwork on screen for Bluetooth / Spotify playback.\n" +
                                "• Enable play, pause, and skip controls directly from the Kovera screen.\n\n" +
                                "PRIVACY GUARANTEE:\n" +
                                "• We DO NOT read, store, or share personal messages, chats, or notification contents.\n" +
                                "• Playback metadata is processed in RAM strictly in real-time during playback.",
                    fontSize = 14.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDisclosureDialog = false
                        val intent = Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
                        context.startActivity(intent)
                    }
                ) {
                    Text(if (language == AppLanguage.SPANISH) "Entendido y Continuar" else "Understand & Continue")
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { showDisclosureDialog = false }
                ) {
                    Text(if (language == AppLanguage.SPANISH) "Cancelar" else "Cancel")
                }
            }
        )
    }

    if ((hasPermission) && currentTrack != null) {
        // Display Now Playing screen with active Bluetooth / Spotify session metadata & artwork!
        NowPlayingScreen(
            currentTrack = currentTrack,
            totalTracksInQueue = 1,
            currentTrackIndex = 0,
            isPlaying = isPlaying,
            isShuffleMode = false,
            isDarkTheme = isDarkTheme,
            language = language,
            batteryLevelPercent = batteryLevelPercent,
            batteryDisplayMode = batteryDisplayMode,
            positionMs = positionMs,
            durationMs = durationMs,
            materialStyle = materialStyle,
            visualScheme = visualScheme,
            glassTint = glassTint,
            onPlayPause = {
                externalController?.let { ctrl ->
                    if (isPlaying) ctrl.transportControls.pause() else ctrl.transportControls.play()
                }
            },
            onNext = { externalController?.transportControls?.skipToNext() },
            onPrevious = { externalController?.transportControls?.skipToPrevious() },
            onToggleShuffle = {},
            onSeek = { pos -> externalController?.transportControls?.seekTo(pos) },
            onBackToCoverFlow = onBackToMenu,
        )
    } else {
        val activeAccent = if (visualScheme == AppVisualScheme.MODERN) AppleMusicAccent else Color(0xFF007AFF)

        Surface(
            modifier = Modifier.fillMaxSize(),
            color = bgColor
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Header Bar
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
                        text = "Bluetooth Audio",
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
                                tint = if (isDarkTheme) Color.White else Color(0xFF333333),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Menu",
                                color = if (isDarkTheme) Color.White else Color(0xFF333333),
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
                        HorizontalBatteryIcon(
                            batteryLevelPercent = batteryLevelPercent,
                            displayMode = batteryDisplayMode,
                            isDarkTheme = isDarkTheme
                        )
                    }
                }

                // Main Content
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Card(
                        modifier = Modifier
                            .widthIn(max = 500.dp)
                            .fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = cardBg)
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.Bluetooth,
                                contentDescription = null,
                                tint = Color(0xFF007AFF),
                                modifier = Modifier.size(56.dp)
                            )
                            Spacer(modifier = Modifier.height(16.dp))

                            if (!hasPermission) {
                                Text(
                                    text = if (language == AppLanguage.SPANISH)
                                        "Acceso a Reproducción Bluetooth / Spotify"
                                    else
                                        "Bluetooth / Spotify Playback Access",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = textColor,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = if (language == AppLanguage.SPANISH)
                                        "Para mostrar las carátulas de álbum y controlar la música transmitida por Bluetooth o Spotify, activa el acceso a sesiones multimedia. No se almacenan ni leen mensajes privados."
                                    else
                                        "To display album covers and control music streamed via Bluetooth or Spotify, enable media session access. No private messages are stored or read.",
                                    fontSize = 14.sp,
                                    color = Color.Gray,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(20.dp))
                                Button(
                                    onClick = { showDisclosureDialog = true }
                                ) {
                                    Text(if (language == AppLanguage.SPANISH) "Activar Acceso a Reproducción" else "Enable Playback Access")
                                }
                            } else {
                                Text(
                                    text = if (language == AppLanguage.SPANISH)
                                        "Buscando audio por Bluetooth / Spotify..."
                                    else
                                        "Searching for Bluetooth / Spotify audio...",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = textColor,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = if (language == AppLanguage.SPANISH)
                                        "Inicia la reproducción en Spotify, YouTube Music o tu reproductor Bluetooth en el teléfono para ver la carátula y los datos en vivo."
                                    else
                                        "Start playback on Spotify, YouTube Music, or your phone's Bluetooth player to view live artwork and metadata.",
                                    fontSize = 14.sp,
                                    color = Color.Gray,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
