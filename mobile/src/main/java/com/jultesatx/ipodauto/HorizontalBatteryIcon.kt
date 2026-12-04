package com.jultesatx.ipodauto

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

enum class BatteryDisplayMode {
    ICON,
    PERCENTAGE,
    OFF
}

@Composable
fun HorizontalBatteryIcon(
    modifier: Modifier = Modifier,
    batteryLevelPercent: Int = 85,
    displayMode: BatteryDisplayMode = BatteryDisplayMode.ICON,
    isDarkTheme: Boolean = false,
) {
    if (displayMode == BatteryDisplayMode.OFF) return

    val borderColor = if (isDarkTheme) Color.White.copy(alpha = 0.85f) else Color(0xFF333333)
    val textColor = if (isDarkTheme) Color.White else Color(0xFF222222)

    val fillFraction = (batteryLevelPercent.coerceIn(0, 100) / 100f).coerceAtLeast(0.1f)
    val fillColor = when {
        batteryLevelPercent <= 15 -> Color(0xFFFF3B30) // Red
        batteryLevelPercent <= 30 -> Color(0xFFFFCC00) // Yellow
        else -> Color(0xFF34C759) // Green
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
    ) {
        if (displayMode == BatteryDisplayMode.PERCENTAGE) {
            Text(
                text = "$batteryLevelPercent%",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = textColor,
                maxLines = 1,
                softWrap = false
            )
            Spacer(modifier = Modifier.width(4.dp))
        }

        // Battery Icon (shown in both ICON and PERCENTAGE modes)
        Box(
            modifier = Modifier
                .width(22.dp)
                .height(11.dp)
                .border(1.dp, borderColor, RoundedCornerShape(2.dp))
                .padding(1.5.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(fillFraction)
                    .clip(RoundedCornerShape(1.dp))
                    .background(fillColor)
            )
        }
        Box(
            modifier = Modifier
                .width(2.dp)
                .height(5.dp)
                .clip(RoundedCornerShape(topEnd = 1.dp, bottomEnd = 1.dp))
                .background(borderColor)
        )
    }
}