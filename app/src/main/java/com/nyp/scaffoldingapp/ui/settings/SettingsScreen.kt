package com.nyp.scaffoldingapp.ui.settings

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement

@Composable
fun SettingsScreen(
    isDarkMode : Boolean,
    onThemeChange: (Boolean) -> Unit,
    changeLanguage: String,
    onLanguageChange: (String) -> Unit,


) {
    var showLanguages by remember { mutableStateOf(false) }
    val languages = listOf("English", "中文", "Íslenska", "Norsk")

    // Which info pop-up is open, "" means none
    var infoTitle by rememberSaveable { mutableStateOf("") }
    var infoText by rememberSaveable { mutableStateOf("") }

    // Rating
    var rating by rememberSaveable { mutableStateOf(0) }
    var thanked by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()) //scroll cos of longer page
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            "Settings",
            style = MaterialTheme.typography.headlineMedium
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Dark Mode")

            Switch(
                checked = isDarkMode,
                onCheckedChange = onThemeChange
            )
        }
        Row(modifier = Modifier.fillMaxWidth().clickable{showLanguages = !showLanguages},
            horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Change Language")
            Text(changeLanguage)
        }
        if (showLanguages) {
            languages.forEach { language ->
                Text(
                    language,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            onLanguageChange(language)
                            showLanguages = false
                        }
                        .padding(start = 16.dp)
                )
            }
        }
        HorizontalDivider()

        //About, privacy and terms
        OutlinedButton(
            onClick = {
                infoTitle = "About"
                infoText = "Sleep Aid helps you track your sleep, record your dreams " +
                        "and see weekly sleep reports."
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("About") }

        OutlinedButton(
            onClick = {
                infoTitle = "Privacy Policy"
                infoText = "Your sleep data and dream journal stay on your device. " +
                        "We do not sell or share your personal information."
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Privacy Policy") }

        OutlinedButton(
            onClick = {
                infoTitle = "Terms of Service"
                infoText = "Sleep Aid is for general wellness only and is not a medical " +
                        "device. Speak to a doctor about any sleep problems."
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Terms of Service") }

        HorizontalDivider()

        //App rating
        Text("Rate our app", style = MaterialTheme.typography.titleMedium)

        Row {
            for (star in 1..5) {
                Text(
                    text = if (star <= rating) "★" else "☆",
                    fontSize = 36.sp,
                    color = Color(0xFFFFC107),
                    modifier = Modifier.clickable {
                        rating = star
                        thanked = false
                    }
                )
            }
        }

        Button(
            onClick = {
                rating = 0          //clear the stars
                thanked = true      //show the thank-you text
            },
            enabled = rating > 0    //can't submit 0 stars
        ) { Text("Submit") }

        if (thanked) {
            Text("Thank you for rating!", color = MaterialTheme.colorScheme.primary)
        }
    }

    // One pop-up shared by all three info buttons
    if (infoTitle != "") {
        AlertDialog(
            onDismissRequest = { infoTitle = "" },
            title = { Text(infoTitle) },
            text = { Text(infoText) },
            confirmButton = {
                TextButton(onClick = { infoTitle = "" }) { Text("Close") }
            }
        )
    }
}

