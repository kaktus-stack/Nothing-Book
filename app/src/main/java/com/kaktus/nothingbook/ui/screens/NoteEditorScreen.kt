package com.kaktus.nothingbook.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.FormatListBulleted
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckBox
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kaktus.nothingbook.data.AiClient
import com.kaktus.nothingbook.data.AppSettings
import com.kaktus.nothingbook.data.Note
import com.kaktus.nothingbook.data.NoteChecklistHelper
import com.kaktus.nothingbook.data.NoteStyle
import com.kaktus.nothingbook.ui.components.ClassicSheetBackgroundCanvas
import com.kaktus.nothingbook.ui.components.DateFormatUtil
import com.kaktus.nothingbook.ui.components.DigitalPunchedRedStrip
import com.kaktus.nothingbook.ui.components.NothingDotBackground
import com.kaktus.nothingbook.ui.components.NothingPulseDot
import com.kaktus.nothingbook.ui.components.triggerNothingHaptic
import com.kaktus.nothingbook.ui.i18n.AppStrings
import com.kaktus.nothingbook.ui.theme.LocalNothingColors
import com.kaktus.nothingbook.ui.theme.NothingTypography
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalSharedTransitionApi::class, ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun NoteEditorScreen(
    initialNote: Note,
    serialIndex: Int,
    settings: AppSettings,
    strings: AppStrings,
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope,
    onSave: (Note) -> Unit,
    onDelete: (Note) -> Unit,
    onOpenSettings: () -> Unit,
    onBack: () -> Unit
) {
    val colors = LocalNothingColors.current
    val context = LocalContext.current
    val view = LocalView.current
    val scope = rememberCoroutineScope()

    var title by remember(initialNote.id) { mutableStateOf(initialNote.title) }
    var bodyField by remember(initialNote.id) {
        mutableStateOf(
            TextFieldValue(
                text = initialNote.content,
                selection = TextRange(initialNote.content.length)
            )
        )
    }
    var isPinned by remember(initialNote.id) { mutableStateOf(initialNote.isPinned) }
    var isDeleting by remember(initialNote.id) { mutableStateOf(false) }
    var hasExited by remember(initialNote.id) { mutableStateOf(false) }
    var showAiSheet by remember { mutableStateOf(false) }

    // Tear-off / collapse animation on delete
    val deleteProgress = remember { Animatable(0f) }

    fun buildUpdatedNote(): Note = initialNote.copy(
        title = title.trimEnd(),
        content = bodyField.text,
        isPinned = isPinned,
        updatedAt = System.currentTimeMillis()
    )

    // Debounced auto-save while typing
    LaunchedEffect(title, bodyField.text, isPinned) {
        if (isDeleting) return@LaunchedEffect
        val changed = title != initialNote.title ||
            bodyField.text != initialNote.content ||
            isPinned != initialNote.isPinned
        if (changed) {
            delay(250L)
            val updated = buildUpdatedNote()
            if (!updated.isBlank) {
                onSave(updated)
            }
        }
    }

    // Flush save or discard blank draft on exit
    fun handleExit() {
        if (isDeleting || hasExited) return
        hasExited = true
        val current = buildUpdatedNote()
        if (current.isBlank) {
            onDelete(initialNote)
        } else {
            onSave(current)
        }
        onBack()
    }

    DisposableEffect(initialNote.id) {
        onDispose {
            if (!isDeleting && !hasExited) {
                val current = buildUpdatedNote()
                if (!current.isBlank) {
                    onSave(current)
                }
            }
        }
    }

    BackHandler {
        handleExit()
    }

    val textMult = settings.textScale.multiplier
    val cardShape = RoundedCornerShape(22.dp)

    NothingDotBackground {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            with(sharedTransitionScope) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .sharedBounds(
                            sharedContentState = rememberSharedContentState(
                                key = "note_container_${initialNote.id}"
                            ),
                            animatedVisibilityScope = animatedVisibilityScope
                        )
                        .graphicsLayer {
                            compositingStrategy = CompositingStrategy.Offscreen
                            val p = deleteProgress.value
                            if (p > 0f) {
                                translationY = p * 280.dp.toPx()
                                rotationZ = p * 7f
                                alpha = (1f - p).coerceIn(0f, 1f)
                            }
                        }
                        .clip(cardShape)
                ) {
                    // Style-matched physical container
                    if (settings.noteStyle == NoteStyle.CLASSIC) {
                        ClassicSheetBackgroundCanvas(
                            paperPattern = settings.paperPattern,
                            headerHeight = 52.dp,
                            cornerRadius = 22.dp,
                            isPinned = isPinned,
                            holeCount = 6
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(colors.surface, cardShape)
                                .border(1.dp, colors.border, cardShape)
                        )
                    }

                    Column(modifier = Modifier.fillMaxSize()) {
                        // Top hardware header (Red machine-punched strip for Digital, or spacing under cutout holes for Classic)
                        if (settings.noteStyle == NoteStyle.DIGITAL) {
                            DigitalPunchedRedStrip(
                                serialLabel = "#${serialIndex.toString().padStart(2, '0')}",
                                isPinned = isPinned,
                                stripHeight = 44.dp,
                                holeRadius = 7.5.dp,
                                cornerRadius = 22.dp
                            )
                        } else {
                            Spacer(modifier = Modifier.height(54.dp))
                        }

                        // Action toolbar inside the sheet / ticket
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                EditorActionButton(
                                    onClick = {
                                        view.triggerNothingHaptic(settings.hapticsEnabled)
                                        handleExit()
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                        contentDescription = "Back",
                                        tint = colors.textPrimary,
                                        modifier = Modifier.size(19.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.width(10.dp))

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    NothingPulseDot(size = 6.dp)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = strings.savedAuto,
                                        style = NothingTypography.monoLabel.copy(
                                            color = colors.textTertiary,
                                            fontSize = 10.sp
                                        )
                                    )
                                }
                            }

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                EditorActionButton(
                                    highlighted = isPinned,
                                    onClick = {
                                        view.triggerNothingHaptic(settings.hapticsEnabled)
                                        isPinned = !isPinned
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.PushPin,
                                        contentDescription = if (isPinned) strings.unpin else strings.pin,
                                        tint = if (isPinned) Color.White else colors.textPrimary,
                                        modifier = Modifier.size(17.dp)
                                    )
                                }

                                EditorActionButton(
                                    onClick = {
                                        view.triggerNothingHaptic(settings.hapticsEnabled)
                                        val shareText = buildString {
                                            if (title.isNotBlank()) {
                                                appendLine(title.trim())
                                                appendLine()
                                            }
                                            append(bodyField.text.trim())
                                        }.trim()
                                        if (shareText.isNotEmpty()) {
                                            val intent = Intent(Intent.ACTION_SEND).apply {
                                                type = "text/plain"
                                                putExtra(Intent.EXTRA_SUBJECT, title)
                                                putExtra(Intent.EXTRA_TEXT, shareText)
                                            }
                                            context.startActivity(
                                                Intent.createChooser(intent, strings.share)
                                            )
                                        }
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Share,
                                        contentDescription = strings.share,
                                        tint = colors.textPrimary,
                                        modifier = Modifier.size(17.dp)
                                    )
                                }

                                EditorActionButton(
                                    onClick = {
                                        if (isDeleting) return@EditorActionButton
                                        isDeleting = true
                                        view.triggerNothingHaptic(settings.hapticsEnabled, strong = true)
                                        scope.launch {
                                            deleteProgress.animateTo(
                                                1f,
                                                animationSpec = tween(240)
                                            )
                                            onDelete(buildUpdatedNote())
                                            onBack()
                                        }
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = strings.delete,
                                        tint = colors.red,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }

                        // Scrollable Title + Body editing surface
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .verticalScroll(rememberScrollState())
                                .padding(horizontal = 20.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = DateFormatUtil.formatShort(initialNote.updatedAt, settings.language),
                                style = NothingTypography.monoMeta.copy(
                                    color = colors.textTertiary,
                                    fontSize = 10.5.sp
                                )
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            Box(modifier = Modifier.fillMaxWidth()) {
                                if (title.isEmpty()) {
                                    Text(
                                        text = strings.titlePlaceholder,
                                        style = NothingTypography.editorTitle.copy(
                                            fontSize = (24f * textMult).sp,
                                            lineHeight = (30f * textMult).sp,
                                            color = colors.textTertiary
                                        )
                                    )
                                }
                                BasicTextField(
                                    value = title,
                                    onValueChange = { title = it },
                                    cursorBrush = SolidColor(colors.red),
                                    textStyle = NothingTypography.editorTitle.copy(
                                        fontSize = (24f * textMult).sp,
                                        lineHeight = (30f * textMult).sp,
                                        color = colors.textPrimary
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(1.dp)
                                    .background(colors.border.copy(alpha = 0.7f))
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 360.dp)
                            ) {
                                if (bodyField.text.isEmpty()) {
                                    Text(
                                        text = strings.bodyPlaceholder,
                                        style = NothingTypography.editorBody.copy(
                                            fontSize = (16f * textMult).sp,
                                            lineHeight = (25f * textMult).sp,
                                            color = colors.textTertiary
                                        )
                                    )
                                }
                                BasicTextField(
                                    value = bodyField,
                                    onValueChange = { bodyField = it },
                                    cursorBrush = SolidColor(colors.red),
                                    textStyle = NothingTypography.editorBody.copy(
                                        fontSize = (16f * textMult).sp,
                                        lineHeight = (25f * textMult).sp,
                                        color = colors.textPrimary
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .defaultMinSize(minHeight = 360.dp)
                                )
                            }
                        }

                        // Bottom Quick Formatting & Telemetry Bar
                        val currentPreviewNote = Note(
                            title = title,
                            content = bodyField.text
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(1.dp)
                                .background(colors.border)
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(colors.surfaceElevated.copy(alpha = 0.85f))
                                .padding(horizontal = 14.dp, vertical = 9.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                QuickFormatChip(
                                    icon = Icons.Rounded.CheckBox,
                                    label = strings.checklistTool,
                                    onClick = {
                                        view.triggerNothingHaptic(settings.hapticsEnabled)
                                        val (updated, newCursor) = NoteChecklistHelper
                                            .toggleChecklistOnCurrentLine(
                                                bodyField.text,
                                                bodyField.selection.start
                                            )
                                        bodyField = TextFieldValue(
                                            text = updated,
                                            selection = TextRange(newCursor)
                                        )
                                    }
                                )
                                QuickFormatChip(
                                    icon = Icons.AutoMirrored.Rounded.FormatListBulleted,
                                    label = strings.bulletTool,
                                    onClick = {
                                        view.triggerNothingHaptic(settings.hapticsEnabled)
                                        val cursor = bodyField.selection.start.coerceIn(0, bodyField.text.length)
                                        val prefix = if (cursor == 0 || bodyField.text[cursor - 1] == '\n') "• " else "\n• "
                                        val updated = buildString {
                                            append(bodyField.text, 0, cursor)
                                            append(prefix)
                                            append(bodyField.text, cursor, bodyField.text.length)
                                        }
                                        bodyField = TextFieldValue(
                                            text = updated,
                                            selection = TextRange(cursor + prefix.length)
                                        )
                                    }
                                )
                                QuickFormatChip(
                                    icon = Icons.Rounded.AutoAwesome,
                                    label = strings.aiToolLabel,
                                    highlighted = settings.isAiConfigured,
                                    onClick = {
                                        view.triggerNothingHaptic(settings.hapticsEnabled)
                                        showAiSheet = true
                                    }
                                )
                            }

                            Text(
                                text = "${currentPreviewNote.wordCount()} ${strings.wordsUnit} // ${currentPreviewNote.charCount()} ${strings.charsUnit}",
                                style = NothingTypography.monoMeta.copy(
                                    color = colors.textTertiary,
                                    fontSize = 10.sp
                                )
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAiSheet) {
        AiAssistantBottomSheet(
            settings = settings,
            strings = strings,
            noteTitle = title,
            noteContent = bodyField.text,
            onOpenSettings = {
                showAiSheet = false
                val current = buildUpdatedNote()
                if (!current.isBlank) {
                    onSave(current)
                }
                hasExited = true
                onOpenSettings()
            },
            onAppendText = { addition ->
                val separator = when {
                    bodyField.text.isBlank() -> ""
                    bodyField.text.endsWith("\n\n") -> ""
                    bodyField.text.endsWith("\n") -> "\n"
                    else -> "\n\n"
                }
                val nextText = bodyField.text + separator + addition
                bodyField = TextFieldValue(
                    text = nextText,
                    selection = TextRange(nextText.length)
                )
                showAiSheet = false
            },
            onReplaceText = { replacement ->
                bodyField = TextFieldValue(
                    text = replacement,
                    selection = TextRange(replacement.length)
                )
                showAiSheet = false
            },
            onDismiss = { showAiSheet = false }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun AiAssistantBottomSheet(
    settings: AppSettings,
    strings: AppStrings,
    noteTitle: String,
    noteContent: String,
    onOpenSettings: () -> Unit,
    onAppendText: (String) -> Unit,
    onReplaceText: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = LocalNothingColors.current
    val view = LocalView.current
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var customPrompt by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var aiResult by remember { mutableStateOf<String?>(null) }
    var aiError by remember { mutableStateOf<String?>(null) }

    fun runInstruction(instruction: String) {
        if (isLoading) return
        view.triggerNothingHaptic(settings.hapticsEnabled)
        isLoading = true
        aiResult = null
        aiError = null
        scope.launch {
            AiClient.processNote(
                settings = settings,
                noteTitle = noteTitle,
                noteContent = noteContent,
                instruction = instruction,
                language = settings.language
            ).onSuccess { text ->
                aiResult = text
            }.onFailure { err ->
                aiError = err.message ?: "Request failed"
            }
            isLoading = false
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.surface,
        contentColor = colors.textPrimary,
        dragHandle = null
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 20.dp, vertical = 18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    NothingPulseDot(size = 7.dp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = strings.aiSheetTitle,
                        style = NothingTypography.dotCounter.copy(
                            color = colors.textPrimary,
                            fontSize = 15.sp
                        )
                    )
                    if (settings.isAiConfigured) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "${settings.aiProvider.displayName} // ${settings.activeAiModel}",
                            style = NothingTypography.monoMeta.copy(
                                color = colors.textTertiary,
                                fontSize = 10.sp
                            ),
                            maxLines = 1
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(colors.surfaceElevated)
                        .border(1.dp, colors.border, CircleShape)
                        .clickable(onClick = onDismiss),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = strings.aiCancel,
                        tint = colors.textSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (!settings.isAiConfigured) {
                Text(
                    text = strings.aiNeedKeyMessage,
                    style = NothingTypography.cardBody.copy(
                        color = colors.textSecondary,
                        fontSize = 13.sp
                    )
                )
                Spacer(modifier = Modifier.height(16.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(CircleShape)
                        .background(colors.red)
                        .clickable {
                            view.triggerNothingHaptic(settings.hapticsEnabled)
                            onOpenSettings()
                        }
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = strings.aiGoToSettings.uppercase(),
                        style = NothingTypography.monoLabel.copy(color = Color.White)
                    )
                }
            } else {
                // Quick 1-tap AI Actions
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AiQuickActionPill(strings.aiActionImprove) {
                        runInstruction(strings.aiActionImprove)
                    }
                    AiQuickActionPill(strings.aiActionSummarize) {
                        runInstruction(strings.aiActionSummarize)
                    }
                    AiQuickActionPill(strings.aiActionChecklist) {
                        runInstruction("${strings.aiActionChecklist} (- [ ] item)")
                    }
                    AiQuickActionPill(strings.aiActionContinue) {
                        runInstruction(strings.aiActionContinue)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Custom prompt bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(colors.surfaceElevated)
                        .border(1.dp, colors.borderStrong, RoundedCornerShape(14.dp))
                        .padding(start = 14.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        if (customPrompt.isEmpty()) {
                            Text(
                                text = strings.aiCustomPromptPlaceholder,
                                style = NothingTypography.cardBody.copy(
                                    color = colors.textTertiary,
                                    fontSize = 13.sp
                                ),
                                maxLines = 1
                            )
                        }
                        BasicTextField(
                            value = customPrompt,
                            onValueChange = { customPrompt = it },
                            singleLine = true,
                            cursorBrush = SolidColor(colors.red),
                            textStyle = NothingTypography.cardBody.copy(
                                color = colors.textPrimary,
                                fontSize = 13.sp
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(if (customPrompt.isNotBlank() && !isLoading) colors.red else colors.surface)
                            .clickable(enabled = customPrompt.isNotBlank() && !isLoading) {
                                runInstruction(customPrompt.trim())
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Send,
                            contentDescription = strings.aiSendPrompt,
                            tint = if (customPrompt.isNotBlank()) Color.White else colors.textTertiary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                if (isLoading) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = colors.red
                        )
                        Text(
                            text = strings.aiGenerating,
                            style = NothingTypography.monoLabel.copy(color = colors.textSecondary)
                        )
                    }
                }

                if (aiError != null) {
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = aiError!!,
                        style = NothingTypography.monoMeta.copy(
                            color = colors.red,
                            fontSize = 11.5.sp
                        )
                    )
                }

                if (aiResult != null) {
                    Spacer(modifier = Modifier.height(14.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 60.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(colors.surfaceElevated)
                            .border(1.dp, colors.border, RoundedCornerShape(14.dp))
                            .padding(12.dp)
                    ) {
                        Text(
                            text = aiResult!!,
                            style = NothingTypography.cardBody.copy(
                                color = colors.textPrimary,
                                fontSize = 13.sp,
                                lineHeight = 19.sp
                            ),
                            modifier = Modifier.verticalScroll(rememberScrollState())
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(CircleShape)
                                .background(colors.surfaceElevated)
                                .border(1.dp, colors.borderStrong, CircleShape)
                                .clickable {
                                    view.triggerNothingHaptic(settings.hapticsEnabled)
                                    onAppendText(aiResult!!)
                                }
                                .padding(vertical = 11.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = strings.aiAppendResult,
                                style = NothingTypography.monoMeta.copy(color = colors.textPrimary)
                            )
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(CircleShape)
                                .background(colors.red)
                                .clickable {
                                    view.triggerNothingHaptic(settings.hapticsEnabled, strong = true)
                                    onReplaceText(aiResult!!)
                                }
                                .padding(vertical = 11.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = strings.aiReplaceResult,
                                style = NothingTypography.monoMeta.copy(color = Color.White)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AiQuickActionPill(
    label: String,
    onClick: () -> Unit
) {
    val colors = LocalNothingColors.current
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(colors.surfaceElevated)
            .border(1.dp, colors.borderStrong, CircleShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Text(
            text = label,
            style = NothingTypography.monoMeta.copy(
                color = colors.textPrimary,
                fontSize = 11.sp
            )
        )
    }
}

@Composable
private fun EditorActionButton(
    highlighted: Boolean = false,
    onClick: () -> Unit,
    content: @Composable () -> Unit
) {
    val colors = LocalNothingColors.current
    Box(
        modifier = Modifier
            .size(36.dp)
            .clip(CircleShape)
            .background(if (highlighted) colors.red else colors.surfaceElevated)
            .border(1.dp, if (highlighted) colors.red else colors.border, CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

@Composable
private fun QuickFormatChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    highlighted: Boolean = false,
    onClick: () -> Unit
) {
    val colors = LocalNothingColors.current
    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(if (highlighted) colors.redSoft else colors.surface)
            .border(1.dp, if (highlighted) colors.red else colors.border, CircleShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = colors.red,
            modifier = Modifier.size(14.dp)
        )
        Text(
            text = label,
            style = NothingTypography.monoMeta.copy(
                color = colors.textPrimary,
                fontSize = 10.5.sp
            )
        )
    }
}
