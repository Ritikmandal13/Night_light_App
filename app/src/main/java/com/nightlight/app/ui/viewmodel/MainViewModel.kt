package com.nightlight.app.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nightlight.app.data.model.NightLightPreset
import com.nightlight.app.data.model.NightLightSettings
import com.nightlight.app.data.repository.SettingsRepository
import com.nightlight.app.manager.BrightnessManager
import com.nightlight.app.manager.PermissionManager
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val settingsRepository: SettingsRepository,
    private val brightnessManager: BrightnessManager,
    private val permissionManager: PermissionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    val settings = settingsRepository.settingsFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = NightLightSettings()
        )

    init {
        checkPermissions()
        observeSettings()
    }

    private fun observeSettings() {
        viewModelScope.launch {
            settings.collect { currentSettings ->
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    currentSettings = currentSettings
                )
                
                // Start overlay service if Night Light is enabled
                if (currentSettings.isEnabled) {
                    com.nightlight.app.service.OverlayService.startService(context)
                }
            }
        }
    }

    private fun checkPermissions() {
        _uiState.value = _uiState.value.copy(
            hasOverlayPermission = permissionManager.hasOverlayPermission(),
            hasWriteSettingsPermission = permissionManager.hasWriteSettingsPermission(),
            hasNotificationPermission = permissionManager.hasNotificationPermission()
        )
    }

    fun toggleNightLight() {
        viewModelScope.launch {
            val currentState = settings.value.isEnabled
            
            // Update the enabled state
            settingsRepository.toggleEnabled()
            
            // Start or stop overlay service based on new state (no delays to prevent flicker)
            if (!currentState) { // Was off, now turning on
                com.nightlight.app.service.OverlayService.startService(context)
            } else { // Was on, now turning off
                com.nightlight.app.service.OverlayService.stopService(context)
            }
        }
    }

    fun updateBrightness(brightness: Float) {
        viewModelScope.launch {
            settingsRepository.updateBrightness(brightness)
            // Ensure overlay service is running when brightness is adjusted
            if (settings.value.isEnabled) {
                com.nightlight.app.service.OverlayService.startService(context)
            }
        }
    }

    fun updateColorTemperature(temperature: Int) {
        viewModelScope.launch {
            settingsRepository.updateColorTemperature(temperature)
        }
    }

    fun applyPreset(preset: NightLightPreset) {
        viewModelScope.launch {
            val currentSettings = settings.value
            
            // Check if this preset is already selected
            val isCurrentlySelected = currentSettings.selectedPreset == preset.name
            
            val updatedSettings = if (isCurrentlySelected) {
                // Deselect the preset - return to custom settings
                currentSettings.copy(
                    selectedPreset = "custom"
                    // Keep current brightness and color temperature as they are
                )
            } else {
                // Apply the new preset
                currentSettings.copy(
                    brightness = preset.brightness,
                    colorTemperature = preset.colorTemperature,
                    selectedPreset = preset.name
                )
            }
            
            settingsRepository.updateSettings(updatedSettings)
            
            // If Night Light is enabled and we applied a new preset, restart the overlay to apply changes
            if (!isCurrentlySelected && currentSettings.isEnabled) {
                com.nightlight.app.service.OverlayService.startService(context)
            }
        }
    }

    fun refreshPermissions() {
        checkPermissions()
    }

    fun getBrightnessPercentage(): Int {
        return (settings.value.brightness * 100).toInt()
    }

    fun getAvailablePresets(): List<NightLightPreset> {
        return NightLightPreset.DEFAULT_PRESETS
    }
}

data class MainUiState(
    val isLoading: Boolean = true,
    val hasOverlayPermission: Boolean = false,
    val hasWriteSettingsPermission: Boolean = false,
    val hasNotificationPermission: Boolean = false,
    val currentSettings: NightLightSettings = NightLightSettings(),
    val error: String? = null
)
