package com.nightlight.app.filter

import android.graphics.*
import android.graphics.drawable.ColorDrawable
import androidx.annotation.ColorInt
import kotlin.math.*

/**
 * ColorTemperatureFilter provides blue light filtering functionality
 * Converts color temperature values to RGB filters for screen overlay
 */
class ColorTemperatureFilter {

    companion object {
        private const val MIN_TEMPERATURE = 1000
        private const val MAX_TEMPERATURE = 6500
        private const val DAYLIGHT_TEMPERATURE = 6500
    }

    /**
     * Create a color filter matrix for the given color temperature
     * @param temperature Color temperature in Kelvin (1000-6500K)
     * @return ColorMatrix for applying the filter
     */
    fun createColorMatrix(temperature: Int): ColorMatrix {
        val clampedTemp = temperature.coerceIn(MIN_TEMPERATURE, MAX_TEMPERATURE)
        val rgb = colorTemperatureToRGB(clampedTemp)
        
        // Calculate filter strength based on how warm the temperature is
        val warmthFactor = calculateWarmthFactor(clampedTemp)
        
        // Create color matrix that reduces blue light
        val matrix = ColorMatrix()
        
        // Apply RGB scaling based on color temperature
        val scaleMatrix = ColorMatrix(floatArrayOf(
            rgb[0] / 255f * warmthFactor, 0f, 0f, 0f, 0f,  // Red channel
            0f, rgb[1] / 255f * warmthFactor, 0f, 0f, 0f,  // Green channel
            0f, 0f, rgb[2] / 255f * (1f - warmthFactor * 0.5f), 0f, 0f,  // Blue channel (reduced)
            0f, 0f, 0f, 1f, 0f   // Alpha channel
        ))
        
        matrix.postConcat(scaleMatrix)
        return matrix
    }

    /**
     * Create a color filter drawable for overlay
     * @param temperature Color temperature in Kelvin
     * @return ColorDrawable with appropriate filter
     */
    fun createOverlayColor(temperature: Int): ColorDrawable {
        val rgb = colorTemperatureToRGB(temperature)
        val warmthFactor = calculateWarmthFactor(temperature)
        
        // Calculate overlay opacity based on temperature
        val alpha = (warmthFactor * 0.3f * 255).toInt().coerceIn(0, 255)
        
        @ColorInt
        val overlayColor = Color.argb(alpha, rgb[0], rgb[1], rgb[2])
        
        return ColorDrawable(overlayColor)
    }

    /**
     * Convert color temperature to RGB values
     * Based on Tanner Helland's algorithm
     */
    private fun colorTemperatureToRGB(temperature: Int): IntArray {
        val temp = temperature / 100.0
        
        val red = when {
            temp <= 66 -> 255
            else -> {
                val r = 329.698727446 * (temp - 60).pow(-0.1332047592)
                r.coerceIn(0.0, 255.0).toInt()
            }
        }
        
        val green = when {
            temp <= 66 -> {
                val g = 99.4708025861 * ln(temp) - 161.1195681661
                g.coerceIn(0.0, 255.0).toInt()
            }
            else -> {
                val g = 288.1221695283 * (temp - 60).pow(-0.0755148492)
                g.coerceIn(0.0, 255.0).toInt()
            }
        }
        
        val blue = when {
            temp >= 66 -> 255
            temp <= 19 -> 0
            else -> {
                val b = 138.5177312231 * ln(temp - 10) - 305.0447927307
                b.coerceIn(0.0, 255.0).toInt()
            }
        }
        
        return intArrayOf(red, green, blue)
    }

    /**
     * Calculate warmth factor (0.0 = cool, 1.0 = warm)
     */
    private fun calculateWarmthFactor(temperature: Int): Float {
        return when {
            temperature <= 2000 -> 1.0f
            temperature <= 3000 -> 0.8f
            temperature <= 4000 -> 0.6f
            temperature <= 5000 -> 0.4f
            temperature <= 6000 -> 0.2f
            else -> 0.1f
        }
    }

    /**
     * Get recommended color temperature based on time of day
     * @param hour Hour of day (0-23)
     * @return Recommended color temperature in Kelvin
     */
    fun getRecommendedTemperature(hour: Int): Int {
        return when (hour) {
            in 6..8 -> 4000   // Morning
            in 9..16 -> 6500  // Day
            in 17..19 -> 4000 // Evening
            in 20..22 -> 2700 // Night
            else -> 1800      // Late night/early morning
        }
    }

    /**
     * Create a gradual transition between two temperatures
     * @param fromTemp Starting temperature
     * @param toTemp Target temperature
     * @param progress Transition progress (0.0 to 1.0)
     * @return Interpolated temperature
     */
    fun interpolateTemperature(fromTemp: Int, toTemp: Int, progress: Float): Int {
        val clampedProgress = progress.coerceIn(0f, 1f)
        return (fromTemp + (toTemp - fromTemp) * clampedProgress).toInt()
    }

    /**
     * Get color temperature description
     */
    fun getTemperatureDescription(temperature: Int): String {
        return when {
            temperature <= 1500 -> "Candlelight"
            temperature <= 2000 -> "Very Warm"
            temperature <= 2700 -> "Warm"
            temperature <= 3000 -> "Soft White"
            temperature <= 4000 -> "Cool White"
            temperature <= 5000 -> "Daylight"
            temperature <= 6000 -> "Cool Daylight"
            else -> "Blue Sky"
        }
    }
}
