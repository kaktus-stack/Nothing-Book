package com.kaktus.nothingbook

import android.app.Application
import com.kaktus.nothingbook.data.NoteDatabaseHelper
import com.kaktus.nothingbook.data.NoteRepository
import com.kaktus.nothingbook.data.SettingsRepository
import com.kaktus.nothingbook.data.SqliteNoteRepository

class NothingBookApp : Application() {
    lateinit var noteRepository: NoteRepository
        private set
    lateinit var settingsRepository: SettingsRepository
        private set

    override fun onCreate() {
        super.onCreate()
        val dbHelper = NoteDatabaseHelper(this)
        noteRepository = SqliteNoteRepository(dbHelper)
        settingsRepository = SettingsRepository(this)
    }
}
