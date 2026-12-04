package com.nyp.scaffoldingapp.ui.reports

import com.nyp.scaffoldingapp.sleepData.SleepRecord

sealed interface UiState {
    object Loading : com.nyp.scaffoldingapp.ui.reports.UiState
    data class Ready(val records: List<SleepRecord?>) : com.nyp.scaffoldingapp.ui.reports.UiState
    data class Failed(val message: String) : com.nyp.scaffoldingapp.ui.reports.UiState
}