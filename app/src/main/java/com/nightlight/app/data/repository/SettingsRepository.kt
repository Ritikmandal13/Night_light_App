package com.nightlight.app.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import com.nightlight.app.data.model.NightLightSettings
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "night_light_settings")

@Singleton
class SettingsRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private object PreferencesKeys {
        val IS_ENABLED = booleanPreferencesKey("is_enabled")
        val BRIGHTNESS = floatPreferencesKey("brightness")
        val COLOR_TEMPERATURE = intPreferencesKey("color_temperature")
        val SELECTED_PRESET = stringPreferencesKey("selected_preset")
    }

    val settingsFlow: Flow<NightLightSettings> = context.dataStore.data.map { preferences ->
        NightLightSettings(
            isEnabled = preferences[PreferencesKeys.IS_ENABLED] ?: false,
            brightness = preferences[PreferencesKeys.BRIGHTNESS] ?: 0.5f,
            colorTemperature = preferences[PreferencesKeys.COLOR_TEMPERATURE] ?: 3200,
            selectedPreset = preferences[PreferencesKeys.SELECTED_PRESET] ?: "custom"
        )
    }

    suspend fun updateSettings(settings: NightLightSettings) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.IS_ENABLED] = settings.isEnabled
            preferences[PreferencesKeys.BRIGHTNESS] = settings.brightness
            preferences[PreferencesKeys.COLOR_TEMPERATURE] = settings.colorTemperature
            preferences[PreferencesKeys.SELECTED_PRESET] = settings.selectedPreset
        }
    }

    suspend fun updateBrightness(brightness: Float) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.BRIGHTNESS] = brightness
        }
    }

    suspend fun updateColorTemperature(temperature: Int) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.COLOR_TEMPERATURE] = temperature
        }
    }

    suspend fun toggleEnabled() {
        context.dataStore.edit { preferences ->
            val currentState = preferences[PreferencesKeys.IS_ENABLED] ?: false
            preferences[PreferencesKeys.IS_ENABLED] = !currentState
        }
    }
}
