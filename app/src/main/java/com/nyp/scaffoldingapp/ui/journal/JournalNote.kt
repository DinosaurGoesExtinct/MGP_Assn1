package com.nyp.scaffoldingapp.ui.journal
import kotlin.random.Random

data class JournalNote(
    val id: Int = Random.nextInt(),
    var noteDate: String,
    var noteText: String,
    var noteTime: String
)