package com.nyp.scaffoldingapp.ui.journal

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.runtime.saveable.rememberSaveable

@Composable
fun DreamJournalScreen(
    modifier: Modifier = Modifier,
    viewModel: DreamJournalViewModel = viewModel()
) {
    val notes by viewModel.notes.collectAsState()

    var isWriting by rememberSaveable { mutableStateOf(false) }
    var newNote by rememberSaveable { mutableStateOf("") }

    Column (
        modifier = modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (isWriting) {
            OutlinedTextField(
                value = newNote,
                onValueChange = { newNote = it },
                label = { Text("Write") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 4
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
                    enabled = newNote.isNotBlank()
                ) {
                    Text("Save")
                }

                OutlinedButton(
                    onClick = {
                        newNote = ""
                        isWriting = false
                    }
                ) {
                    Text("Cancel")
                }
            }
        } else {
            Button(
                onClick = { isWriting = true }
            ) {
                Text("New Journal Note")
            }
        }

        HorizontalDivider()

        if (notes.isEmpty()) {
            Text("Nothing Written.")
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                itemsIndexed(notes) { index: Int, note: JournalNote -> Card(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(note.noteDate)

                            Text(note.noteText)

                            TextButton(
                                onClick = { viewModel.deleteNote(index) }
                            ) {
                                Text("Delete")
                            }
                        }
                    }
                }
            }
        }
    }
}