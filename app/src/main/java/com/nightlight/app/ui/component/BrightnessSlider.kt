package com.nightlight.app.ui.component

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nightlight.app.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BrightnessSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Enhanced Slider with better low-brightness control
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = 0.005f..1.0f, // 0.5% to 100% - even lower minimum
            steps = 199, // More granular control with 200 steps
            modifier = Modifier.fillMaxWidth(),
            colors = SliderDefaults.colors(
                thumbColor = AccentWarmOrange,
                activeTrackColor = AccentWarmOrange,
                inactiveTrackColor = SecondaryDarkGray
            )
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        // Enhanced Value Display with precise low-brightness readings
        val displayValue = when {
            value < 0.01f -> String.format("%.1f", value * 100) // Show decimal for ultra-low
            value < 0.1f -> String.format("%.1f", value * 100)  // Show decimal for low
            else -> "${(value * 100).toInt()}"  // Show integer for normal
        }
        
        Text(
            text = "Brightness: $displayValue%",
            style = MaterialTheme.typography.bodyLarge,
            color = TextPrimary,
            fontWeight = FontWeight.Medium,
            fontSize = 16.sp
        )
        
        // Ultra-low brightness indicator
        if (value < 0.05f) {
            Text(
                text = "🌙 Ultra-Low Mode",
                style = MaterialTheme.typography.bodySmall,
                color = AccentWarmOrange,
                fontSize = 12.sp
            )
        }
    }
}
