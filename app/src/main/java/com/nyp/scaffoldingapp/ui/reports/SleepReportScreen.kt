package com.nyp.scaffoldingapp.ui.reports

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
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
import com.nyp.scaffoldingapp.ui.tracker.DailySleepRecord
import java.text.SimpleDateFormat
import java.util.Locale


@Composable
fun SleepReportScreen(
    modifier: Modifier = Modifier,
    viewModel: SleepReportViewModel = viewModel(),          // the same ViewModel survives rotation
    dailySleepRecord: DailySleepRecord?
) {
    // Subscribe: whenever the ViewModel sets a new state, this screen recomposes.
    val state by viewModel.state.collectAsState()

    Box(modifier.fillMaxSize()) {
        // "val current = state" is needed: Kotlin cannot smart-cast a delegated property.
        when (val current = state) {
            is UiState.Loading ->  CircularProgressIndicator()
            is UiState.Ready -> SleepReportScreen(current.records, dailySleepRecord)
            is UiState.Failed -> ErrorMessage(current.message, onRetry = viewModel::load)
        }
    }
}

@Composable
private fun SleepReportScreen(
    records: List<SleepRecord>,
    dailySleepRecord: DailySleepRecord?) {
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
            )
            .padding(24.dp),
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
                    modifier = Modifier
                        .fillMaxWidth()
                        .offset(y = (-15).dp)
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

            HorizontalDivider(color = Color(0xFF201E28))
        }

        item() {
            Text(
                "Sleep Stages",
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFFC5C5D8),
                modifier = Modifier.fillMaxWidth()
            )

            WeeklySleepStagesChart(records)

            HorizontalDivider()
        }

        item() {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text(
                    "Daily Report",
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color(0xFFC5C5D8),
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    dailySleepRecord?.sleepDate ?: "No record",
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
                        dailySleepRecord?.let {
                            "${it.sleepDuration.inWholeHours}h ${it.sleepDuration.inWholeMinutes % 60}m"
                        } ?: "No record",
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
                            dailySleepRecord?.bedTime ?: "No record",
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
                            dailySleepRecord?.wakeTime ?: "No record",
                            style = MaterialTheme.typography.headlineSmall,
                            color = Color(0xFFC5C5D8),
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Sleep Quality",
                        color = Color(0xFFA5A5BC),
                    )
                    Text(
                        dailySleepRecord?.let { "${it.sleepQuality}% " } ?: "No record",
                        color = Color(0xFFC5C5D8),
                    )
                }
                LinearProgressIndicator(
                    progress = { dailySleepRecord?.let { it.sleepQuality/100f } ?: 0f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp),
                    color = Color(0xFF6599FF),
                    trackColor = Color(0xFF30303D),
                )

                HorizontalDivider(color = Color(0xFF201E28))

                Text(
                    "Sleep Analysis",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color(0xFFC5C5D8),
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Snoring", color = Color(0xFFA5A5BC))
                    Text(
                        dailySleepRecord?.let {"${it.sleepDuration.inWholeHours}h ${it.sleepDuration.inWholeMinutes % 60}m"}
                            ?: "No record"
                        , color = Color(0xFFC5C5D8)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Tossing & Turning", color = Color(0xFFA5A5BC))
                    Text(
                        dailySleepRecord?.let {"${it.tossingDuration.inWholeHours}h ${it.tossingDuration.inWholeMinutes % 60}m"}
                            ?: "No record"
                        , color = Color(0xFFC5C5D8)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Time until REM sleep", color = Color(0xFFA5A5BC))
                    Text(
                        dailySleepRecord?.let {"${it.timeUntilREM.inWholeHours}h ${it.timeUntilREM.inWholeMinutes % 60}m"}
                            ?: "No record",
                        color = Color(0xFFC5C5D8)
                    )
                }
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

@Composable
fun WeeklySleepStagesChart(records: List<SleepRecord>) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        val dateParser = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val dayFormatter = SimpleDateFormat("EEE", Locale.getDefault())

        records.forEach { record ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val date = dateParser.parse(record.date)

                Text(
                    text = date?.let { dayFormatter.format(it) } ?: "",
                    color = Color(0xFF85859C),
                    textAlign = TextAlign.Start,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.width(40.dp),
                )

                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                ) {
                    Box(
                        modifier = Modifier
                            .weight(record.sleepStages.rem.toFloat())
                            .fillMaxHeight()
                            .background(Color(0xFF6599FF))
                    )

                    Box(
                        modifier = Modifier
                            .weight(record.sleepStages.light.toFloat())
                            .fillMaxHeight()
                            .background(Color(0xFFA5A5BC))
                    )

                    Box(
                        modifier = Modifier
                            .weight(record.sleepStages.deep.toFloat())
                            .fillMaxHeight()
                            .background(Color(0xFF65D6A0))
                    )

                    Box(
                        modifier = Modifier
                            .weight((12 - record.duration).toFloat())
                            .fillMaxHeight()
                            .background(Color(0xFF292936))
                    )
                }
            }
        }

        Row(modifier = Modifier
            .fillMaxWidth()
            .height(35.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Spacer(modifier = Modifier.width(40.dp))

            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("0h",
                    color = Color(0xFF85859C),
                    style = MaterialTheme.typography.bodySmall
                )
                Text("3h",
                    color = Color(0xFF85859C),
                    style = MaterialTheme.typography.bodySmall
                )
                Text("6h",
                    color = Color(0xFF85859C),
                    style = MaterialTheme.typography.bodySmall
                )
                Text("9h",
                    color = Color(0xFF85859C),
                    style = MaterialTheme.typography.bodySmall
                )
                Text("12h",
                    color = Color(0xFF85859C),
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .background(Color(0xFF6599FF))
                )

                Spacer(modifier = Modifier.width(5.dp))

                Text(
                    text = "REM",
                    color = Color(0xFFC5C5D8),
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .background(Color(0xFFA5A5BC))
                )

                Spacer(modifier = Modifier.width(5.dp))

                Text(
                    text = "Light",
                    color = Color(0xFFC5C5D8),
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .background(Color(0xFF65D6A0))
                )

                Spacer(modifier = Modifier.width(5.dp))

                Text(
                    text = "Deep",
                    color = Color(0xFFC5C5D8),
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}