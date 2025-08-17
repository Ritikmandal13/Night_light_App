package com.nightlight.app.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nightlight.app.ui.component.SettingsItem

import com.nightlight.app.ui.theme.*
import com.nightlight.app.ui.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onNavigateBack: () -> Unit,
    onRequestOverlayPermission: () -> Unit,
    onRequestWriteSettingsPermission: () -> Unit,
    viewModel: MainViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    

    
    // Refresh permissions when settings screen loads
    LaunchedEffect(Unit) {
        viewModel.refreshPermissions()
    }
    
    // Auto-refresh permissions when screen becomes visible (same as MainScreen)
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                // Refresh permissions when user returns to settings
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
            .windowInsetsPadding(WindowInsets.systemBars)
    ) {
        // Simple Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onNavigateBack) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Back",
                    tint = TextPrimary,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Settings",
                style = MaterialTheme.typography.headlineMedium,
                color = TextPrimary,
                fontWeight = FontWeight.Medium
            )
        }

        // Settings Content
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // Permissions Section
            SettingsSection(title = "Permissions") {
                SettingsItem(
                    title = "Overlay Permission",
                    subtitle = if (uiState.hasOverlayPermission) "Granted" else "Required for screen dimming",
                    trailing = {
                        if (!uiState.hasOverlayPermission) {
                            Button(
                                onClick = onRequestOverlayPermission,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = AccentWarmOrange
                                )
                            ) {
                                Text("Grant", color = PrimaryBlack)
                            }
                        } else {
                            Text("✓", color = Success)
                        }
                    }
                )
                
                SettingsItem(
                    title = "Write Settings Permission",
                    subtitle = if (uiState.hasWriteSettingsPermission) "Granted" else "Required for brightness control",
                    trailing = {
                        if (!uiState.hasWriteSettingsPermission) {
                            Button(
                                onClick = onRequestWriteSettingsPermission,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = AccentWarmOrange
                                )
                            ) {
                                Text("Grant", color = PrimaryBlack)
                            }
                        } else {
                            Text("✓", color = Success)
                        }
                    }
                )
                
                SettingsItem(
                    title = "Notification Permission",
                    subtitle = if (uiState.hasNotificationPermission) "Granted" else "Required for service notifications",
                    trailing = {
                        if (!uiState.hasNotificationPermission) {
                            Text("Check Settings", color = AccentWarmOrange)
                        } else {
                            Text("✓", color = Success)
                        }
                    }
                )
                

            }

            Spacer(modifier = Modifier.height(24.dp))



            Spacer(modifier = Modifier.height(24.dp))

            // Performance Section
            SettingsSection(title = "Performance") {
                SettingsItem(
                    title = "App Status",
                    subtitle = if (uiState.hasOverlayPermission && uiState.hasWriteSettingsPermission) 
                        "✓ Ready to use" else "⚠️ Permissions needed",
                    trailing = {
                        Text(
                            text = if (uiState.hasOverlayPermission && uiState.hasWriteSettingsPermission) 
                                "🟢" else "🟡",
                            fontSize = 16.sp
                        )
                    }
                )
                
                SettingsItem(
                    title = "Memory Usage",
                    subtitle = "Optimized for minimal RAM usage"
                )
                
                SettingsItem(
                    title = "Battery Impact",
                    subtitle = "Ultra-low power consumption"
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // About Section
            SettingsSection(title = "About") {
                SettingsItem(
                    title = "Night Light Premium",
                    subtitle = "v1.0.0 - Eye comfort redefined"
                )
                
                SettingsItem(
                    title = "Features",
                    subtitle = "Ultra-low brightness • Blue light filter • Precise control"
                )
            }
            
            // Modern tagline at the bottom
            Spacer(modifier = Modifier.weight(1f)) // Push tagline to bottom
            
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 24.dp, horizontal = 16.dp),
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


}

@Composable
private fun SettingsSection(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Column {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            color = AccentWarmOrange,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(bottom = 16.dp)
        )
        
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = SecondaryDarkGray
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(
                modifier = Modifier.padding(4.dp)
            ) {
                content()
            }
        }
    }
}
