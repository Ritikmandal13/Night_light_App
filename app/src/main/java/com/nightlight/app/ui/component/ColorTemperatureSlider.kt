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
fun ColorTemperatureSlider(
    value: Int,
    onValueChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Slider
        Slider(
            value = value.toFloat(),
            onValueChange = { onValueChange(it.toInt()) },
            valueRange = 1000f..6500f, // 1000K to 6500K as specified
            modifier = Modifier.fillMaxWidth(),
            colors = SliderDefaults.colors(
                thumbColor = AccentWarmOrange,
                activeTrackColor = AccentWarmOrange,
                inactiveTrackColor = SecondaryDarkGray
            )
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        // Value Display with warmth indicator
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Warmth: ${value}K",
                style = MaterialTheme.typography.bodyLarge,
                color = TextPrimary,
                fontWeight = FontWeight.Medium,
                fontSize = 16.sp
            )
            
            Spacer(modifier = Modifier.width(8.dp))
            
            // Warmth indicator
            Text(
                text = when {
                    value <= 2000 -> "🔥"
                    value <= 3000 -> "🟠"
                    value <= 4000 -> "🟡"
                    value <= 5000 -> "⚪"
                    else -> "🔵"
                },
                fontSize = 16.sp
            )
        }
        
        // Warmth description
        Text(
            text = when {
                value <= 2000 -> "Very Warm"
                value <= 3000 -> "Warm"
                value <= 4000 -> "Neutral"
                value <= 5000 -> "Cool"
                else -> "Daylight"
            },
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary,
            fontSize = 12.sp
        )
    }
}
