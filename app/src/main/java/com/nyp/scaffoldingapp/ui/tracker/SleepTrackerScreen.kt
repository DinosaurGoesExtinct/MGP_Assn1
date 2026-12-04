package com.nyp.scaffoldingapp.ui.tracker

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.background
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.graphics.Brush
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.delay
import androidx.compose.ui.graphics.Color


//8 hours max in seconds. A full circle = 8 hours of sleeo
private const val SLEEP_GOAL_SECONDS = 8 * 60 * 60


@Composable
fun SleepTrackerScreen(
    isDarkMode: Boolean,
    viewModel: SleepTrackerViewModel = viewModel()
) {
    val backgroundTop = if (isDarkMode) Color(0xFF191927) else Color(0xFFFFFFFF)     // light: white
    val backgroundBottom = if (isDarkMode) Color(0xFF090910) else Color(0xFFE3F2FD)  // light: pale blue
    val cardColor = if (isDarkMode) Color(0xFF201E28) else Color(0xFFE0F2E9)         // light: pale green
    val greenColor = if (isDarkMode) Color(0xFF65D6A0) else Color(0xFF2E9E6B)        // light: deeper green, readable on white
    val blueColor = if (isDarkMode) Color(0xFF6599FF) else Color(0xFF4A80F0)         // light: deeper blue
    val textColor = if (isDarkMode) Color(0xFFC5C5D8) else Color(0xFF1F2A37)         // light: dark navy text
    val buttonTextColor = if (isDarkMode) Color(0xFF090910) else Color(0xFFFFFFFF)   // light: white text on buttons
    var elapsedSeconds by remember { mutableLongStateOf(0L) }

    LaunchedEffect(Unit) {
        while (true) {
            elapsedSeconds = viewModel.elapsed.inWholeSeconds
            delay(1000)
        }
    }

    val hours = elapsedSeconds / 3600
    val minutes = (elapsedSeconds % 3600) / 60
    val seconds = elapsedSeconds % 60
    //how full the circle is
    val progress = (elapsedSeconds.toFloat() / SLEEP_GOAL_SECONDS).coerceAtMost(1f)


    Column(
        modifier = Modifier.fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        backgroundTop,
                        backgroundBottom
                    )
                )
            ).verticalScroll(rememberScrollState()).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            "Sleep Tracker",
            style = MaterialTheme.typography.headlineLarge,
            color = greenColor
        )

        Spacer(modifier = Modifier.height(32.dp))

        //timer now sits in circle
        Box(contentAlignment = Alignment.Center) {
            CircularProgressIndicator(
                progress = { progress },
                modifier = Modifier.size(280.dp),
                color = blueColor,          //the blue that fills in
                trackColor = cardColor,     //the dark ring underneath
                strokeWidth = 14.dp
            )
            //now sits inside the circle
            Text(
                "${hours.toString().padStart(2, '0')}:" +
                        "${minutes.toString().padStart(2, '0')}:" +
                        seconds.toString().padStart(2, '0'),
                style = MaterialTheme.typography.displayLarge,
                color = textColor
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(onClick = { viewModel.start() },
                colors = ButtonDefaults.buttonColors(
                    containerColor = greenColor,
                    contentColor = buttonTextColor
                )
            ) {
                Text("Start")
            }

            Button(onClick = { viewModel.pause() },
                colors = ButtonDefaults.buttonColors(
                    containerColor = blueColor,
                    contentColor = buttonTextColor
                )
            ) {
                Text("Stop")
            }

            Button(onClick = { viewModel.saveSleepDuration() },
                colors = ButtonDefaults.buttonColors(
                    containerColor = blueColor,
                    contentColor = buttonTextColor
                )
            ) {
                Text("Save")
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            //Speed button
            OutlinedButton(onClick = { viewModel.toggleSpeed() },
                colors = ButtonDefaults.outlinedButtonColors(contentColor = textColor)
            ) {
                Text(if (viewModel.speed == 1) "Speed up (600x)" else "Normal speed")
            }

            OutlinedButton(onClick = {
                viewModel.reset()
                elapsedSeconds = 0L
            },
                colors = ButtonDefaults.outlinedButtonColors(contentColor = textColor)
            ) {
                Text("Reset")
            }
        }

        //show results after stopping timer
        if (viewModel.showAnalysis) {
            Spacer(modifier = Modifier.height(24.dp))

            Card(modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = cardColor)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Sleep Analysis", style = MaterialTheme.typography.titleLarge, color = greenColor)
                    Text("Snored for: 45 min", color = textColor)
                    Text("Tossed and turned: 20 min", color = textColor)
                    Text("Woke up at: 7:30 AM", color = textColor)
                    Text("Time until REM: 90 min", color = textColor)
                    Text("Dreamt about: Björk", color = textColor)

                }
            }
        }
    }
}