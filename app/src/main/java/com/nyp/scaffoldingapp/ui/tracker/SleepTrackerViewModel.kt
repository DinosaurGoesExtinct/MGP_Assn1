package com.nyp.scaffoldingapp.ui.tracker

import androidx.lifecycle.ViewModel
import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.hours
import kotlin.time.TimeMark
import kotlin.time.TimeSource
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.random.Random

class SleepTrackerViewModel : ViewModel() {
    private val timeSource: TimeSource = TimeSource.Monotonic
    private var startMark: TimeMark? = null
    private var accumulatedTime: Duration = Duration.ZERO

    var dailySleepRecord by mutableStateOf<DailySleepRecord?>(null)
        private set

    var bedTime by mutableStateOf("")
        private set

    var wakeTime by mutableStateOf("")
        private set

    var speed by mutableIntStateOf(1) //compose state so buttom label updates the moment it changes
        private set

    //analysis card. if true = show results card
    var showAnalysis by mutableStateOf(false)
        private set

    val isRunning: Boolean
    get() = startMark != null

    val elapsed: Duration
    get() = accumulatedTime + (startMark?.elapsedNow() ?: Duration.ZERO) * speed //running part now miltiplied by speed

    fun start() {
        if (!isRunning) {
            if (bedTime.isEmpty()) {
                val timeFormat = SimpleDateFormat("hh:mm a", Locale.getDefault())
                bedTime = timeFormat.format(Date())
            }

            startMark = timeSource.markNow()
        }
    }

    fun pause() {
        startMark?.let {
            accumulatedTime += it.elapsedNow() * speed //save at the current speed
            startMark = null
            showAnalysis = true //show results when u stop
        }
    }

    fun reset() {
        startMark = null
        accumulatedTime = Duration.ZERO
        showAnalysis = false //hide results when reset
    }

    fun saveSleepDuration() {
        if (bedTime.isEmpty() || elapsed <= Duration.ZERO) {
            return
        }

        val dateFormatter = SimpleDateFormat("MMMM d, yyyy", Locale.getDefault())
        val timeFormat = SimpleDateFormat("hh:mm a", Locale.getDefault())
        val bedDate = timeFormat.parse(bedTime)

        if (bedDate != null) {
            wakeTime = timeFormat.format(
                Date(bedDate.time + elapsed.inWholeMilliseconds)
            )
        }

        dailySleepRecord = DailySleepRecord(
            sleepDate = dateFormatter.format(Date()),
            sleepDuration = elapsed,
            bedTime = bedTime,
            wakeTime = wakeTime,
            sleepQuality = ((elapsed / 8.hours) * 100).toInt().coerceIn(0, 100),
            snoringDuration = (elapsed.inWholeMinutes * Random.nextDouble(0.05, 0.20)).toInt().minutes,
            tossingDuration = (elapsed.inWholeMinutes * Random.nextDouble(0.02, 0.10)).toInt().minutes,
            timeUntilREM = (elapsed.inWholeMinutes * Random.nextDouble(0.15, 0.30)).toLong().minutes
        )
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