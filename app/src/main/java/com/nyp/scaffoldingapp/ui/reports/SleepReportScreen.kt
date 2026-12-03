package com.nyp.scaffoldingapp.ui.reports

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nyp.scaffoldingapp.sleepData.SleepRecord
import java.text.SimpleDateFormat
import java.util.Locale


@Composable
fun SleepReportScreen(
    modifier: Modifier = Modifier,
    viewModel: SleepReportViewModel = viewModel()          // the same ViewModel survives rotation
) {
    // Subscribe: whenever the ViewModel sets a new state, this screen recomposes.
    val state by viewModel.state.collectAsState()

    Box(modifier.fillMaxSize()) {
        // "val current = state" is needed: Kotlin cannot smart-cast a delegated property.
        when (val current = state) {
            is UiState.Loading ->  CircularProgressIndicator()
            is UiState.Ready -> SleepReportScreen(current.records)
            is UiState.Failed -> ErrorMessage(current.message, onRetry = viewModel::load)
        }
    }
}

@Composable
private fun SleepReportScreen(records: List<SleepRecord>) {

    LazyColumn (
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF191927),
                        Color(0xFF090910)
                    )
                )
            ).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {

        item {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text(
                    "Sleep Reports",
                    style = MaterialTheme.typography.headlineLarge,
                    color = Color(0xFF65D6A0),
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    "Weekly Report",
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color(0xFFC5C5D8),
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    "THIS WEEK",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFFA5A5BC),
                    modifier = Modifier.fillMaxWidth().offset(y = (-15).dp)
                )

                Row(horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(verticalArrangement = Arrangement.Center) {
                        Text(
                            "AVERAGE SLEEP",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFFA5A5BC),
                        )
                        val averageSleep = records.map { it.duration }.average()
                        val averageHours = averageSleep.toInt()
                        val averageMinutes = ((averageSleep - averageHours) * 60).toInt()

                        Text(
                            "${averageHours}h ${averageMinutes}m",
                            style = MaterialTheme.typography.headlineSmall,
                            color = Color(0xFFC5C5D8),
                        )
                    }

                    Column(verticalArrangement = Arrangement.Center) {
                        Text(
                            "GOAL REACHED",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFFA5A5BC),
                        )

                        val goalMet = records.filter { it.duration >= 7.5 }
                        val amount = goalMet.size

                        Text(
                            "${amount}/7",
                            style = MaterialTheme.typography.headlineSmall,
                            color = Color(0xFFC5C5D8),
                        )
                    }
                }

                Text(
                    "Sleep Duration",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFFC5C5D8),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        item() {
            WeeklySleepChart(records)
        }

        item() {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                HorizontalDivider(color = Color(0xFF201E28))

                Text(
                    "Daily Report",
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color(0xFFC5C5D8),
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    "Dec 3, 2026",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFFC5C5D8),
                    modifier = Modifier.fillMaxWidth()
                )

                Column(verticalArrangement = Arrangement.Center) {
                    Text(
                        "TOTAL SLEEP",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFFA5A5BC),
                    )
                    Text(
                        "4h 50m",
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color(0xFFC5C5D8),
                    )
                }

                Row(horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(verticalArrangement = Arrangement.Center) {
                        Text(
                            "BED TIME",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFFA5A5BC),
                        )
                        Text(
                            "11:15 PM",
                            style = MaterialTheme.typography.headlineSmall,
                            color = Color(0xFFC5C5D8),
                        )
                    }

                    Column(verticalArrangement = Arrangement.Center) {
                        Text(
                            "WAKE TIME",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFFA5A5BC),
                        )
                        Text(
                            "7:45 AM",
                            style = MaterialTheme.typography.headlineSmall,
                            color = Color(0xFFC5C5D8),
                        )
                    }
                }

                Text(
                    "Sleep Quality",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFFC5C5D8),
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    "100%",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFFA5A5BC),
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    "Daily Insight",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFFC5C5D8),
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    "Good Seell",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFC5C5D8),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun ErrorMessage(message: String, onRetry: () -> Unit) {
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(message)
        Button(onClick = onRetry) { Text("Retry") }
    }
}

@Composable
fun WeeklySleepChart(records: List<SleepRecord>) {
    Column(
        modifier = Modifier
        .fillMaxWidth()
        .padding(16.dp))
    {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.Bottom
        ) {
            Column( modifier = Modifier
                .fillMaxHeight()
                .width(35.dp)
                .padding(bottom = 8.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.End
            ) {
                Text("12h",
                    color = Color(0xFF85859C),
                    style = MaterialTheme.typography.bodySmall
                )
                Text("9h",
                    color = Color(0xFF85859C),
                    style = MaterialTheme.typography.bodySmall
                )
                Text("6h",
                    color = Color(0xFF85859C),
                    style = MaterialTheme.typography.bodySmall
                )
                Text("3h",
                    color = Color(0xFF85859C),
                    style = MaterialTheme.typography.bodySmall
                )
                Text("0h",
                    color = Color(0xFF85859C),
                    style = MaterialTheme.typography.bodySmall
                )
            }


            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.Bottom
                ) {
                    val dateParser = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                    val dayFormatter = SimpleDateFormat("EEE", Locale.getDefault())

                    records.forEach { record ->
                        Column(
                            modifier = Modifier.fillMaxHeight(),
                            verticalArrangement = Arrangement.Bottom,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(20.dp)
                                    .fillMaxHeight(
                                        (record.duration / 12.0).toFloat()
                                    )
                                    .background(Color(0xFF6599FF))
                            )

                            val date = dateParser.parse(record.date)

                            Text(
                                text = date?.let { dayFormatter.format(it) } ?: "",
                                color = Color(0xFFA5A5BC),
                                textAlign = TextAlign.Center,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }
        }

    }
}