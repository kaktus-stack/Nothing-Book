package com.kaktus.nothingbook.data

enum class NoteStyle {
    DIGITAL,
    CLASSIC
}

enum class AppTheme {
    DARK,
    LIGHT,
    SYSTEM
}

enum class PaperPattern {
    DOTS,
    LINES,
    BLANK
}

enum class TextScale(val multiplier: Float) {
    COMPACT(0.9f),
    STANDARD(1.0f),
    LARGE(1.16f)
}

enum class AppLanguage {
    RU,
    EN
}

data class AppSettings(
    val noteStyle: NoteStyle = NoteStyle.DIGITAL,
    val appTheme: AppTheme = AppTheme.DARK,
    val paperPattern: PaperPattern = PaperPattern.DOTS,
    val textScale: TextScale = TextScale.STANDARD,
    val language: AppLanguage = AppLanguage.RU,
    val hapticsEnabled: Boolean = true
)
