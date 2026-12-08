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

enum class AiProvider(
    val displayName: String,
    val defaultModel: String,
    val endpointUrl: String,
    val portalUrl: String,
    val keyHint: String
) {
    GEMINI(
        displayName = "Gemini",
        defaultModel = "gemini-3.8-flash",
        endpointUrl = "https://generativelanguage.googleapis.com/v1beta/interactions",
        portalUrl = "https://aistudio.google.com/apikey",
        keyHint = "AIza..."
    ),
    GROQ(
        displayName = "Groq",
        defaultModel = "llama-3.3-70b-versatile",
        endpointUrl = "https://api.groq.com/openai/v1/chat/completions",
        portalUrl = "https://console.groq.com/keys",
        keyHint = "gsk_..."
    ),
    OPENAI(
        displayName = "OpenAI",
        defaultModel = "gpt-4o-mini",
        endpointUrl = "https://api.openai.com/v1/chat/completions",
        portalUrl = "https://platform.openai.com/api-keys",
        keyHint = "sk-..."
    ),
    OPENROUTER(
        displayName = "OpenRouter",
        defaultModel = "google/gemini-2.5-flash",
        endpointUrl = "https://openrouter.ai/api/v1/chat/completions",
        portalUrl = "https://openrouter.ai/keys",
        keyHint = "sk-or-..."
    ),
    CUSTOM(
        displayName = "Custom",
        defaultModel = "gpt-4o-mini",
        endpointUrl = "https://api.openai.com/v1/chat/completions",
        portalUrl = "",
        keyHint = "Bearer key..."
    )
}

data class AppSettings(
    val noteStyle: NoteStyle = NoteStyle.DIGITAL,
    val appTheme: AppTheme = AppTheme.DARK,
    val paperPattern: PaperPattern = PaperPattern.DOTS,
    val textScale: TextScale = TextScale.STANDARD,
    val language: AppLanguage = AppLanguage.RU,
    val hapticsEnabled: Boolean = true,
    val aiProvider: AiProvider = AiProvider.GEMINI,
    val aiApiKeys: Map<AiProvider, String> = emptyMap(),
    val aiModels: Map<AiProvider, String> = emptyMap(),
    val aiCustomBaseUrl: String = ""
) {
    val activeAiApiKey: String
        get() = aiApiKeys[aiProvider].orEmpty().trim()

    val activeAiModel: String
        get() = aiModels[aiProvider].orEmpty().trim().ifEmpty { aiProvider.defaultModel }

    val activeAiEndpoint: String
        get() = if (aiProvider == AiProvider.CUSTOM) {
            aiCustomBaseUrl.trim().ifEmpty { aiProvider.endpointUrl }
        } else {
            aiProvider.endpointUrl
        }

    val isAiConfigured: Boolean
        get() = activeAiApiKey.isNotEmpty()
}
