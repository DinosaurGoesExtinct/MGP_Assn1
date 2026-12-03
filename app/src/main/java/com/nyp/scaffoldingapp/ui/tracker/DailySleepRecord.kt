package com.nyp.scaffoldingapp.ui.tracker

import kotlin.time.Duration

data class DailySleepRecord(
    val sleepDate: String,
    val sleepDuration: Duration,
    val bedTime: String,
    val wakeTime: String,
    val sleepQuality: Int,
    val snoringDuration: Duration,
    val tossingDuration: Duration,
    val timeUntilREM: Duration
)