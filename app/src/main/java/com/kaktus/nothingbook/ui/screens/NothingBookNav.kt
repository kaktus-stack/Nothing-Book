package com.kaktus.nothingbook.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import com.kaktus.nothingbook.data.Note
import com.kaktus.nothingbook.data.NoteRepository
import com.kaktus.nothingbook.data.SettingsRepository
import com.kaktus.nothingbook.ui.i18n.stringsFor
import com.kaktus.nothingbook.ui.theme.NothingBookTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

sealed interface ScreenRoute {
    data object Home : ScreenRoute
    data class Editor(val note: Note, val serialIndex: Int) : ScreenRoute
    data object Settings : ScreenRoute
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun NothingBookRoot(
    noteRepository: NoteRepository,
    settingsRepository: SettingsRepository
) {
    val notes by noteRepository.notes.collectAsState()
    val settings by settingsRepository.settings.collectAsState()
    val strings = stringsFor(settings.language)
    val scope = rememberCoroutineScope()

    var route by remember { mutableStateOf<ScreenRoute>(ScreenRoute.Home) }
    var recentlyDeleted by remember { mutableStateOf<Note?>(null) }
    var focusNoteId by remember { mutableStateOf<String?>(null) }

    // Auto-dismiss Undo delete toast after 4.5 seconds
    LaunchedEffect(recentlyDeleted) {
        if (recentlyDeleted != null) {
            delay(4500L)
            recentlyDeleted = null
        }
    }

    NothingBookTheme(appTheme = settings.appTheme) {
        SharedTransitionLayout {
            AnimatedContent(
                targetState = route,
                transitionSpec = {
                    when {
                        targetState is ScreenRoute.Settings -> {
                            (slideInHorizontally(
                                initialOffsetX = { it / 3 },
                                animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy)
                            ) + fadeIn(tween(220))) togetherWith (slideOutHorizontally(
                                targetOffsetX = { -it / 5 }
                            ) + fadeOut(tween(180)))
                        }
                        initialState is ScreenRoute.Settings -> {
                            (slideInHorizontally(
                                initialOffsetX = { -it / 5 }
                            ) + fadeIn(tween(220))) togetherWith (slideOutHorizontally(
                                targetOffsetX = { it / 3 }
                            ) + fadeOut(tween(180)))
                        }
                        else -> {
                            fadeIn(tween(240)) togetherWith fadeOut(tween(200))
                        }
                    }
                },
                label = "root_navigation"
            ) { currentRoute ->
                when (currentRoute) {
                    is ScreenRoute.Home -> {
                        HomeScreen(
                            notes = notes,
                            focusNoteId = focusNoteId,
                            settings = settings,
                            strings = strings,
                            recentlyDeletedNote = recentlyDeleted,
                            sharedTransitionScope = this@SharedTransitionLayout,
                            animatedVisibilityScope = this@AnimatedContent,
                            onNoteClick = { note ->
                                val idx = notes.indexOfFirst { it.id == note.id }.let {
                                    if (it >= 0) it + 1 else 1
                                }
                                route = ScreenRoute.Editor(note = note, serialIndex = idx)
                            },
                            onCreateNote = {
                                val fresh = Note()
                                focusNoteId = fresh.id
                                route = ScreenRoute.Editor(
                                    note = fresh,
                                    serialIndex = notes.size + 1
                                )
                            },
                            onTogglePin = { note ->
                                scope.launch {
                                    noteRepository.togglePin(note.id)
                                }
                            },
                            onQuickStyleChange = { style ->
                                settingsRepository.updateStyle(style)
                            },
                            onOpenSettings = {
                                route = ScreenRoute.Settings
                            },
                            onUndoDelete = {
                                val restoreTarget = recentlyDeleted ?: return@HomeScreen
                                recentlyDeleted = null
                                focusNoteId = restoreTarget.id
                                scope.launch {
                                    noteRepository.restoreNote(restoreTarget)
                                }
                            },
                            onConsumedFocusNote = {
                                focusNoteId = null
                            }
                        )
                    }

                    is ScreenRoute.Editor -> {
                        NoteEditorScreen(
                            initialNote = currentRoute.note,
                            serialIndex = currentRoute.serialIndex,
                            settings = settings,
                            strings = strings,
                            sharedTransitionScope = this@SharedTransitionLayout,
                            animatedVisibilityScope = this@AnimatedContent,
                            onSave = { updated ->
                                scope.launch {
                                    noteRepository.saveNote(updated)
                                }
                            },
                            onDelete = { target ->
                                scope.launch {
                                    noteRepository.deleteNote(target.id)
                                }
                                if (!target.isBlank) {
                                    recentlyDeleted = target
                                }
                            },
                            onOpenSettings = {
                                route = ScreenRoute.Settings
                            },
                            onBack = {
                                route = ScreenRoute.Home
                            }
                        )
                    }

                    is ScreenRoute.Settings -> {
                        SettingsScreen(
                            settings = settings,
                            strings = strings,
                            onUpdateStyle = settingsRepository::updateStyle,
                            onUpdatePaperPattern = settingsRepository::updatePaperPattern,
                            onUpdateTheme = settingsRepository::updateTheme,
                            onUpdateTextScale = settingsRepository::updateTextScale,
                            onUpdateHaptics = settingsRepository::updateHaptics,
                            onUpdateLanguage = settingsRepository::updateLanguage,
                            onUpdateAiProvider = settingsRepository::updateAiProvider,
                            onUpdateAiApiKey = settingsRepository::updateAiApiKey,
                            onUpdateAiModel = settingsRepository::updateAiModel,
                            onUpdateAiCustomUrl = settingsRepository::updateAiCustomUrl,
                            onExportJson = { noteRepository.exportJson() },
                            onImportNotes = { imported ->
                                scope.launch {
                                    noteRepository.importNotes(imported)
                                }
                            },
                            onBack = {
                                route = ScreenRoute.Home
                            }
                        )
                    }
                }
            }
        }
    }
}
