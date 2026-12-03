package com.nyp.scaffoldingapp.ui.tracker

import androidx.compose.foundation.layout.*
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
    viewModel: SleepTrackerViewModel = viewModel()
) {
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
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            "Sleep Tracker",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(32.dp))

        //timer now sits in circle
        Box(contentAlignment = Alignment.Center) {
            CircularProgressIndicator(
                progress = { progress },
                modifier = Modifier.size(280.dp),
                color = Color(0xFF1E88E5),          //the blue that fills in
                trackColor = Color(0xFFE3F2FD),     //the pale ring underneath
                strokeWidth = 14.dp
            )
            //now sits inside the circle
            Text(
                "${hours.toString().padStart(2, '0')}:" +
                        "${minutes.toString().padStart(2, '0')}:" +
                        seconds.toString().padStart(2, '0'),
                style = MaterialTheme.typography.displayLarge
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(onClick = { viewModel.start() }) {
                Text("Start")
            }

            Button(onClick = { viewModel.pause() }) {
                Text("Stop")
            }

            OutlinedButton(onClick = {
                viewModel.reset()
                elapsedSeconds = 0L
            }) {
                Text("Reset")
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        //Speed button
        OutlinedButton(onClick = { viewModel.toggleSpeed() }) {
            Text(if (viewModel.speed == 1) "Speed up (600x)" else "Normal speed")
        }

        //show results after stopping timer
        if (viewModel.showAnalysis) {
            Spacer(modifier = Modifier.height(24.dp))

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Sleep Analysis", style = MaterialTheme.typography.titleLarge)
                    Text("Snored for: 45 min")
                    Text("Tossed and turned: 20 min")
                    Text("Woke up at: 7:30 AM")
                    Text("Time until REM: 90 min")
                    Text("Dreamt about: Björk")

                }
            }
        }
    }
}