package com.kaktus.nothingbook.data

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

interface NoteRepository {
    val notes: StateFlow<List<Note>>
    suspend fun saveNote(note: Note)
    suspend fun deleteNote(id: String)
    suspend fun togglePin(id: String)
    suspend fun restoreNote(note: Note)
    suspend fun importNotes(notes: List<Note>)
    fun exportJson(): String
}

class SqliteNoteRepository(
    private val dbHelper: NoteDatabaseHelper
) : NoteRepository {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val _notes = MutableStateFlow<List<Note>>(emptyList())
    override val notes: StateFlow<List<Note>> = _notes.asStateFlow()

    init {
        scope.launch {
            refresh()
        }
    }

    private fun refresh() {
        _notes.value = dbHelper.getAllNotes()
    }

    override suspend fun saveNote(note: Note) = withContext(Dispatchers.IO) {
        dbHelper.upsertNote(note)
        refresh()
    }

    override suspend fun deleteNote(id: String) = withContext(Dispatchers.IO) {
        dbHelper.deleteNote(id)
        refresh()
    }

    override suspend fun togglePin(id: String) = withContext(Dispatchers.IO) {
        val current = _notes.value.firstOrNull { it.id == id } ?: return@withContext
        val updated = current.copy(
            isPinned = !current.isPinned,
            updatedAt = System.currentTimeMillis()
        )
        dbHelper.upsertNote(updated)
        refresh()
    }

    override suspend fun restoreNote(note: Note) = withContext(Dispatchers.IO) {
        dbHelper.upsertNote(note)
        refresh()
    }

    override suspend fun importNotes(notes: List<Note>) = withContext(Dispatchers.IO) {
        dbHelper.mergeImportedNotes(notes)
        refresh()
    }

    override fun exportJson(): String = BackupSerializer.exportNotes(_notes.value)
}
