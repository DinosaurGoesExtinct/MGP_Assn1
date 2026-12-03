package com.nyp.scaffoldingapp.sleepData

data class SleepRecord(
    var date: String,
    var sleepTime: String,
    var wakeTime: String,
    var duration: Double,
    var quality: Int,
    var sleepStages: SleepStages
)

data class SleepStages(
    var rem: Double,
    var light: Double,
    var deep: Double
)