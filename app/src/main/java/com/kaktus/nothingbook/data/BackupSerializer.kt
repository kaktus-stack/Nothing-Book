package com.kaktus.nothingbook.data

import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Serializable
data class BackupPayload(
    val app: String = "NothingBook",
    val version: Int = 1,
    val exportedAt: Long = System.currentTimeMillis(),
    val notes: List<Note> = emptyList()
)

object BackupSerializer {
    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    fun exportNotes(notes: List<Note>, exportedAt: Long = System.currentTimeMillis()): String {
        val payload = BackupPayload(
            exportedAt = exportedAt,
            notes = notes
        )
        return json.encodeToString(payload)
    }

    fun importNotes(rawJson: String): Result<List<Note>> = runCatching {
        val trimmed = rawJson.trim()
        require(trimmed.isNotEmpty()) { "Empty backup payload" }
        val payload = json.decodeFromString<BackupPayload>(trimmed)
        payload.notes.map { note ->
            note.copy(
                id = note.id.ifBlank { java.util.UUID.randomUUID().toString() }
            )
        }
    }
}

object NoteQueryHelper {
    /**
     * Sorts pinned notes first, then by most recently updated descending.
     */
    fun sortNotes(notes: List<Note>): List<Note> =
        notes.sortedWith(
            compareByDescending<Note> { it.isPinned }
                .thenByDescending { it.updatedAt }
                .thenByDescending { it.createdAt }
        )

    /**
     * Filters notes by case-insensitive substring match in title or content.
     */
    fun filterNotes(notes: List<Note>, query: String): List<Note> {
        val normalized = query.trim()
        val sorted = sortNotes(notes)
        if (normalized.isEmpty()) return sorted
        return sorted.filter { note ->
            note.title.contains(normalized, ignoreCase = true) ||
                note.content.contains(normalized, ignoreCase = true)
        }
    }
}
