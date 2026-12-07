package com.kaktus.nothingbook.data

import org.junit.Assert.assertEquals
import org.junit.Test

class NoteQueryAndChecklistTest {

    @Test
    fun pinnedNotesSortBeforeRecentUnpinned() {
        val oldPinned = Note(id = "1", title = "Pinned", isPinned = true, updatedAt = 100L)
        val newerUnpinned = Note(id = "2", title = "Recent", isPinned = false, updatedAt = 900L)
        val olderUnpinned = Note(id = "3", title = "Older", isPinned = false, updatedAt = 500L)

        val sorted = NoteQueryHelper.sortNotes(listOf(olderUnpinned, newerUnpinned, oldPinned))
        assertEquals(listOf("1", "2", "3"), sorted.map { it.id })
    }

    @Test
    fun searchFiltersAcrossTitleAndContentCaseInsensitive() {
        val notes = listOf(
            Note(id = "1", title = "Покупки", content = "Молоко и хлеб", updatedAt = 300L),
            Note(id = "2", title = "Design", content = "Nothing red #D71921", updatedAt = 200L),
            Note(id = "3", title = "Ideas", content = "Прорезанные листки", updatedAt = 100L)
        )

        assertEquals(listOf("1"), NoteQueryHelper.filterNotes(notes, "молоко").map { it.id })
        assertEquals(listOf("2"), NoteQueryHelper.filterNotes(notes, "d71921").map { it.id })
        assertEquals(listOf("3"), NoteQueryHelper.filterNotes(notes, "ЛИСТКИ").map { it.id })
    }

    @Test
    fun toggleChecklistCyclesUncheckedCheckedPlain() {
        val initial = "Line one\nTask item"
        val (step1, cursor1) = NoteChecklistHelper.toggleChecklistOnCurrentLine(initial, 12)
        assertEquals("Line one\n- [ ] Task item", step1)

        val (step2, cursor2) = NoteChecklistHelper.toggleChecklistOnCurrentLine(step1, cursor1)
        assertEquals("Line one\n- [x] Task item", step2)

        val (step3, _) = NoteChecklistHelper.toggleChecklistOnCurrentLine(step2, cursor2)
        assertEquals("Line one\nTask item", step3)
    }
}
