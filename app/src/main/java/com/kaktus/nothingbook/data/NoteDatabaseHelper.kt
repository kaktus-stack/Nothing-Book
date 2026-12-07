package com.kaktus.nothingbook.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class NoteDatabaseHelper(context: Context) : SQLiteOpenHelper(
    context,
    DATABASE_NAME,
    null,
    DATABASE_VERSION
) {
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE $TABLE_NOTES (
                $COL_ID TEXT PRIMARY KEY,
                $COL_TITLE TEXT NOT NULL,
                $COL_CONTENT TEXT NOT NULL,
                $COL_IS_PINNED INTEGER NOT NULL DEFAULT 0,
                $COL_CREATED_AT INTEGER NOT NULL,
                $COL_UPDATED_AT INTEGER NOT NULL
            )
            """.trimIndent()
        )
        seedStarterNotes(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        // Preserves existing notes across future schema upgrades.
    }

    private fun seedStarterNotes(db: SQLiteDatabase) {
        val now = System.currentTimeMillis()
        val starters = listOf(
            Note(
                id = "starter-nothing-01",
                title = "Nothing Book // Старт",
                content = "Твой личный оффлайн-заметник без Google-сервисов и лишнего шума.\n\n- [ ] Переключи стиль в настройках: Цифровой или Классический\n- [ ] Листай листки свайпом в классическом режиме\n- [x] Готов к быстрым мыслям",
                isPinned = true,
                createdAt = now - 3600_000L,
                updatedAt = now - 120_000L
            ),
            Note(
                id = "starter-nothing-02",
                title = "Идеи на неделю",
                content = "• Протестировать оба режима просмотра\n• Записать быстрый список покупок\n• Сделать JSON-бэкап в настройках, когда появятся важные записи",
                isPinned = false,
                createdAt = now - 7200_000L,
                updatedAt = now - 300_000L
            ),
            Note(
                id = "starter-nothing-03",
                title = "Hardware // Glyph Notes",
                content = "Цифровой стиль — тикеты с двумя пробитыми отверстиями на красной полоске.\nКлассический стиль — физические отрывные листки блокнота с прорезанными кружками сверху.",
                isPinned = false,
                createdAt = now - 10800_000L,
                updatedAt = now - 600_000L
            )
        )
        starters.forEach { note ->
            db.insert(TABLE_NOTES, null, note.toContentValues())
        }
    }

    fun getAllNotes(): List<Note> {
        val list = mutableListOf<Note>()
        readableDatabase.query(
            TABLE_NOTES,
            null,
            null,
            null,
            null,
            null,
            "$COL_IS_PINNED DESC, $COL_UPDATED_AT DESC"
        ).use { cursor ->
            val idIdx = cursor.getColumnIndexOrThrow(COL_ID)
            val titleIdx = cursor.getColumnIndexOrThrow(COL_TITLE)
            val contentIdx = cursor.getColumnIndexOrThrow(COL_CONTENT)
            val pinnedIdx = cursor.getColumnIndexOrThrow(COL_IS_PINNED)
            val createdIdx = cursor.getColumnIndexOrThrow(COL_CREATED_AT)
            val updatedIdx = cursor.getColumnIndexOrThrow(COL_UPDATED_AT)

            while (cursor.moveToNext()) {
                list += Note(
                    id = cursor.getString(idIdx),
                    title = cursor.getString(titleIdx),
                    content = cursor.getString(contentIdx),
                    isPinned = cursor.getInt(pinnedIdx) == 1,
                    createdAt = cursor.getLong(createdIdx),
                    updatedAt = cursor.getLong(updatedIdx)
                )
            }
        }
        return NoteQueryHelper.sortNotes(list)
    }

    fun upsertNote(note: Note) {
        writableDatabase.insertWithOnConflict(
            TABLE_NOTES,
            null,
            note.toContentValues(),
            SQLiteDatabase.CONFLICT_REPLACE
        )
    }

    fun deleteNote(id: String) {
        writableDatabase.delete(TABLE_NOTES, "$COL_ID = ?", arrayOf(id))
    }

    fun mergeImportedNotes(notes: List<Note>) {
        val db = writableDatabase
        db.beginTransaction()
        try {
            notes.forEach { note ->
                db.insertWithOnConflict(
                    TABLE_NOTES,
                    null,
                    note.toContentValues(),
                    SQLiteDatabase.CONFLICT_REPLACE
                )
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    private fun Note.toContentValues(): ContentValues = ContentValues().apply {
        put(COL_ID, id)
        put(COL_TITLE, title)
        put(COL_CONTENT, content)
        put(COL_IS_PINNED, if (isPinned) 1 else 0)
        put(COL_CREATED_AT, createdAt)
        put(COL_UPDATED_AT, updatedAt)
    }

    companion object {
        private const val DATABASE_NAME = "nothing_book.db"
        private const val DATABASE_VERSION = 1
        private const val TABLE_NOTES = "notes"

        private const val COL_ID = "id"
        private const val COL_TITLE = "title"
        private const val COL_CONTENT = "content"
        private const val COL_IS_PINNED = "is_pinned"
        private const val COL_CREATED_AT = "created_at"
        private const val COL_UPDATED_AT = "updated_at"
    }
}
