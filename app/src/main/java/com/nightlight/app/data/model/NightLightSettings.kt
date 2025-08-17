package com.nightlight.app.data.model

data class NightLightSettings(
    val isEnabled: Boolean = false,
    val brightness: Float = 0.5f, // 0.0 to 1.0 (corresponds to 0-100%)
    val colorTemperature: Int = 3200, // 1000K to 6500K
    val selectedPreset: String = "custom"
)

data class NightLightPreset(
    val name: String,
    val brightness: Float,
    val colorTemperature: Int,
    val description: String
) {
    companion object {
        val DEFAULT_PRESETS = listOf(
            NightLightPreset(
                name = "Reading",
                brightness = 0.25f,
                colorTemperature = 2700,
                description = "Comfortable for reading"
            ),
            NightLightPreset(
                name = "Sleep",
                brightness = 0.01f,  // Ultra-low 1% brightness
                colorTemperature = 1800,
                description = "Ultra-dark for bedtime"
            ),
            NightLightPreset(
                name = "Gaming",
                brightness = 0.4f,
                colorTemperature = 4000,
                description = "Balanced for gaming"
            )
        )
    }
}
