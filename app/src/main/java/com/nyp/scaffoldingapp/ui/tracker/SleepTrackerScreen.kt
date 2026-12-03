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
        modifier = Modifier.fillMaxSize()
            .background(
            Brush.verticalGradient(
                colors = listOf(
                    Color(0xFF191927),
                    Color(0xFF090910)
                )
            )
        ).verticalScroll(rememberScrollState()).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            "Sleep Tracker",
            style = MaterialTheme.typography.headlineLarge,
            color = Color(0xFF65D6A0)
        )

        Spacer(modifier = Modifier.height(32.dp))

        //timer now sits in circle
        Box(contentAlignment = Alignment.Center) {
            CircularProgressIndicator(
                progress = { progress },
                modifier = Modifier.size(280.dp),
                color = Color(0xFF6599FF),          //the blue that fills in
                trackColor = Color(0xFF201E28),     //the dark ring underneath
                strokeWidth = 14.dp
            )
            //now sits inside the circle
            Text(
                "${hours.toString().padStart(2, '0')}:" +
                        "${minutes.toString().padStart(2, '0')}:" +
                        seconds.toString().padStart(2, '0'),
                style = MaterialTheme.typography.displayLarge,
                color = Color(0xFFC5C5D8)
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(onClick = { viewModel.start() },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF65D6A0),
                    contentColor = Color(0xFF090910)
                )
            ) {
                Text("Start")
            }

            Button(onClick = { viewModel.pause() },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF6599FF),
                    contentColor = Color(0xFF090910)
                )
            ) {
                Text("Stop")
            }

            Button(onClick = { viewModel.saveSleepDuration() },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF6599FF),
                    contentColor = Color(0xFF090910)
                )
            ) {
                Text("Save")
            }

            OutlinedButton(onClick = {
                viewModel.reset()
                elapsedSeconds = 0L
            },
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFC5C5D8))
            ) {
                Text("Reset")
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        //Speed button
        OutlinedButton(onClick = { viewModel.toggleSpeed() },
            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFC5C5D8))
            ) {
            Text(if (viewModel.speed == 1) "Speed up (600x)" else "Normal speed")
        }

        //show results after stopping timer
        if (viewModel.showAnalysis) {
            Spacer(modifier = Modifier.height(24.dp))

            Card(modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF201E28))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Sleep Analysis", style = MaterialTheme.typography.titleLarge, color = Color(0xFF65D6A0))
                    Text("Snored for: 45 min", color = Color(0xFFC5C5D8))
                    Text("Tossed and turned: 20 min", color = Color(0xFFC5C5D8))
                    Text("Woke up at: 7:30 AM", color = Color(0xFFC5C5D8))
                    Text("Time until REM: 90 min", color = Color(0xFFC5C5D8))
                    Text("Dreamt about: Björk", color = Color(0xFFC5C5D8))

                }
            }
        }
    }
}