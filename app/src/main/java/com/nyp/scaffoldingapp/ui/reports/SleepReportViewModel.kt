package com.nyp.scaffoldingapp.ui.reports

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nyp.scaffoldingapp.sleepData.SleepAPI
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.io.IOException

class SleepReportViewModel : ViewModel() {

    // Private and mutable inside; public and read-only outside.
    private val _state = MutableStateFlow<UiState>(UiState.Loading)
    val state: StateFlow<UiState> = _state

    init {load()}

    fun load() {
        viewModelScope.launch {
            _state.value = UiState.Loading
            try {
                _state.value = UiState.Ready(SleepAPI.fetchSleepRecords())
            }
            catch (e: SocketTimeoutException) {
                _state.value = UiState.Failed("Server took too long to respond. Please try again.")
            }
            catch (e: UnknownHostException) {
                _state.value = UiState.Failed("No internet connection. Please check your connection.")
            }
            catch (e: IOException) {
                _state.value = UiState.Failed("Unable to communicate with the server. Please try again.")
            }
            catch (e: Exception) {
                _state.value = UiState.Failed("Could not reach the server. Please try again.")
            }
        }
    }
}
