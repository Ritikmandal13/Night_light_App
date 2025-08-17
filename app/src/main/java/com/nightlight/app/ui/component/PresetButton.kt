package com.nightlight.app.ui.component

import androidx.compose.animation.core.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nightlight.app.data.model.NightLightPreset
import com.nightlight.app.ui.theme.*

@Composable
fun PresetButton(
    preset: NightLightPreset,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Smooth selection animation
    val scale by animateFloatAsState(
        targetValue = if (isSelected) 1.02f else 1f,
        animationSpec = spring(dampingRatio = 0.6f),
        label = "preset_scale"
    )
    
    // Get preset emoji based on name
    val presetEmoji = when (preset.name.lowercase()) {
        "reading" -> "📚"
        "sleep" -> "😴"
        "movie" -> "🎬"
        else -> "🌙"
    }
    
    Button(
        onClick = onClick,
        modifier = modifier
            .height(78.dp) // Slightly taller for emoji
            .scale(scale),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (isSelected) AccentWarmOrange else SecondaryDarkGray,
            contentColor = if (isSelected) PrimaryBlack else TextPrimary
        ),
        shape = RoundedCornerShape(12.dp),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = if (isSelected) 6.dp else 1.dp
        )
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Preset emoji
            Text(
                text = presetEmoji,
                fontSize = 20.sp,
                modifier = Modifier.padding(bottom = 2.dp)
            )
            
            Text(
                text = preset.name,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center
            )
            
            Text(
                text = "${(preset.brightness * 100).toInt()}%",
                fontSize = 11.sp,
                color = if (isSelected) PrimaryBlack.copy(alpha = 0.7f) else TextSecondary,
                textAlign = TextAlign.Center
            )
        }
    }
}
