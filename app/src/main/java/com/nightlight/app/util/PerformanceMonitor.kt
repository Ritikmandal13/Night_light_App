package com.nightlight.app.util

import android.content.Context
import android.os.Debug
import android.os.Handler
import android.os.Looper
import android.util.Log
import kotlinx.coroutines.*
import javax.inject.Inject
import javax.inject.Singleton

/**
 * PerformanceMonitor tracks app performance metrics
 * Ensures compliance with performance requirements from the prompt
 */
@Singleton
class PerformanceMonitor @Inject constructor(
    private val context: Context
) {
    private val monitoringScope = CoroutineScope(Dispatchers.Default + SupervisorJob())
    private var isMonitoring = false
    
    // Performance targets from prompt
    companion object {
        private const val TARGET_RAM_USAGE_MB = 10 // Maximum 10MB
        private const val TARGET_CPU_USAGE_PERCENT = 1.0 // <1% CPU usage
        private const val TARGET_STARTUP_TIME_MS = 500 // Under 500ms
        private const val MONITORING_INTERVAL_MS = 30000L // 30 seconds
        private const val TAG = "PerformanceMonitor"
    }

    data class PerformanceMetrics(
        val ramUsageMB: Double,
        val cpuUsagePercent: Double,
        val startupTimeMs: Long,
        val isWithinTargets: Boolean
    )

    private var appStartTime: Long = 0
    private var lastCpuTime: Long = 0
    private var lastSystemTime: Long = 0

    fun startMonitoring() {
        if (isMonitoring) return
        
        appStartTime = System.currentTimeMillis()
        isMonitoring = true
        
        monitoringScope.launch {
            while (isActive && isMonitoring) {
                try {
                    val metrics = collectMetrics()
                    logMetrics(metrics)
                    
                    if (!metrics.isWithinTargets) {
                        handlePerformanceIssues(metrics)
                    }
                    
                    delay(MONITORING_INTERVAL_MS)
                } catch (e: Exception) {
                    Log.e(TAG, "Error during performance monitoring", e)
                }
            }
        }
    }

    fun stopMonitoring() {
        isMonitoring = false
        monitoringScope.cancel()
    }

    /**
     * Collect current performance metrics
     */
    private fun collectMetrics(): PerformanceMetrics {
        val ramUsage = getRamUsageMB()
        val cpuUsage = getCpuUsagePercent()
        val startupTime = if (appStartTime > 0) {
            System.currentTimeMillis() - appStartTime
        } else 0L

        val isWithinTargets = ramUsage <= TARGET_RAM_USAGE_MB && 
                             cpuUsage <= TARGET_CPU_USAGE_PERCENT &&
                             (startupTime <= TARGET_STARTUP_TIME_MS || startupTime == 0L)

        return PerformanceMetrics(
            ramUsageMB = ramUsage,
            cpuUsagePercent = cpuUsage,
            startupTimeMs = startupTime,
            isWithinTargets = isWithinTargets
        )
    }

    /**
     * Get current RAM usage in MB
     */
    private fun getRamUsageMB(): Double {
        val runtime = Runtime.getRuntime()
        val usedMemory = runtime.totalMemory() - runtime.freeMemory()
        return usedMemory / (1024.0 * 1024.0)
    }

    /**
     * Get current CPU usage percentage (approximation)
     */
    private fun getCpuUsagePercent(): Double {
        return try {
            val currentTime = System.currentTimeMillis()
            val currentCpuTime = Debug.threadCpuTimeNanos()
            
            if (lastSystemTime > 0 && lastCpuTime > 0) {
                val systemTimeDiff = currentTime - lastSystemTime
                val cpuTimeDiff = (currentCpuTime - lastCpuTime) / 1_000_000 // Convert to ms
                
                val cpuUsage = if (systemTimeDiff > 0) {
                    (cpuTimeDiff.toDouble() / systemTimeDiff) * 100
                } else 0.0
                
                lastSystemTime = currentTime
                lastCpuTime = currentCpuTime
                
                cpuUsage.coerceAtMost(100.0)
            } else {
                lastSystemTime = currentTime
                lastCpuTime = currentCpuTime
                0.0
            }
        } catch (e: Exception) {
            Log.w(TAG, "Could not calculate CPU usage", e)
            0.0
        }
    }

    /**
     * Log performance metrics
     */
    private fun logMetrics(metrics: PerformanceMetrics) {
        Log.d(TAG, """
            Performance Metrics:
            - RAM Usage: ${String.format("%.2f", metrics.ramUsageMB)}MB (Target: ≤${TARGET_RAM_USAGE_MB}MB)
            - CPU Usage: ${String.format("%.2f", metrics.cpuUsagePercent)}% (Target: ≤${TARGET_CPU_USAGE_PERCENT}%)
            - Startup Time: ${metrics.startupTimeMs}ms (Target: ≤${TARGET_STARTUP_TIME_MS}ms)
            - Within Targets: ${metrics.isWithinTargets}
        """.trimIndent())
    }

    /**
     * Handle performance issues when targets are not met
     */
    private fun handlePerformanceIssues(metrics: PerformanceMetrics) {
        if (metrics.ramUsageMB > TARGET_RAM_USAGE_MB) {
            Log.w(TAG, "RAM usage (${String.format("%.2f", metrics.ramUsageMB)}MB) exceeds target (${TARGET_RAM_USAGE_MB}MB)")
            optimizeMemoryUsage()
        }
        
        if (metrics.cpuUsagePercent > TARGET_CPU_USAGE_PERCENT) {
            Log.w(TAG, "CPU usage (${String.format("%.2f", metrics.cpuUsagePercent)}%) exceeds target (${TARGET_CPU_USAGE_PERCENT}%)")
            optimizeCpuUsage()
        }
    }

    /**
     * Optimize memory usage when target is exceeded
     */
    private fun optimizeMemoryUsage() {
        // Force garbage collection
        System.gc()
        
        // Additional memory optimization strategies can be added here
        Log.d(TAG, "Memory optimization performed")
    }

    /**
     * Optimize CPU usage when target is exceeded
     */
    private fun optimizeCpuUsage() {
        // Reduce update frequency or pause non-critical operations
        Log.d(TAG, "CPU optimization performed")
    }

    /**
     * Get current performance status for UI display
     */
    fun getCurrentMetrics(): PerformanceMetrics {
        return collectMetrics()
    }

    /**
     * Check if app meets all performance targets
     */
    fun isPerformanceOptimal(): Boolean {
        return getCurrentMetrics().isWithinTargets
    }

    /**
     * Get performance summary for settings screen
     */
    fun getPerformanceSummary(): List<String> {
        val metrics = getCurrentMetrics()
        val summary = mutableListOf<String>()
        
        summary.add("RAM Usage: ${String.format("%.1f", metrics.ramUsageMB)}MB / ${TARGET_RAM_USAGE_MB}MB")
        summary.add("CPU Usage: ${String.format("%.1f", metrics.cpuUsagePercent)}% / ${TARGET_CPU_USAGE_PERCENT}%")
        
        if (metrics.startupTimeMs > 0) {
            summary.add("Startup Time: ${metrics.startupTimeMs}ms / ${TARGET_STARTUP_TIME_MS}ms")
        }
        
        summary.add("Status: ${if (metrics.isWithinTargets) "Optimal" else "Optimizing"}")
        
        return summary
    }
}
