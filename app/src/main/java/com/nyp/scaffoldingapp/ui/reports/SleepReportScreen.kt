package com.nyp.scaffoldingapp.ui.reports

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nyp.scaffoldingapp.sleepData.sleepRecord

@Composable
fun UserScreen(
    modifier: Modifier = Modifier,
    viewModel: UserViewModel = viewModel()          // the same ViewModel survives rotation
) {
    // Subscribe: whenever the ViewModel sets a new state, this screen recomposes.
    val state by viewModel.state.collectAsState()

    Box(modifier.fillMaxSize().padding(24.dp)) {
        // "val current = state" is needed: Kotlin cannot smart-cast a delegated property.
        when (val current = state) {
            is UiState.Loading -> Skeleton()
            is UiState.Ready -> UserContent(current.user)
            is UiState.Failed -> ErrorMessage(current.message, onRetry = viewModel::load)
        }
    }
}

@Composable
private fun Skeleton() {
    Box(Modifier.height(20.dp).fillMaxWidth(0.6f).background(MaterialTheme.colorScheme.surfaceVariant))
}

@Composable
private fun UserContent(user: sleepRecord) {
    Text("Name: " + user.name, style = MaterialTheme.typography.bodyMedium)
    Text("Email: " + user.email, style = MaterialTheme.typography.bodyMedium)
    Text("City: " + user.city, style = MaterialTheme.typography.bodyMedium)
}

@Composable
private fun ErrorMessage(message: String, onRetry: () -> Unit) {
    // TODO 12: show the message, and a Retry button that calls onRetry.
    Text(message)

}