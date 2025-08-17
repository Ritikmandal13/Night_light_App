package com.nightlight.app.widget

import android.content.Context
import android.graphics.PixelFormat
import android.os.Build
import android.view.*
import android.widget.*
import androidx.core.content.ContextCompat
import com.nightlight.app.R
import com.nightlight.app.data.repository.SettingsRepository
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.collectLatest
import javax.inject.Inject
import javax.inject.Singleton

/**
 * FloatingWidget provides minimal overlay controls for quick access
 * Displays a small draggable widget with brightness control
 */
@Singleton
class FloatingWidget @Inject constructor(
    private val settingsRepository: SettingsRepository
) {
    private var windowManager: WindowManager? = null
    private var floatingView: View? = null
    private var isShowing = false
    private val widgetScope = CoroutineScope(Dispatchers.Main + SupervisorJob())

    fun show(context: Context) {
        if (isShowing) return

        windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
        
        val layoutParams = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            } else {
                @Suppress("DEPRECATION")
                WindowManager.LayoutParams.TYPE_PHONE
            },
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                    WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 100
            y = 100
        }

        floatingView = createFloatingView(context, layoutParams)
        
        try {
            windowManager?.addView(floatingView, layoutParams)
            isShowing = true
            observeSettings()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun hide() {
        if (isShowing && floatingView != null) {
            try {
                windowManager?.removeView(floatingView)
                floatingView = null
                isShowing = false
                widgetScope.cancel()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun createFloatingView(context: Context, layoutParams: WindowManager.LayoutParams): View {
        val inflater = LayoutInflater.from(context)
        val view = inflater.inflate(R.layout.floating_widget_layout, null)
        
        setupDragBehavior(view, layoutParams)
        setupControls(view)
        
        return view
    }

    private fun setupDragBehavior(view: View, layoutParams: WindowManager.LayoutParams) {
        var initialX = 0
        var initialY = 0
        var initialTouchX = 0f
        var initialTouchY = 0f

        view.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    initialX = layoutParams.x
                    initialY = layoutParams.y
                    initialTouchX = event.rawX
                    initialTouchY = event.rawY
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    layoutParams.x = initialX + (event.rawX - initialTouchX).toInt()
                    layoutParams.y = initialY + (event.rawY - initialTouchY).toInt()
                    windowManager?.updateViewLayout(view, layoutParams)
                    true
                }
                else -> false
            }
        }
    }

    private fun setupControls(view: View) {
        val toggleButton = view.findViewById<ImageButton>(R.id.toggle_button)
        val brightnessSeekBar = view.findViewById<SeekBar>(R.id.brightness_seekbar)
        val closeButton = view.findViewById<ImageButton>(R.id.close_button)

        // Toggle button
        toggleButton.setOnClickListener {
            widgetScope.launch {
                settingsRepository.toggleEnabled()
            }
        }

        // Brightness control
        brightnessSeekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                if (fromUser) {
                    val brightness = progress / 100f
                    widgetScope.launch {
                        settingsRepository.updateBrightness(brightness)
                    }
                }
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })

        // Close button
        closeButton.setOnClickListener {
            hide()
        }
    }

    private fun observeSettings() {
        widgetScope.launch {
            settingsRepository.settingsFlow.collectLatest { settings ->
                floatingView?.let { view ->
                    val toggleButton = view.findViewById<ImageButton>(R.id.toggle_button)
                    val brightnessSeekBar = view.findViewById<SeekBar>(R.id.brightness_seekbar)

                    // Update toggle button
                    val iconRes = if (settings.isEnabled) {
                        R.drawable.ic_night_light_on
                    } else {
                        R.drawable.ic_night_light_off
                    }
                    toggleButton.setImageResource(iconRes)

                    // Update brightness seekbar
                    val progress = (settings.brightness * 100).toInt()
                    if (brightnessSeekBar.progress != progress) {
                        brightnessSeekBar.progress = progress
                    }
                }
            }
        }
    }

    fun isVisible(): Boolean = isShowing
}
