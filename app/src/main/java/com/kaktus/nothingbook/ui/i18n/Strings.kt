package com.kaktus.nothingbook.ui.i18n

import com.kaktus.nothingbook.data.AiProvider
import com.kaktus.nothingbook.data.AppLanguage

data class AppStrings(
    val appTitle: String,
    val digitalLabel: String,
    val classicLabel: String,
    val searchPlaceholder: String,
    val newNote: String,
    val newSheet: String,
    val emptyTitle: String,
    val emptySubtitle: String,
    val emptySearchTitle: String,
    val emptySearchSubtitle: String,
    val createFirstNote: String,
    val untitled: String,
    val emptyNoteHint: String,
    val titlePlaceholder: String,
    val bodyPlaceholder: String,
    val tapToEdit: String,
    val pinnedBadge: String,
    val pin: String,
    val unpin: String,
    val share: String,
    val delete: String,
    val deletedToast: String,
    val undo: String,
    val settingsTitle: String,
    val styleSectionTitle: String,
    val styleDigitalTitle: String,
    val styleDigitalDesc: String,
    val styleClassicTitle: String,
    val styleClassicDesc: String,
    val paperSectionTitle: String,
    val paperDots: String,
    val paperLines: String,
    val paperBlank: String,
    val themeSectionTitle: String,
    val themeDark: String,
    val themeLight: String,
    val themeSystem: String,
    val textSizeTitle: String,
    val sizeCompact: String,
    val sizeStandard: String,
    val sizeLarge: String,
    val hapticsTitle: String,
    val hapticsDesc: String,
    val languageTitle: String,
    val dataSectionTitle: String,
    val exportJson: String,
    val importJson: String,
    val exportSuccess: String,
    val importSuccess: String,
    val importError: String,
    val aboutTitle: String,
    val aboutSubtitle: String,
    val sheetWord: String,
    val ofWord: String,
    val wordsUnit: String,
    val charsUnit: String,
    val checklistTool: String,
    val bulletTool: String,
    val savedAuto: String,
    val aiSectionTitle: String,
    val aiConnected: String,
    val aiNotConfigured: String,
    val aiProviderLabel: String,
    val aiApiKeyLabel: String,
    val aiModelLabel: String,
    val aiCustomUrlLabel: String,
    val aiTestKeyButton: String,
    val aiTestingLabel: String,
    val aiTestOk: String,
    val aiGuideTitle: String,
    val aiOpenSite: String,
    val aiToolLabel: String,
    val aiSheetTitle: String,
    val aiNeedKeyMessage: String,
    val aiGoToSettings: String,
    val aiActionImprove: String,
    val aiActionSummarize: String,
    val aiActionChecklist: String,
    val aiActionContinue: String,
    val aiCustomPromptPlaceholder: String,
    val aiSendPrompt: String,
    val aiGenerating: String,
    val aiAppendResult: String,
    val aiReplaceResult: String,
    val aiCancel: String
)

private val RuStrings = AppStrings(
    appTitle = "NOTHING BOOK",
    digitalLabel = "ЦИФРОВОЙ",
    classicLabel = "КЛАССИКА",
    searchPlaceholder = "Поиск по тикетам и листкам...",
    newNote = "Новый тикет",
    newSheet = "Новый листок",
    emptyTitle = "НЕТ ЗАМЕТОК",
    emptySubtitle = "Создай первый тикет или листок блокнота",
    emptySearchTitle = "НИЧЕГО НЕ НАЙДЕНО",
    emptySearchSubtitle = "Попробуй изменить поисковый запрос",
    createFirstNote = "СОЗДАТЬ ЗАМЕТКУ",
    untitled = "Без заголовка",
    emptyNoteHint = "Пустая заметка...",
    titlePlaceholder = "Заголовок...",
    bodyPlaceholder = "Начни писать мысль, список или идею...",
    tapToEdit = "НАЖМИ ДЛЯ РЕДАКТИРОВАНИЯ",
    pinnedBadge = "PIN",
    pin = "Закрепить",
    unpin = "Открепить",
    share = "Поделиться",
    delete = "Удалить",
    deletedToast = "Заметка удалена",
    undo = "ВЕРНУТЬ",
    settingsTitle = "НАСТРОЙКИ",
    styleSectionTitle = "СТИЛЬ ЗАМЕТОК",
    styleDigitalTitle = "Цифровой",
    styleDigitalDesc = "Закруглённые квадратные тикеты с двумя пробитыми отверстиями на красной полоске",
    styleClassicTitle = "Классический",
    styleClassicDesc = "Физические листки блокнота с прорезанными кружками сверху и анимацией перелистывания",
    paperSectionTitle = "РАЗЛИНОВКА ЛИСТКОВ",
    paperDots = "Точки",
    paperLines = "Линии",
    paperBlank = "Чистый",
    themeSectionTitle = "ТЕМА ОФОРМЛЕНИЯ",
    themeDark = "OLED Тёмная",
    themeLight = "Бумага",
    themeSystem = "Система",
    textSizeTitle = "РАЗМЕР ТЕКСТА",
    sizeCompact = "Компакт",
    sizeStandard = "Обычный",
    sizeLarge = "Крупный",
    hapticsTitle = "Тактильный отклик",
    hapticsDesc = "Щелчки при перелистывании листков и нажатии тикетов",
    languageTitle = "ЯЗЫК ИНТЕРФЕЙСА",
    dataSectionTitle = "ЛОКАЛЬНАЯ КОПИЯ",
    exportJson = "Экспорт JSON",
    importJson = "Импорт JSON",
    exportSuccess = "Резервная копия сохранена",
    importSuccess = "Импортировано заметок:",
    importError = "Ошибка чтения JSON-файла",
    aboutTitle = "NOTHING BOOK // VER 1.1",
    aboutSubtitle = "100% оффлайн • SQLite • Без Google-сервисов",
    sheetWord = "ЛИСТ",
    ofWord = "/",
    wordsUnit = "СЛВ",
    charsUnit = "ЗНК",
    checklistTool = "Чекбокс",
    bulletTool = "Список",
    savedAuto = "АВТОСОХР.",
    aiSectionTitle = "ИИ ПОМОЩНИК (API)",
    aiConnected = "КЛЮЧ ЗАДАН",
    aiNotConfigured = "НЕТ КЛЮЧА",
    aiProviderLabel = "Провайдер",
    aiApiKeyLabel = "API-ключ",
    aiModelLabel = "Модель",
    aiCustomUrlLabel = "URL эндпоинта (OpenAI-compatible)",
    aiTestKeyButton = "Проверить ключ",
    aiTestingLabel = "Проверка...",
    aiTestOk = "Подключено",
    aiGuideTitle = "МИНИ-ГАЙД: КАК ВЗЯТЬ КЛЮЧ",
    aiOpenSite = "Открыть сайт",
    aiToolLabel = "AI",
    aiSheetTitle = "ИИ ПОМОЩНИК",
    aiNeedKeyMessage = "Чтобы пользоваться ИИ прямо в заметке, выбери провайдера и вставь API-ключ в Настройках.",
    aiGoToSettings = "Открыть Настройки",
    aiActionImprove = "Причесать текст",
    aiActionSummarize = "Краткий итог",
    aiActionChecklist = "В чеклист",
    aiActionContinue = "Продолжить",
    aiCustomPromptPlaceholder = "Свой запрос (например: переведи на английский)...",
    aiSendPrompt = "Запустить",
    aiGenerating = "ГЕНЕРАЦИЯ...",
    aiAppendResult = "Добавить вниз",
    aiReplaceResult = "Заменить текст",
    aiCancel = "Отмена"
)

private val EnStrings = AppStrings(
    appTitle = "NOTHING BOOK",
    digitalLabel = "DIGITAL",
    classicLabel = "CLASSIC",
    searchPlaceholder = "Search tickets & sheets...",
    newNote = "New Ticket",
    newSheet = "New Sheet",
    emptyTitle = "NO NOTES YET",
    emptySubtitle = "Create your first ticket or notepad sheet",
    emptySearchTitle = "NO MATCHES",
    emptySearchSubtitle = "Try a different search query",
    createFirstNote = "CREATE NOTE",
    untitled = "Untitled",
    emptyNoteHint = "Empty note...",
    titlePlaceholder = "Title...",
    bodyPlaceholder = "Start writing a thought, list, or memo...",
    tapToEdit = "TAP TO EDIT",
    pinnedBadge = "PIN",
    pin = "Pin",
    unpin = "Unpin",
    share = "Share",
    delete = "Delete",
    deletedToast = "Note deleted",
    undo = "UNDO",
    settingsTitle = "SETTINGS",
    styleSectionTitle = "NOTE STYLE",
    styleDigitalTitle = "Digital",
    styleDigitalDesc = "Rounded square tickets with two machine-punched holes on a signature red strip",
    styleClassicTitle = "Classic",
    styleClassicDesc = "Tactile notepad sheets with slotted punch holes at the top and 3D page-flip animations",
    paperSectionTitle = "SHEET RULING",
    paperDots = "Dots",
    paperLines = "Lines",
    paperBlank = "Blank",
    themeSectionTitle = "APPEARANCE",
    themeDark = "OLED Dark",
    themeLight = "Paper Light",
    themeSystem = "System",
    textSizeTitle = "TEXT SCALE",
    sizeCompact = "Compact",
    sizeStandard = "Standard",
    sizeLarge = "Large",
    hapticsTitle = "Haptic Feedback",
    hapticsDesc = "Tactile clicks on page flips, ticket taps, and toggles",
    languageTitle = "LANGUAGE",
    dataSectionTitle = "LOCAL BACKUP",
    exportJson = "Export JSON",
    importJson = "Import JSON",
    exportSuccess = "Backup saved",
    importSuccess = "Imported notes:",
    importError = "Invalid backup JSON file",
    aboutTitle = "NOTHING BOOK // VER 1.1",
    aboutSubtitle = "100% Offline • Local SQLite • Zero Google Bloat",
    sheetWord = "SHEET",
    ofWord = "/",
    wordsUnit = "WRD",
    charsUnit = "CHR",
    checklistTool = "Checklist",
    bulletTool = "Bullet",
    savedAuto = "AUTO-SAVED",
    aiSectionTitle = "AI ASSISTANT (API)",
    aiConnected = "KEY SAVED",
    aiNotConfigured = "NO KEY",
    aiProviderLabel = "Provider",
    aiApiKeyLabel = "API Key",
    aiModelLabel = "Model",
    aiCustomUrlLabel = "Endpoint URL (OpenAI-compatible)",
    aiTestKeyButton = "Test Key",
    aiTestingLabel = "Testing...",
    aiTestOk = "Connected",
    aiGuideTitle = "MINI-GUIDE: HOW TO GET A KEY",
    aiOpenSite = "Open website",
    aiToolLabel = "AI",
    aiSheetTitle = "AI ASSISTANT",
    aiNeedKeyMessage = "To use AI inside notes, pick a provider and paste your API key in Settings.",
    aiGoToSettings = "Open Settings",
    aiActionImprove = "Polish text",
    aiActionSummarize = "Summarize",
    aiActionChecklist = "To checklist",
    aiActionContinue = "Continue",
    aiCustomPromptPlaceholder = "Custom prompt (e.g. translate to English)...",
    aiSendPrompt = "Run",
    aiGenerating = "GENERATING...",
    aiAppendResult = "Append",
    aiReplaceResult = "Replace text",
    aiCancel = "Cancel"
)

fun stringsFor(language: AppLanguage): AppStrings = when (language) {
    AppLanguage.RU -> RuStrings
    AppLanguage.EN -> EnStrings
}

fun aiMiniGuideFor(provider: AiProvider, language: AppLanguage): String = when (language) {
    AppLanguage.RU -> when (provider) {
        AiProvider.GEMINI ->
            "1. Зайди на сайт Google AI Studio (aistudio.google.com) и войди в аккаунт.\n" +
            "2. Нажми «Get API key» → «Create API key».\n" +
            "3. Скопируй ключ и вставь в поле выше — всё!"
        AiProvider.GROQ ->
            "1. Зайди на console.groq.com и войди (есть бесплатный лимит).\n" +
            "2. Открой вкладку «API Keys» → «Create API Key».\n" +
            "3. Скопируй ключ (gsk_...) и вставь сюда — всё!"
        AiProvider.OPENAI ->
            "1. Зайди на platform.openai.com и авторизуйся.\n" +
            "2. Открой «API keys» → «Create new secret key».\n" +
            "3. Скопируй ключ (sk-...) и вставь в поле выше — всё!"
        AiProvider.OPENROUTER ->
            "1. Зайди на openrouter.ai и войди в аккаунт.\n" +
            "2. Открой меню «Keys» → «Create Key».\n" +
            "3. Скопируй ключ (sk-or-...) и вставь сюда — всё!"
        AiProvider.CUSTOM ->
            "Введи полный URL эндпоинта формата /v1/chat/completions, название модели и API-ключ (подойдёт DeepSeek, локальный Ollama или любой OpenAI-совместимый прокси)."
    }
    AppLanguage.EN -> when (provider) {
        AiProvider.GEMINI ->
            "1. Go to Google AI Studio (aistudio.google.com) and sign in.\n" +
            "2. Click «Get API key» → «Create API key».\n" +
            "3. Copy the key and paste it above — done!"
        AiProvider.GROQ ->
            "1. Open console.groq.com and sign in (has a fast free tier).\n" +
            "2. Go to «API Keys» → «Create API Key».\n" +
            "3. Copy the key (gsk_...) and paste it above — done!"
        AiProvider.OPENAI ->
            "1. Open platform.openai.com and sign in.\n" +
            "2. Go to «API keys» → «Create new secret key».\n" +
            "3. Copy the key (sk-...) and paste it above — done!"
        AiProvider.OPENROUTER ->
            "1. Open openrouter.ai and sign in.\n" +
            "2. Go to «Keys» → «Create Key».\n" +
            "3. Copy the key (sk-or-...) and paste it above — done!"
        AiProvider.CUSTOM ->
            "Enter a full OpenAI-compatible /v1/chat/completions URL, model name, and API key (works with DeepSeek, local Ollama, or custom proxies)."
    }
}
