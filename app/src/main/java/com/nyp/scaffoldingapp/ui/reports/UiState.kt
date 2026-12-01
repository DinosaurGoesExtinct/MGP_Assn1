package com.nyp.scaffoldingapp.ui.reports

import com.nyp.scaffoldingapp.sleepData.sleepRecord

sealed interface UiState {
    object Loading : com.nyp.scaffoldingapp.ui.reports.UiState
    data class Ready(val user: sleepRecord) : com.nyp.scaffoldingapp.ui.reports.UiState
    data class Failed(val message: String) : com.nyp.scaffoldingapp.ui.reports.UiState
}