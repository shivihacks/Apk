package com.example.system

import android.view.Choreographer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.roundToInt

/**
 * Measures this application's own UI rendering frame rate safely via Choreographer.
 * Does not hook into or inspect other apps or games.
 */
class FrameRateMonitor {
    private val _currentFps = MutableStateFlow(0)
    val currentFps: StateFlow<Int> = _currentFps.asStateFlow()

    private val _isRunning = MutableStateFlow(false)
    val isRunning: StateFlow<Boolean> = _isRunning.asStateFlow()

    private val _frameSamples = MutableStateFlow<List<Int>>(emptyList())
    val frameSamples: StateFlow<List<Int>> = _frameSamples.asStateFlow()

    private var lastReportNs = 0L
    private var frameCount = 0

    private val callback = object : Choreographer.FrameCallback {
        override fun doFrame(frameTimeNanos: Long) {
            if (!_isRunning.value) return
            if (lastReportNs == 0L) {
                lastReportNs = frameTimeNanos
                frameCount = 0
            } else {
                frameCount++
                val elapsedNs = frameTimeNanos - lastReportNs
                if (elapsedNs >= 500_000_000L) {
                    val fps = ((frameCount * 1_000_000_000.0) / elapsedNs).roundToInt().coerceIn(0, 240)
                    _currentFps.value = fps
                    _frameSamples.value = (_frameSamples.value + fps).takeLast(24)
                    lastReportNs = frameTimeNanos
                    frameCount = 0
                }
            }
            Choreographer.getInstance().postFrameCallback(this)
        }
    }

    fun start() {
        if (_isRunning.value) return
        _isRunning.value = true
        lastReportNs = 0L
        frameCount = 0
        Choreographer.getInstance().postFrameCallback(callback)
    }

    fun stop() {
        _isRunning.value = false
        try {
            Choreographer.getInstance().removeFrameCallback(callback)
        } catch (_: Exception) {
        }
    }
}
