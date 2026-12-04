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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.BlurOn
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Contrast
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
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
import androidx.compose.ui.text.style.TextOverflow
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
    materialStyle: AppMaterialStyle = AppMaterialStyle.CLASSIC,
    visualScheme: AppVisualScheme = AppVisualScheme.CLASSIC,
    glassTint: Float = 0.25f,
    onSelectIconStyle: (AppIconStyle) -> Unit = {},
    onSelectMaterialStyle: (AppMaterialStyle) -> Unit = {},
    onSelectVisualScheme: (AppVisualScheme) -> Unit = {},
    onSelectGlassTint: (Float) -> Unit = {},
    onToggleTheme: (Boolean) -> Unit,
    onToggleLanguage: (AppLanguage) -> Unit,
    onUpdateDeviceName: (String) -> Unit,
    onCycleBatteryDisplayMode: () -> Unit,
    onBackToMenu: () -> Unit,
) {
    val context = LocalContext.current
    val isInPreview = LocalInspectionMode.current
    var showNameDialog by remember { mutableStateOf(false) }
    var showLiquidGlassSubmenu by remember { mutableStateOf(false) }
    var tempNameInput by remember(customDeviceName) { mutableStateOf(customDeviceName) }

    val isGlassActive = materialStyle == AppMaterialStyle.LIQUID_GLASS
    val clampedTint = glassTint.coerceIn(0f, 1f)
    val accentColor = if (visualScheme == AppVisualScheme.MODERN) AppleMusicAccent else Color(0xFF007AFF)

    val bgColor = if (isDarkTheme) Color(0xFF000000) else Color(0xFFF2F2F7)
    val cardBg = if (isDarkTheme) Color(0xFF1C1C1E) else Color.White
    val dividerColor = if (isDarkTheme) Color(0xFF2C2C2E) else Color(0xFFE5E5EA)
    val textColor = if (isDarkTheme) Color.White else Color(0xFF111111)
    val subTextColor = if (isDarkTheme) Color(0xFF8E8E93) else Color(0xFF6E6E73)

    if (showLiquidGlassSubmenu) {
        LiquidGlassMenuScreen(
            isDarkTheme = isDarkTheme,
            language = language,
            batteryLevelPercent = batteryLevelPercent,
            batteryDisplayMode = batteryDisplayMode,
            materialStyle = materialStyle,
            glassTint = clampedTint,
            accentColor = accentColor,
            onSelectMaterialStyle = onSelectMaterialStyle,
            onSelectGlassTint = onSelectGlassTint,
            onBackToSettings = { showLiquidGlassSubmenu = false }
        )
        return
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = bgColor,
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // Encabezado híbrido iPodOS + estilo iOS
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .then(
                        if (isGlassActive) {
                            Modifier.liquidGlass(
                                tintAmount = clampedTint,
                                shape = RoundedCornerShape(0.dp),
                                isDarkTheme = isDarkTheme,
                                materialStyle = materialStyle
                            )
                        } else {
                            Modifier.background(bgColor)
                        }
                    )
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(
                            if (isDarkTheme) Color.White.copy(alpha = 0.12f)
                            else Color.Black.copy(alpha = 0.06f)
                        )
                        .clickable(onClick = onBackToMenu),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = if (language == AppLanguage.SPANISH) "Menú" else "Menu",
                        tint = textColor,
                        modifier = Modifier.size(19.dp)
                    )
                }

                Text(
                    text = if (language == AppLanguage.SPANISH) "Ajustes" else "Settings",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 17.sp,
                    color = textColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                HorizontalBatteryIcon(
                    batteryLevelPercent = batteryLevelPercent,
                    displayMode = batteryDisplayMode,
                    isDarkTheme = isDarkTheme
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = if (language == AppLanguage.SPANISH) "Aspecto" else "Appearance",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = subTextColor,
                    modifier = Modifier.padding(start = 4.dp)
                )

                // Tarjetas visuales lado a lado: Claro / Obscuro
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    AppearanceModeCard(
                        label = if (language == AppLanguage.SPANISH) "Claro" else "Light",
                        isSelected = !isDarkTheme,
                        isDarkCard = false,
                        accentColor = accentColor,
                        labelColor = textColor,
                        onClick = { onToggleTheme(false) },
                        modifier = Modifier.weight(1f)
                    )
                    AppearanceModeCard(
                        label = if (language == AppLanguage.SPANISH) "Obscuro" else "Dark",
                        isSelected = isDarkTheme,
                        isDarkCard = true,
                        accentColor = accentColor,
                        labelColor = textColor,
                        onClick = { onToggleTheme(true) },
                        modifier = Modifier.weight(1f)
                    )
                }

                // Grupo 1: Cristal Glass + Esquema Visual
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(cardBg)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showLiquidGlassSubmenu = true }
                            .padding(horizontal = 16.dp, vertical = 13.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Cristal Glass",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium,
                            color = textColor,
                            modifier = Modifier.weight(1f)
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = if (isGlassActive) {
                                    "${(clampedTint * 100).toInt()}%"
                                } else {
                                    if (language == AppLanguage.SPANISH) "Clásico" else "Classic"
                                },
                                fontSize = 15.sp,
                                color = subTextColor
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = null,
                                tint = subTextColor,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    HorizontalDivider(color = dividerColor, thickness = 0.7.dp)

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 13.dp)
                    ) {
                        Text(
                            text = if (language == AppLanguage.SPANISH) "Esquema Visual" else "Visual Scheme",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium,
                            color = textColor
                        )
                        Text(
                            text = if (language == AppLanguage.SPANISH)
                                "Diseño clásico de Pod o estilo moderno"
                            else
                                "Classic Pod interface or modern style",
                            fontSize = 13.sp,
                            color = subTextColor
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            AppVisualScheme.entries.forEach { scheme ->
                                val isSelected = visualScheme == scheme
                                val schemeAccent = if (scheme == AppVisualScheme.MODERN) AppleMusicAccent else Color(0xFF007AFF)
                                val titleLabel = if (language == AppLanguage.SPANISH) scheme.labelEs else scheme.labelEn
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(
                                            if (isSelected) schemeAccent.copy(alpha = 0.14f) else Color.Transparent
                                        )
                                        .border(
                                            width = if (isSelected) 2.dp else 1.dp,
                                            color = if (isSelected) schemeAccent else dividerColor,
                                            shape = RoundedCornerShape(12.dp)
                                        )
                                        .clickable { onSelectVisualScheme(scheme) }
                                        .padding(vertical = 10.dp, horizontal = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = titleLabel,
                                        fontSize = 13.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSelected) schemeAccent else textColor,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }

                Text(
                    text = if (language == AppLanguage.SPANISH)
                        "Cristal Glass se adapta de forma dinámica al contenido que hay debajo, ajustando transparencia y tinte."
                    else
                        "Cristal Glass dynamically adapts to content underneath, tuning transparency and tint.",
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    color = subTextColor,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )

                // Grupo 2: Dispositivo, Batería, Icono de App e Idioma
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(cardBg)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                tempNameInput = customDeviceName
                                showNameDialog = true
                            }
                            .padding(horizontal = 16.dp, vertical = 13.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (language == AppLanguage.SPANISH) "Nombre del Dispositivo" else "Device Name",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium,
                            color = textColor,
                            modifier = Modifier.weight(1f)
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = customDeviceName,
                                fontSize = 15.sp,
                                color = subTextColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = null,
                                tint = subTextColor,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    HorizontalDivider(color = dividerColor, thickness = 0.7.dp)

                    val batteryModeText = when (batteryDisplayMode) {
                        BatteryDisplayMode.ICON -> if (language == AppLanguage.SPANISH) "Icono" else "Icon"
                        BatteryDisplayMode.PERCENTAGE -> if (language == AppLanguage.SPANISH) "Porcentaje" else "Percentage"
                        BatteryDisplayMode.OFF -> if (language == AppLanguage.SPANISH) "Ocultar" else "Hidden"
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onCycleBatteryDisplayMode() }
                            .padding(horizontal = 16.dp, vertical = 13.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (language == AppLanguage.SPANISH) "Indicador de Batería" else "Battery Indicator",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium,
                            color = textColor,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = batteryModeText,
                            fontSize = 15.sp,
                            color = subTextColor
                        )
                    }

                    HorizontalDivider(color = dividerColor, thickness = 0.7.dp)

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 13.dp)
                    ) {
                        Text(
                            text = if (language == AppLanguage.SPANISH) "Icono de la Aplicación" else "App Icon",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium,
                            color = textColor
                        )
                        Text(
                            text = if (language == AppLanguage.SPANISH)
                                "Elige el estilo del icono en el lanzador"
                            else
                                "Choose the launcher icon style",
                            fontSize = 13.sp,
                            color = subTextColor
                        )
                        Spacer(modifier = Modifier.height(10.dp))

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
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(
                                            if (isSelected) accentColor.copy(alpha = 0.14f)
                                            else Color.Transparent
                                        )
                                        .border(
                                            width = if (isSelected) 2.dp else 1.dp,
                                            color = if (isSelected) accentColor else dividerColor,
                                            shape = RoundedCornerShape(12.dp)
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
                                        fontSize = 12.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSelected) accentColor else textColor,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = dividerColor, thickness = 0.7.dp)

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                val nextLang = if (language == AppLanguage.SPANISH) AppLanguage.ENGLISH else AppLanguage.SPANISH
                                onToggleLanguage(nextLang)
                            }
                            .padding(horizontal = 16.dp, vertical = 13.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (language == AppLanguage.SPANISH) "Idioma" else "Language",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium,
                            color = textColor,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = if (language == AppLanguage.SPANISH) "Español" else "English",
                            fontSize = 15.sp,
                            color = subTextColor
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
            }
        }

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
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = accentColor)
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

@Composable
private fun AppearanceModeCard(
    label: String,
    isSelected: Boolean,
    isDarkCard: Boolean,
    accentColor: Color,
    labelColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val cardGradient = if (isDarkCard) {
        listOf(Color(0xFF23283D), Color(0xFF0E101A))
    } else {
        listOf(Color(0xFFFDFBF7), Color(0xFFDCE2EE))
    }
    val innerTextColor = if (isDarkCard) Color.White else Color(0xFF1C1C1E)

    Column(
        modifier = modifier.clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(146.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(Brush.verticalGradient(cardGradient))
                .border(
                    width = if (isSelected) 2.dp else 1.dp,
                    color = if (isSelected) accentColor else Color.Gray.copy(alpha = 0.25f),
                    shape = RoundedCornerShape(18.dp)
                )
                .padding(10.dp)
        ) {
            Text(
                text = "Kovera",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = innerTextColor,
                modifier = Modifier.align(Alignment.TopCenter)
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(22.dp)
                    .align(Alignment.BottomCenter)
                    .clip(RoundedCornerShape(7.dp))
                    .background(
                        if (isDarkCard) Color.White.copy(alpha = 0.14f)
                        else Color.White.copy(alpha = 0.85f)
                    )
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = label,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = labelColor
        )

        Spacer(modifier = Modifier.height(6.dp))

        Box(
            modifier = Modifier
                .size(22.dp)
                .clip(CircleShape)
                .background(if (isSelected) accentColor else Color.Transparent)
                .border(
                    width = 1.5.dp,
                    color = if (isSelected) accentColor else Color.Gray.copy(alpha = 0.45f),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            if (isSelected) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}

@Composable
private fun LiquidGlassMenuScreen(
    isDarkTheme: Boolean,
    language: AppLanguage,
    batteryLevelPercent: Int,
    batteryDisplayMode: BatteryDisplayMode,
    materialStyle: AppMaterialStyle,
    glassTint: Float,
    accentColor: Color,
    onSelectMaterialStyle: (AppMaterialStyle) -> Unit,
    onSelectGlassTint: (Float) -> Unit,
    onBackToSettings: () -> Unit,
) {
    val bgColor = if (isDarkTheme) Color(0xFF000000) else Color(0xFFF2F2F7)
    val cardBg = if (isDarkTheme) Color(0xFF1C1C1E) else Color.White
    val textColor = if (isDarkTheme) Color.White else Color(0xFF111111)
    val subTextColor = if (isDarkTheme) Color(0xFF8E8E93) else Color(0xFF6E6E73)
    val isGlassEnabled = materialStyle == AppMaterialStyle.LIQUID_GLASS

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = bgColor
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Encabezado superior estilo iOS con botón circular
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .background(bgColor)
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(
                            if (isDarkTheme) Color.White.copy(alpha = 0.12f)
                            else Color.Black.copy(alpha = 0.06f)
                        )
                        .clickable(onClick = onBackToSettings),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = if (language == AppLanguage.SPANISH) "Ajustes" else "Settings",
                        tint = textColor,
                        modifier = Modifier.size(19.dp)
                    )
                }

                Text(
                    text = "Cristal Glass",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 17.sp,
                    color = textColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                HorizontalBatteryIcon(
                    batteryLevelPercent = batteryLevelPercent,
                    displayMode = batteryDisplayMode,
                    isDarkTheme = isDarkTheme
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Tarjeta 1: Interruptor de Cristal Glass
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(cardBg)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Cristal Glass",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = textColor
                            )
                            Text(
                                text = if (language == AppLanguage.SPANISH)
                                    "Cápsulas translúcidas y bordes especulares"
                                else
                                    "Translucent capsules and specular highlights",
                                fontSize = 13.sp,
                                color = subTextColor
                            )
                        }
                        Switch(
                            checked = isGlassEnabled,
                            onCheckedChange = { enabled ->
                                onSelectMaterialStyle(
                                    if (enabled) AppMaterialStyle.LIQUID_GLASS else AppMaterialStyle.CLASSIC
                                )
                            },
                            colors = SwitchDefaults.colors(checkedTrackColor = accentColor)
                        )
                    }
                }

                // Tarjeta 2: Vista previa con contenido desplazable + deslizador estilo video
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(cardBg)
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(210.dp)
                            .clip(RoundedCornerShape(22.dp))
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(
                                        Color(0xFF1D4ED8),
                                        Color(0xFF7C3AED),
                                        Color(0xFFEC4899)
                                    )
                                )
                            )
                            .padding(16.dp)
                    ) {
                        Column(modifier = Modifier.align(Alignment.TopStart)) {
                            Text(
                                text = if (language == AppLanguage.SPANISH) "Vista Previa" else "Preview",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White.copy(alpha = 0.85f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Kovera · Kover Flow",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Row(
                            modifier = Modifier
                                .align(Alignment.CenterStart)
                                .widthIn(min = 180.dp, max = 280.dp)
                                .height(46.dp)
                                .liquidGlass(
                                    tintAmount = glassTint,
                                    shape = RoundedCornerShape(percent = 50),
                                    isDarkTheme = isDarkTheme,
                                    materialStyle = AppMaterialStyle.LIQUID_GLASS
                                )
                                .padding(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (language == AppLanguage.SPANISH) "Ahora suena" else "Now Playing",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = null,
                                tint = Color.White.copy(alpha = 0.9f),
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        Row(
                            modifier = Modifier.align(Alignment.BottomEnd),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            listOf(
                                Icons.Default.SkipPrevious,
                                Icons.Default.PlayArrow,
                                Icons.Default.SkipNext
                            ).forEach { icon ->
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .liquidGlass(
                                            tintAmount = glassTint,
                                            shape = CircleShape,
                                            isDarkTheme = isDarkTheme,
                                            materialStyle = AppMaterialStyle.LIQUID_GLASS
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(19.dp)
                                    )
                                }
                            }
                        }
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (isDarkTheme) Color(0xFF252528) else Color(0xFFEFEFF4))
                            .padding(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (language == AppLanguage.SPANISH) "Nivel de Tinte" else "Tint Level",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = textColor
                            )
                            Text(
                                text = "${(glassTint * 100).toInt()}%",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = accentColor
                            )
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.BlurOn,
                                contentDescription = null,
                                tint = subTextColor,
                                modifier = Modifier.size(20.dp)
                            )
                            Slider(
                                value = glassTint,
                                onValueChange = onSelectGlassTint,
                                valueRange = 0.0f..1f,
                                colors = SliderDefaults.colors(
                                    thumbColor = Color.White,
                                    activeTrackColor = accentColor,
                                    inactiveTrackColor = textColor.copy(alpha = 0.18f)
                                ),
                                modifier = Modifier.weight(1f)
                            )
                            Icon(
                                imageVector = Icons.Default.Contrast,
                                contentDescription = null,
                                tint = subTextColor,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = if (language == AppLanguage.SPANISH)
                                "El aspecto transparente es más visible mientras que el teñido aumenta la opacidad y genera mayor contraste entre el contenido y los controles."
                            else
                                "The transparent look is more visible while tinting increases opacity and creates higher contrast between content and controls.",
                            fontSize = 12.sp,
                            color = subTextColor,
                            lineHeight = 16.sp
                        )
                    }
                }
            }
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
            customDeviceName = "Pod",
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
            customDeviceName = "Pod",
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