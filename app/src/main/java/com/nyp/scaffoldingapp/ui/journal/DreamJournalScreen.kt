package com.nyp.scaffoldingapp.ui.journal

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.style.*
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.Alignment
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nyp.scaffoldingapp.ui.theme.ScaffoldingTheme

@Composable
fun DreamJournalScreen(
    isDarkMode: Boolean,
    modifier: Modifier = Modifier,
    viewModel: DreamJournalViewModel = viewModel()
) {
    val backgroundTop = if (isDarkMode) Color(0xFF191927) else Color(0xFFFFFFFF)     // light: white
    val backgroundBottom = if (isDarkMode) Color(0xFF090910) else Color(0xFFE3F2FD)  // light: pale blue
    val greenColor = if (isDarkMode) Color(0xFF65D6A0) else Color(0xFF2E9E6B)        // light: deeper green, readable on white
    val blueColor = if (isDarkMode) Color(0xFF6599FF) else Color(0xFF4A80F0)         // light: deeper blue
    val textColor = if (isDarkMode) Color(0xFFC5C5D8) else Color(0xFF1F2A37)         // light: dark navy text
    val labelColor = if (isDarkMode) Color(0xFFA5A5BC) else Color(0xFF5C6B7A)        // light: grey-blue
    val hintColor = if (isDarkMode) Color(0xFF9292A8) else Color(0xFF7A8794)         // light: soft grey
    val borderColor = if (isDarkMode) Color(0xFF45455A) else Color(0xFFB0C4CE)       // light: pale grey-blue
    val buttonTextColor = if (isDarkMode) Color(0xFF090910) else Color(0xFFFFFFFF)   // light: white

    val notes by viewModel.notes.collectAsState()

    var isWriting by rememberSaveable { mutableStateOf(false) }
    BackHandler(enabled = isWriting) {
        isWriting = false
    }
    var newNote by rememberSaveable { mutableStateOf("") }



    LazyColumn (
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        backgroundTop,
                        backgroundBottom
                    )
                )
            ).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {

        item() {
            Column() {
                Text(
                    "Dream Journal",
                    style = MaterialTheme.typography.headlineLarge,
                    color = greenColor,
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    "Write about your day",
                    style = MaterialTheme.typography.bodyMedium,
                    color = labelColor,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        item() {
            HorizontalDivider(color = labelColor, thickness = 3.dp)

            AnimatedVisibility (
                visible = isWriting,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Column (
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ){
                    OutlinedTextField(
                        value = newNote,
                        onValueChange = { newNote = it },
                        label = { Text("Write") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 4,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = textColor,
                            unfocusedTextColor = textColor,
                            focusedBorderColor = blueColor,
                            unfocusedBorderColor = borderColor,
                            focusedLabelColor = blueColor,
                            unfocusedLabelColor = hintColor,
                            cursorColor = blueColor
                        )
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                if (newNote.isNotBlank()) {
                                    viewModel.addNote(newNote)
                                    newNote = ""
                                    isWriting = false
                                }
                            },
                            shape = RoundedCornerShape(4.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = blueColor
                            ),
                            modifier = Modifier.weight(1f),
                            enabled = newNote.isNotBlank()
                        ) {
                            Text("Save", color = buttonTextColor)
                        }

                        OutlinedButton(
                            onClick = {
                                newNote = ""
                                isWriting = false
                            },
                            shape = RoundedCornerShape(4.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Cancel")
                        }
                    }
                }
            }
        }

        item() {
            AnimatedVisibility(
                visible = !isWriting,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                Button(
                    onClick = { isWriting = true },
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = blueColor
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("+ New Journal Note", color = buttonTextColor)
                }
            }
        }

        if (notes.isEmpty()) {
            item {
                Box(
                    modifier = Modifier.fillParentMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "Empty...",
                        color = labelColor,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            itemsIndexed(
                notes.reversed(),
                key = { _, note -> note.id }
            ) { _, note ->
                JournalNoteCard(
                    note = note,
                    onDelete = { viewModel.deleteNote(note.id) },
                    viewModel = viewModel,
                    isDarkMode = isDarkMode,
                    modifier = Modifier.animateItem(
                        fadeInSpec = tween(300),
                        fadeOutSpec = tween(300)
                    )
                )
            }
        }
    }
}

@Composable
fun JournalNoteCard(
    note: JournalNote,
    onDelete: () -> Unit,
    viewModel: DreamJournalViewModel,
    isDarkMode: Boolean,
    modifier: Modifier = Modifier
) {
    val noteCardColor = if (isDarkMode) Color(0xFF11111D) else Color(0xFFE0F2E9)     // light: pale green
    val borderColor = if (isDarkMode) Color(0xFF45455A) else Color(0xFFB0C4CE)       // light: pale grey-blue
    val textColor = if (isDarkMode) Color(0xFFC5C5D8) else Color(0xFF1F2A37)         // light: dark navy text
    val labelColor = if (isDarkMode) Color(0xFFA5A5BC) else Color(0xFF5C6B7A)        // light: grey-blue
    val faintColor = if (isDarkMode) Color(0xFF85859C) else Color(0xFF7A8794)        // light: soft grey
    val dividerColor = if (isDarkMode) Color(0xFF201E28) else Color(0xFFC8E6D5)      // light: slightly deeper pale green

    var isExpanded by rememberSaveable(note.id) {
        mutableStateOf(false)
    }

    Card(
        modifier = modifier.fillMaxWidth()
            .clickable {
                isExpanded = !isExpanded
            },
        colors = CardDefaults.cardColors(
            containerColor = noteCardColor
        ),
        border = BorderStroke(
            1.dp,
            borderColor
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(note.noteDate,
                    color = textColor,
                    style = MaterialTheme.typography.titleMedium
                )

                Text(note.noteTime,
                    color = faintColor,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            HorizontalDivider(color = labelColor)

            AnimatedVisibility(
                visible = isExpanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(note.noteText, color = textColor,)

                    HorizontalDivider(color = dividerColor)

                    Button(
                        onClick = { viewModel.deleteNote(note.id) },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0x1FDC4646)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Delete Note", color = Color(0xFFE57373))
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun SleepTrackerScreenPreview() {
    ScaffoldingTheme {
        DreamJournalScreen(isDarkMode = true)
    }
}