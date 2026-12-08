package com.kaktus.nothingbook.data

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class SettingsRepository(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _settings = MutableStateFlow(load())
    val settings: StateFlow<AppSettings> = _settings.asStateFlow()

    private fun load(): AppSettings {
        val style = enumOrDefault(prefs.getString(KEY_STYLE, null), NoteStyle.DIGITAL)
        val theme = enumOrDefault(prefs.getString(KEY_THEME, null), AppTheme.DARK)
        val pattern = enumOrDefault(prefs.getString(KEY_PATTERN, null), PaperPattern.DOTS)
        val scale = enumOrDefault(prefs.getString(KEY_SCALE, null), TextScale.STANDARD)
        val lang = enumOrDefault(prefs.getString(KEY_LANG, null), AppLanguage.RU)
        val haptics = prefs.getBoolean(KEY_HAPTICS, true)

        val aiProvider = enumOrDefault(prefs.getString(KEY_AI_PROVIDER, null), AiProvider.GEMINI)
        val aiKeys = AiProvider.entries.associateWith { provider ->
            prefs.getString(keyForProvider(provider), "").orEmpty()
        }
        val aiModels = AiProvider.entries.associateWith { provider ->
            prefs.getString(modelForProvider(provider), "").orEmpty()
        }
        val customUrl = prefs.getString(KEY_AI_CUSTOM_URL, "").orEmpty()

        return AppSettings(
            noteStyle = style,
            appTheme = theme,
            paperPattern = pattern,
            textScale = scale,
            language = lang,
            hapticsEnabled = haptics,
            aiProvider = aiProvider,
            aiApiKeys = aiKeys,
            aiModels = aiModels,
            aiCustomBaseUrl = customUrl
        )
    }

    fun updateStyle(style: NoteStyle) = updateAndPersist { it.copy(noteStyle = style) }
    fun updateTheme(theme: AppTheme) = updateAndPersist { it.copy(appTheme = theme) }
    fun updatePaperPattern(pattern: PaperPattern) = updateAndPersist { it.copy(paperPattern = pattern) }
    fun updateTextScale(scale: TextScale) = updateAndPersist { it.copy(textScale = scale) }
    fun updateLanguage(language: AppLanguage) = updateAndPersist { it.copy(language = language) }
    fun updateHaptics(enabled: Boolean) = updateAndPersist { it.copy(hapticsEnabled = enabled) }
    fun updateAiProvider(provider: AiProvider) = updateAndPersist { it.copy(aiProvider = provider) }

    fun updateAiApiKey(provider: AiProvider, key: String) = updateAndPersist { current ->
        current.copy(aiApiKeys = current.aiApiKeys + (provider to key))
    }

    fun updateAiModel(provider: AiProvider, model: String) = updateAndPersist { current ->
        current.copy(aiModels = current.aiModels + (provider to model))
    }

    fun updateAiCustomUrl(url: String) = updateAndPersist { it.copy(aiCustomBaseUrl = url) }

    private fun updateAndPersist(transform: (AppSettings) -> AppSettings) {
        _settings.update { current ->
            val next = transform(current)
            prefs.edit().apply {
                putString(KEY_STYLE, next.noteStyle.name)
                putString(KEY_THEME, next.appTheme.name)
                putString(KEY_PATTERN, next.paperPattern.name)
                putString(KEY_SCALE, next.textScale.name)
                putString(KEY_LANG, next.language.name)
                putBoolean(KEY_HAPTICS, next.hapticsEnabled)
                putString(KEY_AI_PROVIDER, next.aiProvider.name)
                putString(KEY_AI_CUSTOM_URL, next.aiCustomBaseUrl)
                AiProvider.entries.forEach { provider ->
                    putString(keyForProvider(provider), next.aiApiKeys[provider].orEmpty())
                    putString(modelForProvider(provider), next.aiModels[provider].orEmpty())
                }
            }.apply()
            next
        }
    }

    private inline fun <reified T : Enum<T>> enumOrDefault(raw: String?, fallback: T): T =
        raw?.let { runCatching { enumValueOf<T>(it) }.getOrNull() } ?: fallback

    companion object {
        private const val PREFS_NAME = "nothing_book_settings"
        private const val KEY_STYLE = "note_style"
        private const val KEY_THEME = "app_theme"
        private const val KEY_PATTERN = "paper_pattern"
        private const val KEY_SCALE = "text_scale"
        private const val KEY_LANG = "language"
        private const val KEY_HAPTICS = "haptics"
        private const val KEY_AI_PROVIDER = "ai_provider"
        private const val KEY_AI_CUSTOM_URL = "ai_custom_url"

        private fun keyForProvider(provider: AiProvider) = "ai_key_${provider.name}"
        private fun modelForProvider(provider: AiProvider) = "ai_model_${provider.name}"
    }
}
