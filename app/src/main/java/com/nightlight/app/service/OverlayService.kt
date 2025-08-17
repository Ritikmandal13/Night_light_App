package com.nightlight.app.service

import android.app.*
import android.content.Context
import android.content.Intent
import android.graphics.*
import android.graphics.drawable.ColorDrawable
import android.os.Build
import android.os.IBinder
import android.util.Log
import android.view.*
import android.widget.FrameLayout
import androidx.core.app.NotificationCompat
import com.nightlight.app.MainActivity
import com.nightlight.app.R
import com.nightlight.app.data.repository.SettingsRepository
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first
import javax.inject.Inject

@AndroidEntryPoint
class OverlayService : Service() {

    @Inject
    lateinit var settingsRepository: SettingsRepository

    private var windowManager: WindowManager? = null
    private var overlayView: View? = null
    private var currentBrightness: Float = 0.5f
    private var currentColorTemperature: Int = 3200
    private var isOverlayVisible = false

    private val serviceScope = CoroutineScope(Dispatchers.Main + SupervisorJob())

    companion object {
        private const val NOTIFICATION_ID = 1001
        private const val CHANNEL_ID = "night_light_channel"
        private const val TAG = "OverlayService"
        
        fun startService(context: Context) {
            val intent = Intent(context, OverlayService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }
        
        fun stopService(context: Context) {
            val intent = Intent(context, OverlayService::class.java)
            context.stopService(intent)
        }
    }

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        createNotificationChannel()
        startForeground(NOTIFICATION_ID, createNotification())
        
        // Get current settings immediately and then observe changes
        serviceScope.launch {
            // Get current settings first
            val currentSettings = settingsRepository.settingsFlow.first()
            currentBrightness = currentSettings.brightness
            currentColorTemperature = currentSettings.colorTemperature
            Log.d(TAG, "Service started - brightness: $currentBrightness, temperature: $currentColorTemperature")
            
            if (currentSettings.isEnabled) {
                showOverlay()
            }
            
            // Then observe ongoing changes
            settingsRepository.settingsFlow.collectLatest { settings ->
                Log.d(TAG, "Settings changed - enabled: ${settings.isEnabled}, brightness: ${settings.brightness}")
                if (settings.isEnabled) {
                    currentBrightness = settings.brightness
                    currentColorTemperature = settings.colorTemperature
                    showOverlay()
                } else {
                    hideOverlay()
                }
            }
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        super.onDestroy()
        hideOverlay()
        serviceScope.cancel()
    }

    private fun showOverlay() {
        if (isOverlayVisible) {
            updateOverlay()
            return
        }

        try {
            overlayView = createOverlayView()
            
            // Get actual screen dimensions including system bars
            val displayMetrics = android.util.DisplayMetrics()
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                val windowMetrics = windowManager?.currentWindowMetrics
                val bounds = windowMetrics?.bounds
                displayMetrics.widthPixels = bounds?.width() ?: 0
                displayMetrics.heightPixels = bounds?.height() ?: 0
            } else {
                @Suppress("DEPRECATION")
                windowManager?.defaultDisplay?.getRealMetrics(displayMetrics)
            }

            val layoutParams = WindowManager.LayoutParams(
                displayMetrics.widthPixels,
                displayMetrics.heightPixels,
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                } else {
                    @Suppress("DEPRECATION")
                    WindowManager.LayoutParams.TYPE_PHONE
                },
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                        WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                        WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                        WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS or
                        WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED or
                        WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH or
                        WindowManager.LayoutParams.FLAG_LAYOUT_INSET_DECOR or
                        WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS,
                PixelFormat.TRANSLUCENT
            )

            // Force absolute positioning to cover entire screen
            layoutParams.x = 0
            layoutParams.y = 0
            layoutParams.gravity = android.view.Gravity.TOP or android.view.Gravity.LEFT
            
            Log.d(TAG, "Creating overlay with dimensions: ${displayMetrics.widthPixels}x${displayMetrics.heightPixels}")
            
            windowManager?.addView(overlayView, layoutParams)
            isOverlayVisible = true
            
            Log.d(TAG, "Overlay successfully created and added to window manager")
            
        } catch (e: Exception) {
            Log.e(TAG, "Failed to create overlay with custom dimensions, trying fallback", e)
            
            // Fallback: Try with MATCH_PARENT
            try {
                val fallbackParams = WindowManager.LayoutParams(
                    WindowManager.LayoutParams.MATCH_PARENT,
                    WindowManager.LayoutParams.MATCH_PARENT,
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                    } else {
                        @Suppress("DEPRECATION")
                        WindowManager.LayoutParams.TYPE_PHONE
                    },
                    WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                            WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                            WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
                    PixelFormat.TRANSLUCENT
                )
                
                fallbackParams.x = 0
                fallbackParams.y = 0
                fallbackParams.gravity = android.view.Gravity.TOP or android.view.Gravity.LEFT
                
                windowManager?.addView(overlayView, fallbackParams)
                isOverlayVisible = true
                
                Log.d(TAG, "Fallback overlay created successfully")
                
            } catch (fallbackException: Exception) {
                Log.e(TAG, "Both overlay creation methods failed", fallbackException)
            }
        }
    }

    private fun hideOverlay() {
        if (isOverlayVisible && overlayView != null) {
            try {
                windowManager?.removeView(overlayView)
                overlayView = null
                isOverlayVisible = false
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun updateOverlay() {
        overlayView?.let { view ->
            val dimView = view.findViewById<View>(R.id.dim_overlay)
            val colorView = view.findViewById<View>(R.id.color_overlay)
            
            // Force views to fill entire overlay
            val layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
            dimView.layoutParams = layoutParams
            colorView.layoutParams = layoutParams
            
            // Enhanced ultra-low brightness - MUCH MORE INTENSE dimming
            // Convert brightness (0.01-1.0) to dimming alpha with exponential curve for better low-light control
            val dimmingStrength = 1.0f - currentBrightness
            
            // Use exponential curve to make low brightness settings much more effective
            val exponentialDimming = Math.pow(dimmingStrength.toDouble(), 0.5).toFloat()
            
            // Map to 2%-98% opacity range for maximum effectiveness
            val dimAlpha = (exponentialDimming * 0.98f * 255).toInt().coerceIn(5, 250)
            
            Log.d(TAG, "Ultra-dim overlay - brightness: $currentBrightness, exponential dimming: $exponentialDimming, dimAlpha: $dimAlpha")
            
            // Use pure black (#000000) for maximum darkness - no gray tint
            dimView.setBackgroundColor(Color.argb(dimAlpha, 0, 0, 0))
            
            // Only apply color temperature overlay if temperature is very warm (below 3000K)
            if (currentColorTemperature < 3000) {
                val colorFilter = createColorTemperatureFilter()
                colorView.background = colorFilter
            } else {
                // For normal/cool temperatures, use transparent background to avoid gray tint
                colorView.setBackgroundColor(Color.TRANSPARENT)
            }
            
            // Force layout update
            view.requestLayout()
        }
    }

    private fun createOverlayView(): View {
        val overlayView = LayoutInflater.from(this).inflate(R.layout.overlay_layout, null)
        updateOverlay()
        return overlayView
    }

    private fun createColorTemperatureFilter(): ColorDrawable {
        // Convert color temperature to RGB values
        val rgb = colorTemperatureToRGB(currentColorTemperature)
        
        // Ultra-minimal filter intensity - almost transparent to eliminate gray tint
        val intensity = when {
            currentColorTemperature <= 1500 -> 0.08f  // Very warm - minimal orange tint
            currentColorTemperature <= 2000 -> 0.06f  // Warm - barely visible
            currentColorTemperature <= 2500 -> 0.04f  // Slightly warm
            else -> 0.01f  // Almost transparent for normal temperatures
        }
        
        val alpha = (intensity * 255).toInt()
        
        // Enhanced warm color filtering - more orange/red tint, less gray
        val enhancedRed = (rgb[0] * 1.1f).toInt().coerceAtMost(255)
        val enhancedGreen = (rgb[1] * 0.9f).toInt()
        val reducedBlue = (rgb[2] * 0.7f).toInt()  // Reduce blue more for warmer effect
        
        return ColorDrawable(Color.argb(alpha, enhancedRed, enhancedGreen, reducedBlue))
    }

    private fun colorTemperatureToRGB(temperature: Int): IntArray {
        // Simplified color temperature to RGB conversion
        val temp = temperature / 100.0
        
        val red = when {
            temp <= 66 -> 255
            else -> {
                val r = 329.698727446 * Math.pow(temp - 60, -0.1332047592)
                r.coerceIn(0.0, 255.0).toInt()
            }
        }
        
        val green = when {
            temp <= 66 -> {
                val g = 99.4708025861 * Math.log(temp) - 161.1195681661
                g.coerceIn(0.0, 255.0).toInt()
            }
            else -> {
                val g = 288.1221695283 * Math.pow(temp - 60, -0.0755148492)
                g.coerceIn(0.0, 255.0).toInt()
            }
        }
        
        val blue = when {
            temp >= 66 -> 255
            temp <= 19 -> 0
            else -> {
                val b = 138.5177312231 * Math.log(temp - 10) - 305.0447927307
                b.coerceIn(0.0, 255.0).toInt()
            }
        }
        
        return intArrayOf(red, green, blue)
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Night Light Service",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Night Light overlay service"
                setShowBadge(false)
                enableLights(false)
                enableVibration(false)
                setSound(null, null)
            }
            
            val notificationManager = getSystemService(NotificationManager::class.java)
            notificationManager.createNotificationChannel(channel)
        }
    }

    private fun createNotification(): Notification {
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            this, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Night Light Active")
            .setContentText("Tap to adjust settings")
            .setSmallIcon(R.drawable.ic_night_light)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .setSilent(true)
            .setForegroundServiceBehavior(NotificationCompat.FOREGROUND_SERVICE_IMMEDIATE)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }
}
