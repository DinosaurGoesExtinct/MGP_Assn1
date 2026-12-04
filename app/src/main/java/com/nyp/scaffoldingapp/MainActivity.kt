package com.nyp.scaffoldingapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.*
import androidx.compose.foundation.layout.*
import androidx.annotation.DrawableRes
import androidx.compose.material3.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.activity.compose.BackHandler
import com.nyp.scaffoldingapp.ui.theme.ScaffoldingTheme
import com.nyp.scaffoldingapp.ui.reports.SleepReportScreen
import com.nyp.scaffoldingapp.ui.journal.DreamJournalScreen
import com.nyp.scaffoldingapp.ui.tracker.SleepTrackerScreen
import com.nyp.scaffoldingapp.ui.settings.SettingsScreen
import com.nyp.scaffoldingapp.ui.tracker.SleepTrackerViewModel


/**
 * The four bottom tabs. An enum keeps the list in one place — add a tab here
 * and the navigation bar updates itself.
 */
enum class Tab(val label: String, @DrawableRes val icon: Int) {
    PAGE1("Reports", R.drawable.ic_chart),
    PAGE2("Journal", R.drawable.ic_book),
    PAGE3("Tracker", R.drawable.ic_moon),
    PAGE4("Settings", R.drawable.ic_settings)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            var isDarkMode by rememberSaveable {
                mutableStateOf(true)
            }

            ScaffoldingTheme(darkTheme = isDarkMode) {
                AppScaffold(
                    isDarkMode = isDarkMode,
                    onThemeChange = { isDarkMode = it }
                )
            }
        }
    }

    @Composable
    fun AppScaffold(
        isDarkMode: Boolean,
        onThemeChange: (Boolean) -> Unit
    ) {
        // rememberSaveable, not remember: the selected tab must survive a rotation.
        var selectedTab by rememberSaveable { mutableStateOf(Tab.PAGE1) }
        val stateHolder = rememberSaveableStateHolder()
        BackHandler(enabled = selectedTab != Tab.PAGE1) {
            selectedTab = Tab.PAGE1
        }
        var language by rememberSaveable { mutableStateOf("English") }
        val sleepTrackerViewModel: SleepTrackerViewModel = viewModel()

        Scaffold(
            bottomBar = {
                NavigationBar {
                    Tab.entries.forEach { tab ->
                        NavigationBarItem(
                            selected = selectedTab == tab,
                            onClick = { selectedTab = tab },
                            icon = {
                                // Icon() tints the image with the theme colour,
                                // which is what gives you selected / unselected
                                // states for free. Use Image() instead if you
                                // want the picture's own colours.
                                Icon(
                                    painter = painterResource(tab.icon),
                                    contentDescription = tab.label
                                )
                            },
                            label = { Text(tab.label) }
                        )
                    }
                }
            }
        ) { padding ->
            // Use the padding Scaffold gives you, or your content hides behind
            // the navigation bar.
            Box(Modifier.padding(padding).fillMaxSize()) {
                stateHolder.SaveableStateProvider(selectedTab.name) {
                    when (selectedTab) {
                        Tab.PAGE1 -> SleepReportScreen(dailySleepRecord = sleepTrackerViewModel.dailySleepRecord, isDarkMode = isDarkMode)
                        Tab.PAGE2 -> DreamJournalScreen(isDarkMode = isDarkMode)
                        Tab.PAGE3 -> SleepTrackerScreen(isDarkMode = isDarkMode)
                        Tab.PAGE4 -> SettingsScreen(
                            isDarkMode = isDarkMode,
                            onThemeChange = onThemeChange,
                            changeLanguage = language,
                            onLanguageChange = { language = it },
                        )
                    }
                }
            }
        }
    }
}
