package com.jultesatx.ipodauto

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jultesatx.ipodauto.ui.theme.IPodAutoTheme

enum class AppIconStyle(
    val aliasClassName: String?,
    val labelEs: String,
    val labelEn: String
) {
    LEGACY(
        aliasClassName = null,
        labelEs = "Classic",
        labelEn = "Classic"
    ),
    MODERN(
        aliasClassName = "com.jultesatx.ipodauto.MainActivityModern",
        labelEs = "Moderno",
        labelEn = "Modern"
    ),
    MINIMAL(
        aliasClassName = "com.jultesatx.ipodauto.MainActivityMinimal",
        labelEs = "Minimal",
        labelEn = "Minimal"
    );

    @DrawableRes
    fun previewResId(): Int = when (this) {
        LEGACY -> R.drawable.ic_launcher_legacy
        MODERN -> R.drawable.ic_launcher_modern
        MINIMAL -> R.drawable.ic_launcher_minimal
    }
}

fun applyAppLauncherIcon(context: Context, selectedStyle: AppIconStyle) {
    try {
        val packageManager = context.packageManager
        val mainComponent = ComponentName(context.packageName, "com.jultesatx.ipodauto.MainActivity")

        val allAliases = listOfNotNull(
            AppIconStyle.MODERN.aliasClassName,
            AppIconStyle.MINIMAL.aliasClassName
        )

        val targetAlias = selectedStyle.aliasClassName

        allAliases.forEach { aliasName ->
            val component = ComponentName(context.packageName, aliasName)
            val desiredState = if (aliasName == targetAlias) {
                PackageManager.COMPONENT_ENABLED_STATE_ENABLED
            } else {
                PackageManager.COMPONENT_ENABLED_STATE_DISABLED
            }
            packageManager.setComponentEnabledSetting(
                component,
                desiredState,
                PackageManager.DONT_KILL_APP
            )
        }

        val mainDesiredState = if (targetAlias == null) {
            PackageManager.COMPONENT_ENABLED_STATE_ENABLED
        } else {
            PackageManager.COMPONENT_ENABLED_STATE_DISABLED
        }
        packageManager.setComponentEnabledSetting(
            mainComponent,
            mainDesiredState,
            PackageManager.DONT_KILL_APP
        )
    } catch (_: Exception) {
        // Evita fallos en entornos de vista previa o de prueba
    }
}

@Composable
fun SettingsScreen(
    isDarkTheme: Boolean,
    language: AppLanguage,
    customDeviceName: String,
    batteryLevelPercent: Int,
    batteryDisplayMode: BatteryDisplayMode,
    selectedIconStyle: AppIconStyle = AppIconStyle.LEGACY,
    onSelectIconStyle: (AppIconStyle) -> Unit = {},
    onToggleTheme: (Boolean) -> Unit,
    onToggleLanguage: (AppLanguage) -> Unit,
    onUpdateDeviceName: (String) -> Unit,
    onCycleBatteryDisplayMode: () -> Unit,
    onBackToMenu: () -> Unit,
) {
    val context = LocalContext.current
    val isInPreview = LocalInspectionMode.current
    var showNameDialog by remember { mutableStateOf(false) }
    var tempNameInput by remember(customDeviceName) { mutableStateOf(customDeviceName) }

    val bgColor = if (isDarkTheme) Color(0xFF0D0D0D) else Color(0xFFF2F4F7)
    val cardBg = if (isDarkTheme) Color(0xFF1E1E1E) else Color.White
    val textColor = if (isDarkTheme) Color.White else Color(0xFF111111)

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
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // Header Bar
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
                    text = if (language == AppLanguage.SPANISH) "Ajustes" else "Settings",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = if (isDarkTheme) Color.White else Color(0xFF222222)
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

            // Options List
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = cardBg)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        // Option 1: Device Name Click
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showNameDialog = true }
                                .padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = if (language == AppLanguage.SPANISH) "Nombre del Dispositivo" else "Device Name",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = textColor
                                )
                                Text(
                                    text = if (language == AppLanguage.SPANISH) "Toca para cambiar nombre" else "Tap to change name",
                                    fontSize = 13.sp,
                                    color = Color.Gray
                                )
                            }
                            Text(
                                text = customDeviceName,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF007AFF)
                            )
                        }

                        HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

                        // Option 2: Theme Mode Click
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onToggleTheme(!isDarkTheme) }
                                .padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = if (language == AppLanguage.SPANISH) "Modo de Apariencia" else "Appearance Mode",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = textColor
                                )
                                Text(
                                    text = if (isDarkTheme)
                                        (if (language == AppLanguage.SPANISH) "Modo Oscuro (iPhone)" else "Dark Mode (iPhone)")
                                    else
                                        (if (language == AppLanguage.SPANISH) "Modo Claro (iPod Classic)" else "Light Mode (iPod Classic)"),
                                    fontSize = 13.sp,
                                    color = Color.Gray
                                )
                            }
                            Text(
                                text = if (isDarkTheme) "Oscuro" else "Claro",
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF007AFF)
                            )
                        }

                        HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

                        // Option 3: Battery Display Mode Click
                        val batteryModeText = when (batteryDisplayMode) {
                            BatteryDisplayMode.ICON -> if (language == AppLanguage.SPANISH) "Icono" else "Icon"
                            BatteryDisplayMode.PERCENTAGE -> if (language == AppLanguage.SPANISH) "Porcentaje" else "Percentage"
                            BatteryDisplayMode.OFF -> if (language == AppLanguage.SPANISH) "Ocultar" else "Hidden"
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onCycleBatteryDisplayMode() }
                                .padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = if (language == AppLanguage.SPANISH) "Indicador de Batería" else "Battery Indicator",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = textColor
                                )
                                Text(
                                    text = if (language == AppLanguage.SPANISH) "Toca para cambiar estilo" else "Tap to change style",
                                    fontSize = 13.sp,
                                    color = Color.Gray
                                )
                            }
                            Text(
                                text = batteryModeText,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF007AFF)
                            )
                        }

                        HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

                        // Option 4: App Launcher Icon Selector
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp)
                        ) {
                            Text(
                                text = if (language == AppLanguage.SPANISH) "Icono de la Aplicación" else "App Icon",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = textColor
                            )
                            Text(
                                text = if (language == AppLanguage.SPANISH)
                                    "Elige el estilo del icono en el lanzador"
                                else
                                    "Choose the launcher icon style",
                                fontSize = 13.sp,
                                color = Color.Gray
                            )
                            Spacer(modifier = Modifier.height(12.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                AppIconStyle.entries.forEach { style ->
                                    val isSelected = selectedIconStyle == style
                                    val titleLabel = if (language == AppLanguage.SPANISH) style.labelEs else style.labelEn
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(
                                                if (isSelected) Color(0xFF007AFF).copy(alpha = 0.14f)
                                                else Color.Transparent
                                            )
                                            .border(
                                                width = if (isSelected) 2.dp else 1.dp,
                                                color = if (isSelected) Color(0xFF007AFF) else Color.Gray.copy(alpha = 0.35f),
                                                shape = RoundedCornerShape(10.dp)
                                            )
                                            .clickable {
                                                onSelectIconStyle(style)
                                                if (!isInPreview) {
                                                    applyAppLauncherIcon(context, style)
                                                }
                                            }
                                            .padding(8.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Image(
                                            painter = painterResource(id = style.previewResId()),
                                            contentDescription = titleLabel,
                                            modifier = Modifier
                                                .size(48.dp)
                                                .clip(RoundedCornerShape(10.dp)),
                                            contentScale = ContentScale.Crop
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = titleLabel,
                                            fontSize = 11.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (isSelected) Color(0xFF007AFF) else textColor,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }

                        HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

                        // Option 5: Language Click
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    val nextLang = if (language == AppLanguage.SPANISH) AppLanguage.ENGLISH else AppLanguage.SPANISH
                                    onToggleLanguage(nextLang)
                                }
                                .padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = if (language == AppLanguage.SPANISH) "Idioma" else "Language",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = textColor
                                )
                                Text(
                                    text = if (language == AppLanguage.SPANISH) "Español" else "English",
                                    fontSize = 13.sp,
                                    color = Color.Gray
                                )
                            }
                            Text(
                                text = if (language == AppLanguage.SPANISH) "Español" else "English",
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF007AFF)
                            )
                        }
                    }
                }
            }
        }

        // Change Device Name Dialog
        if (showNameDialog) {
            AlertDialog(
                onDismissRequest = { showNameDialog = false },
                title = {
                    Text(
                        text = if (language == AppLanguage.SPANISH) "Nombre del Dispositivo" else "Device Name",
                        fontWeight = FontWeight.Bold
                    )
                },
                text = {
                    OutlinedTextField(
                        value = tempNameInput,
                        onValueChange = { tempNameInput = it },
                        singleLine = true,
                        label = { Text(if (language == AppLanguage.SPANISH) "Nombre" else "Name") },
                        modifier = Modifier.fillMaxWidth()
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (tempNameInput.isNotBlank()) {
                                onUpdateDeviceName(tempNameInput.trim())
                            }
                            showNameDialog = false
                        }
                    ) {
                        Text(if (language == AppLanguage.SPANISH) "Guardar" else "Save")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showNameDialog = false }) {
                        Text(if (language == AppLanguage.SPANISH) "Cancelar" else "Cancel")
                    }
                }
            )
        }
    }
}

@Preview(name = "Settings - Light", showBackground = true, widthDp = 800, heightDp = 600)
@Composable
fun SettingsScreenPreviewLight() {
    IPodAutoTheme {
        SettingsScreen(
            isDarkTheme = false,
            language = AppLanguage.SPANISH,
            customDeviceName = "iPod",
            batteryLevelPercent = 85,
            batteryDisplayMode = BatteryDisplayMode.ICON,
            selectedIconStyle = AppIconStyle.LEGACY,
            onSelectIconStyle = {},
            onToggleTheme = {},
            onToggleLanguage = {},
            onUpdateDeviceName = {},
            onCycleBatteryDisplayMode = {},
            onBackToMenu = {}
        )
    }
}

@Preview(name = "Settings - Dark", showBackground = true, widthDp = 800, heightDp = 600)
@Composable
fun SettingsScreenPreviewDark() {
    IPodAutoTheme {
        SettingsScreen(
            isDarkTheme = true,
            language = AppLanguage.SPANISH,
            customDeviceName = "iPod",
            batteryLevelPercent = 85,
            batteryDisplayMode = BatteryDisplayMode.ICON,
            selectedIconStyle = AppIconStyle.MODERN,
            onSelectIconStyle = {},
            onToggleTheme = {},
            onToggleLanguage = {},
            onUpdateDeviceName = {},
            onCycleBatteryDisplayMode = {},
            onBackToMenu = {}
        )
    }
}