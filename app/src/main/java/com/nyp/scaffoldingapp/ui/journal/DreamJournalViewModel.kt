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
            val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

            val noteData = JournalNote(
                noteText = note,
                noteDate = formatter.format(Date())
            )

            _notes.value += noteData
        }
    }

    fun deleteNote(index: Int) {
        val updatedNotes = _notes.value.toMutableList()

        updatedNotes.removeAt(index)

        _notes.value = updatedNotes
    }
}