package com.nyp.scaffoldingapp.ui.settings

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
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

    Column(
        modifier = Modifier
            .fillMaxSize()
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
    }
}

