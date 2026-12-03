package com.nyp.scaffoldingapp.ui.tracker

import androidx.lifecycle.ViewModel
import kotlin.time.Duration
import kotlin.time.TimeMark
import kotlin.time.TimeSource
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue

class SleepTrackerViewModel : ViewModel() {
    private val timeSource: TimeSource = TimeSource.Monotonic
    private var startMark: TimeMark? = null
    private var accumulatedTime: Duration = Duration.ZERO

    var speed by mutableIntStateOf(1) //compose state so buttom label updates the moment it changes
        private set

    val isRunning: Boolean
    get() = startMark != null

    val elapsed: Duration
    get() = accumulatedTime + (startMark?.elapsedNow() ?: Duration.ZERO) * speed //running part now miltiplied by speed

    fun start() {
        if (!isRunning) {
            startMark = timeSource.markNow()
        }
    }

    fun pause() {
        startMark?.let {
            accumulatedTime += it.elapsedNow() * speed //save at the current speed
            startMark = null
        }
    }

    fun reset() {
        startMark = null
        accumulatedTime = Duration.ZERO
    }

    //switch between normal speed and 600x speed
    fun toggleSpeed() {
        //when running, saves the time at the old speed then restart the count
        startMark?.let {
            accumulatedTime += it.elapsedNow() * speed
            startMark = timeSource.markNow()
        }
        speed = if (speed == 1) 600 else 1
    }

}