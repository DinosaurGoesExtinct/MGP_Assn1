package com.nyp.scaffoldingapp.ui.journal

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale


class DreamJournalViewModel : ViewModel() {
    private val _notes = MutableStateFlow<List<JournalNote>>(emptyList())

    val notes: StateFlow<List<JournalNote>> = _notes

    fun addNote(note: String) {
        if (note.isNotBlank()) {
            val dateFormatter = SimpleDateFormat("MMMM d, yyyy", Locale.getDefault())
            val timeFormatter = SimpleDateFormat("h:mm a", Locale.getDefault())

            val noteData = JournalNote(
                noteText = note,
                noteDate = dateFormatter.format(Date()),
                noteTime = timeFormatter.format(Date())
            )

            _notes.value += noteData
        }
    }

    fun deleteNote(noteId: Int) {
        val updatedNotes = _notes.value.filter { note ->
            note.id != noteId
        }

        _notes.value = updatedNotes
    }
}