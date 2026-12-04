package com.nyp.scaffoldingapp.ui.reports

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nyp.scaffoldingapp.sleepData.SleepRecord
import com.nyp.scaffoldingapp.ui.tracker.DailySleepRecord
import java.text.SimpleDateFormat
import java.util.Locale
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

@Composable
fun SleepReportScreen(
    modifier: Modifier = Modifier,
    viewModel: SleepReportViewModel = viewModel(),
    dailySleepRecord: DailySleepRecord?,
    isDarkMode: Boolean) {

    val backgroundTop = if (isDarkMode) Color(0xFF191927) else Color(0xFFFFFFFF)     // light: white
    val backgroundBottom = if (isDarkMode) Color(0xFF090910) else Color(0xFFE3F2FD)  // light: pale blue
    val greenColor = if (isDarkMode) Color(0xFF65D6A0) else Color(0xFF2E9E6B)        // light: deeper green, readable on white
    val blueColor = if (isDarkMode) Color(0xFF6599FF) else Color(0xFF4A80F0)         // light: deeper blue
    val textColor = if (isDarkMode) Color(0xFFC5C5D8) else Color(0xFF1F2A37)         // light: dark navy text
    val labelColor = if (isDarkMode) Color(0xFFA5A5BC) else Color(0xFF5C6B7A)        // light: grey-blue
    val dividerColor = if (isDarkMode) Color(0xFF201E28) else Color(0xFFC8E6D5)      // light: slightly deeper pale green
    val trackColor = if (isDarkMode) Color(0xFF30303D) else Color(0xFFE0F2E9)        // light: pale green

    val state by viewModel.state.collectAsState()

    LazyColumn (
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        backgroundTop,
                        backgroundBottom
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
                    color = greenColor,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    "Weekly Report",
                    style = MaterialTheme.typography.headlineSmall,
                    color = textColor,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    "THIS WEEK",
                    style = MaterialTheme.typography.bodyMedium,
                    color = labelColor,
                    modifier = Modifier
                        .fillMaxWidth()
                        .offset(y = (-15).dp)
                )
            }
        }

        item() {
            when (val current = state) {
                is UiState.Loading ->  CircularProgressIndicator()
                is UiState.Ready -> WeeklySleepReport(current.records, isDarkMode)
                is UiState.Failed -> ErrorMessage(current.message, isDarkMode, onRetry = viewModel::load)
            }
        }

        item() {
            HorizontalDivider()
        }

        item() {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text(
                    "Daily Report",
                    style = MaterialTheme.typography.headlineSmall,
                    color = textColor,
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    dailySleepRecord?.sleepDate ?: "No record",
                    style = MaterialTheme.typography.bodyMedium,
                    color = textColor,
                    modifier = Modifier.fillMaxWidth()
                )

                Column(verticalArrangement = Arrangement.Center) {
                    Text(
                        "TOTAL SLEEP",
                        style = MaterialTheme.typography.bodyMedium,
                        color = labelColor,
                    )
                    Text(
                        dailySleepRecord?.let {
                            "${it.sleepDuration.inWholeHours}h ${it.sleepDuration.inWholeMinutes % 60}m"
                        } ?: "No record",
                        style = MaterialTheme.typography.headlineSmall,
                        color = textColor,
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
                            color = labelColor,
                        )
                        Text(
                            dailySleepRecord?.bedTime ?: "No record",
                            style = MaterialTheme.typography.headlineSmall,
                            color = textColor,
                        )
                    }

                    Column(verticalArrangement = Arrangement.Center) {
                        Text(
                            "WAKE TIME",
                            style = MaterialTheme.typography.bodyMedium,
                            color = labelColor,
                        )
                        Text(
                            dailySleepRecord?.wakeTime ?: "No record",
                            style = MaterialTheme.typography.headlineSmall,
                            color = textColor,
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
                        color = labelColor,
                    )
                    Text(
                        dailySleepRecord?.let { "${it.sleepQuality}% " } ?: "No record",
                        color = textColor,
                    )
                }

                LinearProgressIndicator(
                    progress = { dailySleepRecord?.let { it.sleepQuality/100f } ?: 0f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp),
                    color = blueColor,
                    trackColor = trackColor,
                )

                HorizontalDivider(color = dividerColor)

                Text(
                    "Sleep Analysis",
                    style = MaterialTheme.typography.titleMedium,
                    color = textColor,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Snoring", color = labelColor)
                    Text(
                        dailySleepRecord?.let {"${it.snoringDuration.inWholeHours}h ${it.snoringDuration.inWholeMinutes % 60}m"}
                            ?: "No record"
                        , color = textColor
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Tossing & Turning", color = labelColor)
                    Text(
                        dailySleepRecord?.let {"${it.tossingDuration.inWholeHours}h ${it.tossingDuration.inWholeMinutes % 60}m"}
                            ?: "No record"
                        , color = textColor
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Time until REM sleep", color = labelColor)
                    Text(
                        dailySleepRecord?.let {"${it.timeUntilREM.inWholeHours}h ${it.timeUntilREM.inWholeMinutes % 60}m"}
                            ?: "No record",
                        color = textColor
                    )
                }
            }
        }
    }
}

@Composable
private fun ErrorMessage(message: String, isDarkMode: Boolean, onRetry: () -> Unit) {
    val blueColor = if (isDarkMode) Color(0xFF6599FF) else Color(0xFF4A80F0)         // light: deeper blue

    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(message)
        Button(
            onClick = onRetry,
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = blueColor
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Retry")
        }
    }
}

@Composable
fun WeeklySleepReport(records: List<SleepRecord?>, isDarkMode: Boolean) {
    val blueColor = if (isDarkMode) Color(0xFF6599FF) else Color(0xFF4A80F0)         // light: deeper blue
    val labelColor = if (isDarkMode) Color(0xFFA5A5BC) else Color(0xFF5C6B7A)        // light: grey-blue
    val faintColor = if (isDarkMode) Color(0xFF85859C) else Color(0xFF7A8794)        // light: soft grey
    val textColor = if (isDarkMode) Color(0xFFC5C5D8) else Color(0xFF1F2A37)         // light: dark navy text
    val dividerColor = if (isDarkMode) Color(0xFF201E28) else Color(0xFFC8E6D5)      // light: slightly deeper pale green

    var animateBars by remember { mutableStateOf(false) }

    LaunchedEffect(records) {
        animateBars = true
    }

    if (records.isEmpty()) {
        Text(
            "No sleep records available.",
            style = MaterialTheme.typography.bodyMedium,
            color = textColor,
            modifier = Modifier.fillMaxWidth()
        )
    }
    else {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            val availableRecords = records.filterNotNull()

            Row(horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(verticalArrangement = Arrangement.Center) {
                    Text(
                        "AVERAGE SLEEP",
                        style = MaterialTheme.typography.bodyMedium,
                        color = labelColor,
                    )
                    val averageSleep = if (availableRecords.isNotEmpty()) {
                        availableRecords.map { it.duration }.average()
                    }
                    else {
                        0.0
                    }

                    val averageHours = averageSleep.toInt()
                    val averageMinutes = ((averageSleep - averageHours) * 60).toInt()

                    Text(
                        "${averageHours}h ${averageMinutes}m",
                        style = MaterialTheme.typography.headlineSmall,
                        color = textColor,
                    )
                }

                Column(verticalArrangement = Arrangement.Center) {
                    Text(
                        "GOAL REACHED",
                        style = MaterialTheme.typography.bodyMedium,
                        color = labelColor,
                    )

                    val goalMet = availableRecords.filter { it.duration >= 7.5 }
                    val amount = goalMet.size

                    Text(
                        "${amount}/7",
                        style = MaterialTheme.typography.headlineSmall,
                        color = textColor,
                    )
                }
            }

            Text(
                "Sleep Duration",
                style = MaterialTheme.typography.bodyMedium,
                color = textColor,
                modifier = Modifier.fillMaxWidth()
            )
        }

        WeeklySleepDurationChart(records, isDarkMode, animateBars)

        HorizontalDivider(color = dividerColor)

        Text(
            "Sleep Stages",
            style = MaterialTheme.typography.bodyMedium,
            color = textColor,
            modifier = Modifier.fillMaxWidth()
        )

        WeeklySleepStagesChart(records, isDarkMode, animateBars)
    }
}

@Composable
fun WeeklySleepDurationChart(records: List<SleepRecord?>, isDarkMode: Boolean, animateBars: Boolean) {
    val blueColor = if (isDarkMode) Color(0xFF6599FF) else Color(0xFF4A80F0)         // light: deeper blue
    val labelColor = if (isDarkMode) Color(0xFFA5A5BC) else Color(0xFF5C6B7A)        // light: grey-blue
    val faintColor = if (isDarkMode) Color(0xFF85859C) else Color(0xFF7A8794)        // light: soft grey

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
                    color = faintColor,
                    style = MaterialTheme.typography.bodySmall
                )
                Text("9h",
                    color = faintColor,
                    style = MaterialTheme.typography.bodySmall
                )
                Text("6h",
                    color = faintColor,
                    style = MaterialTheme.typography.bodySmall
                )
                Text("3h",
                    color = faintColor,
                    style = MaterialTheme.typography.bodySmall
                )
                Text("0h",
                    color = faintColor,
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

                    val weekDays = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")

                    records.forEachIndexed { index, record ->
                        Column(
                            modifier = Modifier.fillMaxHeight(),
                            verticalArrangement = Arrangement.Bottom,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            if (record != null) {
                                val animatedDuration by animateFloatAsState(
                                    targetValue = if (animateBars) (record.duration / 12.0).toFloat() else 0f,
                                    animationSpec = tween(durationMillis = 800),
                                )

                                Box(
                                    modifier = Modifier
                                        .width(20.dp)
                                        .fillMaxHeight(animatedDuration)
                                        .background(blueColor)
                                )
                            } else {
                                Spacer(
                                    modifier = Modifier
                                        .width(20.dp)
                                        .fillMaxHeight(0f)
                                )
                            }

                            val date = record?.let { dateParser.parse(it.date) }

                            Text(
                                text = weekDays[index],
                                color = labelColor,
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
fun WeeklySleepStagesChart(records: List<SleepRecord?>, isDarkMode: Boolean, animateBars: Boolean) {
    val greenColor = if (isDarkMode) Color(0xFF65D6A0) else Color(0xFF2E9E6B)        // light: deeper green
    val blueColor = if (isDarkMode) Color(0xFF6599FF) else Color(0xFF4A80F0)         // light: deeper blue
    val textColor = if (isDarkMode) Color(0xFFC5C5D8) else Color(0xFF1F2A37)         // light: dark navy text
    val labelColor = if (isDarkMode) Color(0xFFA5A5BC) else Color(0xFF5C6B7A)        // light: grey-blue
    val faintColor = if (isDarkMode) Color(0xFF85859C) else Color(0xFF7A8794)        // light: soft grey
    val emptyColor = if (isDarkMode) Color(0xFF292936) else Color(0xFFE8EEF2)        // light: very pale grey

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        val dateParser = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val dayFormatter = SimpleDateFormat("EEE", Locale.getDefault())

        val weekDays = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")

        records.forEachIndexed { index, record ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = weekDays[index],
                    color = faintColor,
                    textAlign = TextAlign.Start,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.width(40.dp),
                )

                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                ) {
                    if (record != null) {
                        val animatedREM by animateFloatAsState(
                            targetValue = if (animateBars) record.sleepStages.rem.toFloat() else 0f,
                            animationSpec = tween(800)
                        )
                        Box(
                            modifier = Modifier
                                .weight(animatedREM.coerceAtLeast(0.001f))
                                .fillMaxHeight()
                                .background(blueColor)
                        )

                        val animatedLight by animateFloatAsState(
                            targetValue = if (animateBars) record.sleepStages.light.toFloat() else 0f,
                            animationSpec = tween(800)
                        )
                        Box(
                            modifier = Modifier
                                .weight(animatedLight.coerceAtLeast(0.001f))
                                .fillMaxHeight()
                                .background(labelColor)
                        )

                        val animatedDeep by animateFloatAsState(
                            targetValue = if (animateBars) record.sleepStages.deep.toFloat() else 0f,
                            animationSpec = tween(800)
                        )
                        Box(
                            modifier = Modifier
                                .weight(animatedDeep.coerceAtLeast(0.001f))
                                .fillMaxHeight()
                                .background(greenColor)
                        )

                        val animatedEmpty by animateFloatAsState(
                            targetValue = if (animateBars) (12 - record.duration).toFloat() else 12f,
                            animationSpec = tween(800)
                        )
                        Box(
                            modifier = Modifier
                                .weight(animatedEmpty.coerceAtMost(12f))
                                .fillMaxHeight()
                                .background(emptyColor)
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(emptyColor)
                        )
                    }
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
                    color = faintColor,
                    style = MaterialTheme.typography.bodySmall
                )
                Text("3h",
                    color = faintColor,
                    style = MaterialTheme.typography.bodySmall
                )
                Text("6h",
                    color = faintColor,
                    style = MaterialTheme.typography.bodySmall
                )
                Text("9h",
                    color = faintColor,
                    style = MaterialTheme.typography.bodySmall
                )
                Text("12h",
                    color = faintColor,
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
                        .background(blueColor)
                )

                Spacer(modifier = Modifier.width(5.dp))

                Text(
                    text = "REM",
                    color = textColor,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .background(labelColor)
                )

                Spacer(modifier = Modifier.width(5.dp))

                Text(
                    text = "Light",
                    color = textColor,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .background(greenColor)
                )

                Spacer(modifier = Modifier.width(5.dp))

                Text(
                    text = "Deep",
                    color = textColor,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}