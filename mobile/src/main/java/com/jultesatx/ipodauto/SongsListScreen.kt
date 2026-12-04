package com.jultesatx.ipodauto

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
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
fun SongsListScreen(
    tracks: List<LocalTrack>,
    isDarkTheme: Boolean,
    language: AppLanguage,
    batteryLevelPercent: Int,
    batteryDisplayMode: BatteryDisplayMode,
    materialStyle: AppMaterialStyle = AppMaterialStyle.CLASSIC,
    visualScheme: AppVisualScheme = AppVisualScheme.CLASSIC,
    glassTint: Float = 0.25f,
    onPlayTrack: (trackIndex: Int) -> Unit,
    onBackToMenu: () -> Unit,
) {
    val activeAccent = if (visualScheme == AppVisualScheme.MODERN) AppleMusicAccent else Color(0xFF007AFF)

    val bgColor = if (isDarkTheme) Color(0xFF0D0D0D) else Color(0xFFF2F4F7)
    val rowBgColor = if (isDarkTheme) Color(0xFF141414) else Color.White
    val textColor = if (isDarkTheme) Color.White else Color(0xFF111111)
    val subTextColor = if (isDarkTheme) Color(0xFF9E9E9E) else Color(0xFF6E737B)
    val dividerColor = if (isDarkTheme) Color(0xFF2C2C2E) else Color(0xFFD0D4DA)

    val headerGradient = if (isDarkTheme) {
        listOf(Color(0xFF3A3D42), Color(0xFF1F2124))
    } else {
        listOf(Color(0xFFE6EBF0), Color(0xFFBCC6D0))
    }
    val headerBorder = if (isDarkTheme) Color(0xFF4A4D52) else Color(0xFF99A5B3)

    val rowHeight = 54.dp

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = bgColor,
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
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
                    text = if (language == AppLanguage.SPANISH) "Álbumes" else "Albums",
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
                    HorizontalBatteryIcon(
                        batteryLevelPercent = batteryLevelPercent,
                        displayMode = batteryDisplayMode,
                        isDarkTheme = isDarkTheme
                    )
                }
            }

            // Songs List with Flush-Left Cover & Gray Row Dividers
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .background(rowBgColor)
            ) {
                itemsIndexed(tracks, key = { idx, track -> "${track.id}_$idx" }) { index, track ->
                    val trackBitmap = remember(track.artworkBytes) {
                        track.artworkBytes?.let { bytes ->
                            try {
                                BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
                            } catch (_: Exception) {
                                null
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(rowHeight)
                            .background(rowBgColor)
                            .clickable { onPlayTrack(index) },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Portada cuadrada pegada al borde izquierdo de la fila
                        Box(
                            modifier = Modifier
                                .size(rowHeight)
                                .background(if (isDarkTheme) Color(0xFF1E1E1E) else Color(0xFFE5E7EB)),
                            contentAlignment = Alignment.Center
                        ) {
                            if (trackBitmap != null) {
                                Image(
                                    bitmap = trackBitmap,
                                    contentDescription = track.album,
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                            } else {
                                Image(
                                    painter = painterResource(id = R.drawable.default_album_cover),
                                    contentDescription = track.album,
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = track.title,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = textColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "${track.artist} • ${track.album}",
                                fontSize = 12.sp,
                                color = subTextColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Text(
                            text = formatDuration(track.durationMs),
                            fontSize = 12.sp,
                            color = subTextColor,
                            modifier = Modifier.padding(end = 14.dp)
                        )
                    }

                    HorizontalDivider(
                        color = dividerColor,
                        thickness = 0.8.dp
                    )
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

@Preview(name = "Songs List - Light", showBackground = true, widthDp = 800, heightDp = 450)
@Composable
fun SongsListScreenPreviewLight() {
    IPodAutoTheme {
        SongsListScreen(
            tracks = PreviewData.sampleTracks,
            isDarkTheme = false,
            language = AppLanguage.SPANISH,
            batteryLevelPercent = 85,
            batteryDisplayMode = BatteryDisplayMode.ICON,
            onPlayTrack = {},
            onBackToMenu = {}
        )
    }
}

@Preview(name = "Songs List - Dark", showBackground = true, widthDp = 800, heightDp = 450)
@Composable
fun SongsListScreenPreviewDark() {
    IPodAutoTheme {
        SongsListScreen(
            tracks = PreviewData.sampleTracks,
            isDarkTheme = true,
            language = AppLanguage.SPANISH,
            batteryLevelPercent = 85,
            batteryDisplayMode = BatteryDisplayMode.ICON,
            onPlayTrack = {},
            onBackToMenu = {}
        )
    }
}