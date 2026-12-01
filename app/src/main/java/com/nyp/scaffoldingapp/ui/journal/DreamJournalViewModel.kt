package com.nyp.scaffoldingapp.ui.journal

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow


class DreamJournalViewModel : ViewModel() {
    private val _notes = MutableStateFlow<List<String>>(emptyList())
    val notes: StateFlow<List<String>> = _notes

    fun addNote(note: String) {
        if (note.isNotBlank()) {
            _notes.value += note
        }
    }

    fun deleteNote(index: Int) {
        val updatedNotes = _notes.value.toMutableList()

        updatedNotes.removeAt(index)

        _notes.value = updatedNotes
    }
}