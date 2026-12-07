package com.kaktus.nothingbook.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BackupSerializerTest {

    @Test
    fun roundTripPreservesCyrillicAndFlags() {
        val sample = listOf(
            Note(
                id = "n-1",
                title = "Тикет #01 // Список",
                content = "- [ ] Купить кофе\n- [x] Проверить Nothing Book",
                isPinned = true,
                createdAt = 1700000000000L,
                updatedAt = 1700000100000L
            ),
            Note(
                id = "n-2",
                title = "Classic Sheet",
                content = "Листок блокнота с прорезанными кружками",
                isPinned = false,
                createdAt = 1700000200000L,
                updatedAt = 1700000300000L
            )
        )

        val json = BackupSerializer.exportNotes(sample, exportedAt = 1700000500000L)
        val parsed = BackupSerializer.importNotes(json)

        assertTrue(parsed.isSuccess)
        assertEquals(sample, parsed.getOrThrow())
    }

    @Test
    fun importRejectsBlankOrInvalidJson() {
        assertTrue(BackupSerializer.importNotes("").isFailure)
        assertTrue(BackupSerializer.importNotes("{broken-json").isFailure)
    }
}
