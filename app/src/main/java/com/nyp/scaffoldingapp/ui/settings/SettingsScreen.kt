package com.nyp.scaffoldingapp.ui.settings

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.background
import androidx.compose.ui.graphics.Brush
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
    val backgroundTop = if (isDarkMode) Color(0xFF191927) else Color(0xFFFFFFFF)     // light: white
    val backgroundBottom = if (isDarkMode) Color(0xFF090910) else Color(0xFFE3F2FD)  // light: pale blue
    val cardColor = if (isDarkMode) Color(0xFF201E28) else Color(0xFFE0F2E9)         // light: pale green
    val greenColor = if (isDarkMode) Color(0xFF65D6A0) else Color(0xFF2E9E6B)        // light: deeper green, readable on white
    val blueColor = if (isDarkMode) Color(0xFF6599FF) else Color(0xFF4A80F0)         // light: deeper blue
    val textColor = if (isDarkMode) Color(0xFFC5C5D8) else Color(0xFF1F2A37)         // light: dark navy text
    val labelColor = if (isDarkMode) Color(0xFFA5A5BC) else Color(0xFF5C6B7A)        // light: grey-blue
    val buttonTextColor = if (isDarkMode) Color(0xFF090910) else Color(0xFFFFFFFF)   // light: white

    var showLanguages by remember { mutableStateOf(false) }
    val languages = listOf("English", "中文", "Íslenska", "Norsk", "Gaeilge")

    // Which info pop-up is open, "" means none
    var infoTitle by rememberSaveable { mutableStateOf("") }
    var infoText by rememberSaveable { mutableStateOf("") }

    // Rating
    var rating by rememberSaveable { mutableStateOf(0) }
    var thanked by rememberSaveable { mutableStateOf(false) }

    Column(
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
            .verticalScroll(rememberScrollState()) //scroll cos of longer page
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            "Settings",
            style = MaterialTheme.typography.headlineLarge,
            color = greenColor
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Dark Mode", color = textColor)

            Switch(
                checked = isDarkMode,
                onCheckedChange = onThemeChange,
                colors = SwitchDefaults.colors(
                    checkedTrackColor = greenColor,
                    checkedThumbColor = buttonTextColor
                )
            )
        }
        Row(modifier = Modifier.fillMaxWidth().clickable{showLanguages = !showLanguages},
            horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Change Language", color = textColor)
            Text(changeLanguage, color = labelColor)
        }
        if (showLanguages) {
            languages.forEach { language ->
                Text(
                    language,
                    color = textColor,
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
        HorizontalDivider(color = cardColor)

        //About, privacy and terms
        OutlinedButton(
            onClick = {
                infoTitle = "About"
                infoText = "Sleep Aid helps you track your sleep, record your dreams " +
                        "and see weekly sleep reports."
            },
            colors = ButtonDefaults.outlinedButtonColors(contentColor = textColor),
            modifier = Modifier.fillMaxWidth()
        ) { Text("About") }

        OutlinedButton(
            onClick = {
                infoTitle = "Privacy Policy"
                infoText = "Your sleep data and dream journal stay on your device. " +
                        "We do not sell or share your personal information."
            },
            colors = ButtonDefaults.outlinedButtonColors(contentColor = textColor),
            modifier = Modifier.fillMaxWidth()
        ) { Text("Privacy Policy") }

        OutlinedButton(
            onClick = {
                infoTitle = "Terms of Service"
                infoText = "Sleep Aid is for general wellness only and is not a medical " +
                        "device. Speak to a doctor about any sleep problems."
            },
            colors = ButtonDefaults.outlinedButtonColors(contentColor = textColor),
            modifier = Modifier.fillMaxWidth()
        ) { Text("Terms of Service") }

        HorizontalDivider(color = cardColor)

        //App rating
        Text("Rate our app", style = MaterialTheme.typography.titleMedium, color = textColor)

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
            Text("Thank you for rating!", color = blueColor)
        }
    }

    // One pop-up shared by all three info buttons
    if (infoTitle != "") {
        AlertDialog(
            onDismissRequest = { infoTitle = "" },
            title = { Text(infoTitle) },
            text = { Text(infoText) },
            confirmButton = {
                TextButton(onClick = { infoTitle = "" }, colors = ButtonDefaults.textButtonColors(contentColor = greenColor))
                { Text("Close") }
            },
            containerColor = cardColor,
            titleContentColor = greenColor,
            textContentColor = textColor
        )
    }
}