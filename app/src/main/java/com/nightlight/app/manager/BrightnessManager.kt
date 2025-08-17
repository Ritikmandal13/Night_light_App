package com.nightlight.app.manager

import android.content.Context
import android.os.Build
import android.provider.Settings
import android.view.WindowManager
import androidx.activity.ComponentActivity
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BrightnessManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    
    companion object {
        private const val MIN_BRIGHTNESS = 1
        private const val MAX_BRIGHTNESS = 255
    }

    /**
     * Check if the app has permission to modify system settings
     */
    fun canModifySettings(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            Settings.System.canWrite(context)
        } else {
            true // Permission not required on older versions
        }
    }

    /**
     * Get current system brightness (0-255)
     */
    fun getCurrentBrightness(): Int {
        return try {
            Settings.System.getInt(
                context.contentResolver,
                Settings.System.SCREEN_BRIGHTNESS
            )
        } catch (e: Settings.SettingNotFoundException) {
            128 // Default middle brightness
        }
    }

    /**
     * Set system brightness (0-255)
     */
    fun setSystemBrightness(brightness: Int) {
        if (!canModifySettings()) return
        
        val clampedBrightness = brightness.coerceIn(MIN_BRIGHTNESS, MAX_BRIGHTNESS)
        
        try {
            Settings.System.putInt(
                context.contentResolver,
                Settings.System.SCREEN_BRIGHTNESS,
                clampedBrightness
            )
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    /**
     * Set activity brightness (0.0 to 1.0)
     * This affects only the current activity window
     */
    fun setActivityBrightness(activity: ComponentActivity, brightness: Float) {
        val clampedBrightness = brightness.coerceIn(0.01f, 1.0f)
        
        val window = activity.window
        val layoutParams = window.attributes
        layoutParams.screenBrightness = clampedBrightness
        window.attributes = layoutParams
    }

    /**
     * Reset activity brightness to system default
     */
    fun resetActivityBrightness(activity: ComponentActivity) {
        val window = activity.window
        val layoutParams = window.attributes
        layoutParams.screenBrightness = WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE
        window.attributes = layoutParams
    }

    /**
     * Convert percentage (0-100) to system brightness value (1-255)
     */
    fun percentageToSystemBrightness(percentage: Float): Int {
        val clampedPercentage = percentage.coerceIn(0f, 100f)
        return (MIN_BRIGHTNESS + (clampedPercentage / 100f) * (MAX_BRIGHTNESS - MIN_BRIGHTNESS)).toInt()
    }

    /**
     * Convert system brightness (1-255) to percentage (0-100)
     */
    fun systemBrightnessToPercentage(brightness: Int): Float {
        val clampedBrightness = brightness.coerceIn(MIN_BRIGHTNESS, MAX_BRIGHTNESS)
        return ((clampedBrightness - MIN_BRIGHTNESS).toFloat() / (MAX_BRIGHTNESS - MIN_BRIGHTNESS)) * 100f
    }

    /**
     * Get automatic brightness setting status
     */
    fun isAutoBrightnessEnabled(): Boolean {
        return try {
            Settings.System.getInt(
                context.contentResolver,
                Settings.System.SCREEN_BRIGHTNESS_MODE
            ) == Settings.System.SCREEN_BRIGHTNESS_MODE_AUTOMATIC
        } catch (e: Settings.SettingNotFoundException) {
            false
        }
    }

    /**
     * Enable or disable automatic brightness
     */
    fun setAutoBrightness(enabled: Boolean) {
        if (!canModifySettings()) return
        
        try {
            Settings.System.putInt(
                context.contentResolver,
                Settings.System.SCREEN_BRIGHTNESS_MODE,
                if (enabled) Settings.System.SCREEN_BRIGHTNESS_MODE_AUTOMATIC
                else Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL
            )
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
