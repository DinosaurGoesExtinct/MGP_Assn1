package com.nyp.scaffoldingapp.ui.tracker

import androidx.lifecycle.ViewModel
import kotlin.time.Duration
import kotlin.time.TimeMark
import kotlin.time.TimeSource

class SleepTrackerViewModel : ViewModel() {
    private val timeSource: TimeSource = TimeSource.Monotonic
    private var startMark: TimeMark? = null
    private var accumulatedTime: Duration = Duration.ZERO

    val isRunning: Boolean
    get() = startMark != null

    val elapsed: Duration
    get() = accumulatedTime + (startMark?.elapsedNow() ?: Duration.ZERO)

    fun start() {
        if (!isRunning) {
            startMark = timeSource.markNow()
        }
    }

    fun pause() {
        startMark?.let {
            accumulatedTime += it.elapsedNow()
            startMark = null
        }
    }

    fun reset() {
        startMark = null
        accumulatedTime = Duration.ZERO
    }
}