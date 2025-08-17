package com.nightlight.app.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nightlight.app.data.model.NightLightPreset
import com.nightlight.app.ui.component.BrightnessSlider
import com.nightlight.app.ui.component.ColorTemperatureSlider
import com.nightlight.app.ui.component.PresetButton
import com.nightlight.app.ui.component.ToggleButton
import com.nightlight.app.ui.theme.*
import com.nightlight.app.ui.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    onNavigateToSettings: () -> Unit,
    viewModel: MainViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()

    // Check if this is first time user (missing critical permissions)
    val isFirstTimeUser = !uiState.hasOverlayPermission || !uiState.hasWriteSettingsPermission
    
    LaunchedEffect(Unit) {
        viewModel.refreshPermissions()
    }
    
    // Auto-refresh permissions when screen becomes visible
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshPermissions()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PrimaryBlack)
            .windowInsetsPadding(WindowInsets.systemBars) // Handles system bars properly
            .padding(horizontal = 16.dp, vertical = 8.dp) // Optimized padding
    ) {
        // Enhanced Header - Properly positioned to avoid status bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp, bottom = 20.dp, start = 4.dp, end = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "🌙",
                    fontSize = 36.sp, // Larger moon emoji for better visibility
                    modifier = Modifier.padding(end = 16.dp)
                )
                Column {
                    Text(
                        text = "Night Light",
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.Medium,
                        fontSize = 24.sp // Ensure proper size
                    )
                    Text(
                        text = "Eye comfort redefined",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary.copy(alpha = 0.8f),
                        fontWeight = FontWeight.Light,
                        fontSize = 13.sp
                    )
                }
            }
            
            // Settings icon with larger touch target
            IconButton(
                onClick = onNavigateToSettings,
                modifier = Modifier.size(52.dp) // Larger touch area
            ) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = "Settings",
                    tint = TextPrimary,
                    modifier = Modifier.size(28.dp) // Larger icon
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // First-time user experience
        if (isFirstTimeUser) {
            FirstTimeUserCard(
                onNavigateToSettings = onNavigateToSettings,
                hasOverlay = uiState.hasOverlayPermission,
                hasWriteSettings = uiState.hasWriteSettingsPermission,
                hasNotification = uiState.hasNotificationPermission,

            )
        } else {
            // Main Controls - No Animation
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Brightness Control
                BrightnessSlider(
                    value = settings.brightness,
                    onValueChange = { viewModel.updateBrightness(it) },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(32.dp))

                // Color Temperature Control
                ColorTemperatureSlider(
                    value = settings.colorTemperature,
                    onValueChange = { viewModel.updateColorTemperature(it) },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(40.dp))

                // Main Toggle Button - Centered with Status
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Status indicator
                    if (settings.isEnabled) {
                        Card(
                            modifier = Modifier
                                .padding(bottom = 16.dp)
                                .fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = AccentWarmOrange.copy(alpha = 0.1f)
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .padding(16.dp)
                                    .fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = "🌙",
                                    fontSize = 20.sp,
                                    modifier = Modifier.padding(end = 8.dp)
                                )
                                Text(
                                    text = "Night Light is Active",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = AccentWarmOrange,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                    
                    // Main toggle button
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        ToggleButton(
                            text = if (settings.isEnabled) "ON" else "OFF",
                            isSelected = settings.isEnabled,
                            onClick = { viewModel.toggleNightLight() },
                            modifier = Modifier.width(200.dp) // Fixed width for centered button
                        )
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                // Quick Presets with better visual hierarchy
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Quick Presets",
                        style = MaterialTheme.typography.headlineSmall,
                        color = TextPrimary,
                        fontWeight = FontWeight.Medium,
                        fontSize = 18.sp
                    )
                    
                    Text(
                        text = "Tap to apply",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary.copy(alpha = 0.7f),
                        fontSize = 12.sp
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    viewModel.getAvailablePresets().forEach { preset ->
                        PresetButton(
                            preset = preset,
                            isSelected = settings.selectedPreset == preset.name,
                            onClick = { 
                                // Toggle preset: apply if not selected, deselect if already selected
                                viewModel.applyPreset(preset) 
                            },
                            modifier = Modifier.weight(1f)
                        )
                        if (preset != viewModel.getAvailablePresets().last()) {
                            Spacer(modifier = Modifier.width(8.dp))
                        }
                    }
                }
            }
        }

        // Tagline at bottom
        Spacer(modifier = Modifier.weight(1f))
        
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Chill your eyes, not your vibe",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary.copy(alpha = 0.8f),
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.Light,
                letterSpacing = 0.5.sp,
                modifier = Modifier
                    .background(
                        color = SecondaryDarkGray.copy(alpha = 0.3f),
                        shape = RoundedCornerShape(16.dp)
                    )
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            )
        }
    }
}

@Composable
private fun FirstTimeUserCard(
    onNavigateToSettings: () -> Unit,
    hasOverlay: Boolean,
    hasWriteSettings: Boolean,
    hasNotification: Boolean,
    
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Welcome Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = SecondaryDarkGray
            ),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Welcome emoji and title
                Text(
                    text = "👋",
                    fontSize = 48.sp,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
                
                Text(
                    text = "Welcome to Night Light!",
                    style = MaterialTheme.typography.headlineSmall,
                    color = TextPrimary,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center
                )
                
                Spacer(modifier = Modifier.height(12.dp))
                
                Text(
                    text = "To get started, we need a few permissions for the best experience.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // Permission Status
                Column(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    PermissionItem(
                        title = "Screen Overlay",
                        description = "Essential for dimming your screen",
                        isGranted = hasOverlay,
                        isRequired = true
                    )
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    PermissionItem(
                        title = "System Settings",
                        description = "Essential for brightness control",
                        isGranted = hasWriteSettings,
                        isRequired = true
                    )
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    PermissionItem(
                        title = "Notifications",
                        description = "For service status updates",
                        isGranted = hasNotification,
                        isRequired = false
                    )
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    

                }
                
                Spacer(modifier = Modifier.height(32.dp))
                
                // Action Button
                Button(
                    onClick = onNavigateToSettings,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AccentWarmOrange
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = null,
                        modifier = Modifier
                            .size(20.dp)
                            .padding(end = 8.dp)
                    )
                    Text(
                        text = "Grant Permissions",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
        
        Spacer(modifier = Modifier.height(32.dp))
        
        // Features Preview
        Text(
            text = "What you'll get:",
            style = MaterialTheme.typography.bodyLarge,
            color = TextPrimary,
            fontWeight = FontWeight.Medium
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            FeaturePreview(
                emoji = "🌙",
                title = "Ultra Low\nBrightness",
                modifier = Modifier.weight(1f)
            )
            
            FeaturePreview(
                emoji = "🔥",
                title = "Blue Light\nFilter",
                modifier = Modifier.weight(1f)
            )
            
            FeaturePreview(
                emoji = "🎯",
                title = "Precise\nControl",
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun PermissionItem(
    title: String,
    description: String,
    isGranted: Boolean,
    isRequired: Boolean
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Status Icon
        Box(
            modifier = Modifier
                .size(24.dp)
                .background(
                    color = if (isGranted) Success.copy(alpha = 0.2f) else Warning.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(12.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = if (isGranted) "✓" else if (isRequired) "!" else "○",
                color = if (isGranted) Success else if (isRequired) Warning else TextSecondary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
        }
        
        Spacer(modifier = Modifier.width(12.dp))
        
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextPrimary,
                    fontWeight = FontWeight.Medium
                )
                
                if (isRequired) {
                    Text(
                        text = " (Required)",
                        style = MaterialTheme.typography.bodySmall,
                        color = Warning,
                        fontWeight = FontWeight.Light
                    )
                }
            }
            
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary.copy(alpha = 0.8f)
            )
        }
    }
}

@Composable
private fun FeaturePreview(
    emoji: String,
    title: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = emoji,
            fontSize = 32.sp,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        
        Text(
            text = title,
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary,
            textAlign = TextAlign.Center,
            fontWeight = FontWeight.Light,
            lineHeight = 16.sp
        )
    }
}
