package com.kaktus.nothingbook.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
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
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kaktus.nothingbook.data.AiClient
import com.kaktus.nothingbook.data.AiProvider
import com.kaktus.nothingbook.data.AppLanguage
import com.kaktus.nothingbook.data.AppSettings
import com.kaktus.nothingbook.data.AppTheme
import com.kaktus.nothingbook.data.BackupSerializer
import com.kaktus.nothingbook.data.Note
import com.kaktus.nothingbook.data.NoteStyle
import com.kaktus.nothingbook.data.PaperPattern
import com.kaktus.nothingbook.data.TextScale
import com.kaktus.nothingbook.ui.components.ClassicSheetBackgroundCanvas
import com.kaktus.nothingbook.ui.components.DigitalPunchedRedStrip
import com.kaktus.nothingbook.ui.components.NothingDotBackground
import com.kaktus.nothingbook.ui.components.NothingPillSwitch
import com.kaktus.nothingbook.ui.components.NothingPulseDot
import com.kaktus.nothingbook.ui.components.triggerNothingHaptic
import com.kaktus.nothingbook.ui.i18n.AppStrings
import com.kaktus.nothingbook.ui.i18n.aiMiniGuideFor
import com.kaktus.nothingbook.ui.theme.LocalNothingColors
import com.kaktus.nothingbook.ui.theme.NothingTypography
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(
    settings: AppSettings,
    strings: AppStrings,
    onUpdateStyle: (NoteStyle) -> Unit,
    onUpdatePaperPattern: (PaperPattern) -> Unit,
    onUpdateTheme: (AppTheme) -> Unit,
    onUpdateTextScale: (TextScale) -> Unit,
    onUpdateHaptics: (Boolean) -> Unit,
    onUpdateLanguage: (AppLanguage) -> Unit,
    onUpdateAiProvider: (AiProvider) -> Unit,
    onUpdateAiApiKey: (AiProvider, String) -> Unit,
    onUpdateAiModel: (AiProvider, String) -> Unit,
    onUpdateAiCustomUrl: (String) -> Unit,
    onExportJson: () -> String,
    onImportNotes: (List<Note>) -> Unit,
    onBack: () -> Unit
) {
    val colors = LocalNothingColors.current
    val context = LocalContext.current
    val view = LocalView.current

    BackHandler { onBack() }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.use { stream ->
                    stream.write(onExportJson().toByteArray(Charsets.UTF_8))
                }
            }.onSuccess {
                Toast.makeText(context, strings.exportSuccess, Toast.LENGTH_SHORT).show()
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            val raw = runCatching {
                context.contentResolver.openInputStream(uri)?.bufferedReader()?.readText()
            }.getOrNull()
            if (raw != null) {
                BackupSerializer.importNotes(raw)
                    .onSuccess { imported ->
                        onImportNotes(imported)
                        Toast.makeText(
                            context,
                            "${strings.importSuccess} ${imported.size}",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                    .onFailure {
                        Toast.makeText(context, strings.importError, Toast.LENGTH_SHORT).show()
                    }
            }
        }
    }

    NothingDotBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
        ) {
            // Top bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(colors.surface)
                        .border(1.dp, colors.border, CircleShape)
                        .clickable {
                            view.triggerNothingHaptic(settings.hapticsEnabled)
                            onBack()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = colors.textPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(14.dp))
                Text(
                    text = strings.settingsTitle,
                    style = NothingTypography.dotBrand.copy(
                        color = colors.textPrimary,
                        fontSize = 20.sp
                    )
                )
                Spacer(modifier = Modifier.width(8.dp))
                NothingPulseDot(size = 7.dp)
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // 1. NOTE STYLE PICKER (DIGITAL VS CLASSIC WITH LIVE MINIATURE PREVIEWS)
                SettingsSection(title = strings.styleSectionTitle) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        StylePreviewOptionCard(
                            title = strings.styleDigitalTitle,
                            selected = settings.noteStyle == NoteStyle.DIGITAL,
                            hapticsEnabled = settings.hapticsEnabled,
                            onClick = { onUpdateStyle(NoteStyle.DIGITAL) },
                            preview = { DigitalMiniaturePreview() },
                            modifier = Modifier.weight(1f)
                        )
                        StylePreviewOptionCard(
                            title = strings.styleClassicTitle,
                            selected = settings.noteStyle == NoteStyle.CLASSIC,
                            hapticsEnabled = settings.hapticsEnabled,
                            onClick = { onUpdateStyle(NoteStyle.CLASSIC) },
                            preview = { ClassicMiniaturePreview(settings.paperPattern) },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = if (settings.noteStyle == NoteStyle.DIGITAL) {
                            strings.styleDigitalDesc
                        } else {
                            strings.styleClassicDesc
                        },
                        style = NothingTypography.cardBody.copy(
                            color = colors.textSecondary,
                            fontSize = 12.5.sp
                        )
                    )
                }

                // 2. CLASSIC PAPER RULING
                AnimatedVisibility(visible = settings.noteStyle == NoteStyle.CLASSIC) {
                    SettingsSection(title = strings.paperSectionTitle) {
                        SegmentedOptionRow(
                            options = listOf(
                                PaperPattern.DOTS to strings.paperDots,
                                PaperPattern.LINES to strings.paperLines,
                                PaperPattern.BLANK to strings.paperBlank
                            ),
                            selected = settings.paperPattern,
                            hapticsEnabled = settings.hapticsEnabled,
                            onSelect = onUpdatePaperPattern
                        )
                    }
                }

                // 3. APPEARANCE THEME
                SettingsSection(title = strings.themeSectionTitle) {
                    SegmentedOptionRow(
                        options = listOf(
                            AppTheme.DARK to strings.themeDark,
                            AppTheme.LIGHT to strings.themeLight,
                            AppTheme.SYSTEM to strings.themeSystem
                        ),
                        selected = settings.appTheme,
                        hapticsEnabled = settings.hapticsEnabled,
                        onSelect = onUpdateTheme
                    )
                }

                // 4. TEXT SCALE
                SettingsSection(title = strings.textSizeTitle) {
                    SegmentedOptionRow(
                        options = listOf(
                            TextScale.COMPACT to strings.sizeCompact,
                            TextScale.STANDARD to strings.sizeStandard,
                            TextScale.LARGE to strings.sizeLarge
                        ),
                        selected = settings.textScale,
                        hapticsEnabled = settings.hapticsEnabled,
                        onSelect = onUpdateTextScale
                    )
                }

                // 5. HAPTICS
                SettingsSection(title = null) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                            Text(
                                text = strings.hapticsTitle,
                                style = NothingTypography.cardTitle.copy(
                                    color = colors.textPrimary,
                                    fontSize = 15.sp
                                )
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = strings.hapticsDesc,
                                style = NothingTypography.cardBody.copy(
                                    color = colors.textSecondary,
                                    fontSize = 12.sp
                                )
                            )
                        }
                        NothingPillSwitch(
                            checked = settings.hapticsEnabled,
                            onCheckedChange = onUpdateHaptics,
                            hapticsEnabled = settings.hapticsEnabled
                        )
                    }
                }

                // 6. LANGUAGE
                SettingsSection(title = strings.languageTitle) {
                    SegmentedOptionRow(
                        options = listOf(
                            AppLanguage.RU to "Русский",
                            AppLanguage.EN to "English"
                        ),
                        selected = settings.language,
                        hapticsEnabled = settings.hapticsEnabled,
                        onSelect = onUpdateLanguage
                    )
                }

                // 7. AI ASSISTANT API & BEGINNER MINI-GUIDE
                AiSettingsSection(
                    settings = settings,
                    strings = strings,
                    onSelectProvider = onUpdateAiProvider,
                    onApiKeyChange = { key -> onUpdateAiApiKey(settings.aiProvider, key) },
                    onModelChange = { model -> onUpdateAiModel(settings.aiProvider, model) },
                    onCustomUrlChange = onUpdateAiCustomUrl
                )

                // 8. LOCAL JSON BACKUP
                SettingsSection(title = strings.dataSectionTitle) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ActionPillButton(
                            icon = Icons.Rounded.Upload,
                            label = strings.exportJson,
                            onClick = {
                                view.triggerNothingHaptic(settings.hapticsEnabled)
                                exportLauncher.launch("nothing_book_backup.json")
                            },
                            modifier = Modifier.weight(1f)
                        )
                        ActionPillButton(
                            icon = Icons.Rounded.Download,
                            label = strings.importJson,
                            onClick = {
                                view.triggerNothingHaptic(settings.hapticsEnabled)
                                importLauncher.launch(arrayOf("application/json", "*/*"))
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // 8. ABOUT SPEC BLOCK
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(colors.surface)
                        .border(1.dp, colors.border, RoundedCornerShape(18.dp))
                        .padding(16.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(colors.red)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = strings.aboutTitle,
                            style = NothingTypography.dotCounter.copy(
                                color = colors.textPrimary,
                                fontSize = 13.sp
                            )
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = strings.aboutSubtitle,
                        style = NothingTypography.monoMeta.copy(
                            color = colors.textSecondary,
                            fontSize = 11.sp
                        )
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun SettingsSection(
    title: String?,
    content: @Composable () -> Unit
) {
    val colors = LocalNothingColors.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(colors.surface)
            .border(1.dp, colors.border, RoundedCornerShape(20.dp))
            .padding(16.dp)
    ) {
        if (title != null) {
            Text(
                text = "// $title",
                style = NothingTypography.monoLabel.copy(
                    color = colors.textTertiary,
                    fontSize = 10.5.sp
                )
            )
            Spacer(modifier = Modifier.height(12.dp))
        }
        content()
    }
}

@Composable
private fun StylePreviewOptionCard(
    title: String,
    selected: Boolean,
    hapticsEnabled: Boolean,
    onClick: () -> Unit,
    preview: @Composable () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalNothingColors.current
    val view = LocalView.current
    val scale by animateFloatAsState(
        targetValue = if (selected) 1f else 0.97f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "style_card_scale"
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) colors.red else colors.border,
        label = "style_card_border"
    )

    Column(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(18.dp))
            .background(colors.surfaceElevated)
            .border(if (selected) 1.8.dp else 1.dp, borderColor, RoundedCornerShape(18.dp))
            .clickable {
                view.triggerNothingHaptic(hapticsEnabled, strong = true)
                onClick()
            }
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(92.dp),
            contentAlignment = Alignment.Center
        ) {
            preview()
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(if (selected) colors.red else colors.borderStrong)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = title,
                style = NothingTypography.cardTitle.copy(
                    color = if (selected) colors.textPrimary else colors.textSecondary,
                    fontSize = 14.sp
                )
            )
        }
    }
}

@Composable
private fun DigitalMiniaturePreview() {
    val colors = LocalNothingColors.current
    Box(
        modifier = Modifier
            .size(88.dp)
            .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
            .clip(RoundedCornerShape(14.dp))
            .background(colors.surface)
            .border(1.dp, colors.borderStrong, RoundedCornerShape(14.dp))
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            DigitalPunchedRedStrip(
                serialLabel = "#01",
                isPinned = false,
                stripHeight = 22.dp,
                holeRadius = 4.2.dp,
                cornerRadius = 14.dp
            )
            Column(
                modifier = Modifier.padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.7f)
                        .height(6.dp)
                        .clip(CircleShape)
                        .background(colors.textPrimary)
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.9f)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(colors.textTertiary)
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.6f)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(colors.textTertiary)
                )
            }
        }
    }
}

@Composable
private fun ClassicMiniaturePreview(paperPattern: PaperPattern) {
    val colors = LocalNothingColors.current
    Box(
        modifier = Modifier
            .width(82.dp)
            .height(88.dp)
    ) {
        // Underlying stacked page edge
        Box(
            modifier = Modifier
                .fillMaxSize()
                .offset(x = 4.dp, y = 4.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(colors.surface)
                .border(1.dp, colors.border, RoundedCornerShape(12.dp))
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                .clip(RoundedCornerShape(12.dp))
        ) {
            ClassicSheetBackgroundCanvas(
                paperPattern = paperPattern,
                headerHeight = 24.dp,
                cornerRadius = 12.dp,
                isPinned = false,
                holeCount = 4
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 32.dp, start = 10.dp, end = 10.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.65f)
                        .height(6.dp)
                        .clip(CircleShape)
                        .background(colors.textPrimary)
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.88f)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(colors.textTertiary)
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.55f)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(colors.textTertiary)
                )
            }
        }
    }
}

@Composable
private fun <T> SegmentedOptionRow(
    options: List<Pair<T, String>>,
    selected: T,
    hapticsEnabled: Boolean,
    onSelect: (T) -> Unit
) {
    val colors = LocalNothingColors.current
    val view = LocalView.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(CircleShape)
            .background(colors.surfaceElevated)
            .border(1.dp, colors.border, CircleShape)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        options.forEach { (value, label) ->
            val isSelected = value == selected
            val bg by animateColorAsState(
                targetValue = if (isSelected) colors.red else Color.Transparent,
                label = "seg_opt_bg"
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(CircleShape)
                    .background(bg)
                    .clickable {
                        view.triggerNothingHaptic(hapticsEnabled)
                        onSelect(value)
                    }
                    .padding(vertical = 9.dp, horizontal = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    style = NothingTypography.monoMeta.copy(
                        color = if (isSelected) Color.White else colors.textSecondary,
                        fontSize = 11.5.sp
                    ),
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun ActionPillButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalNothingColors.current
    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(colors.surfaceElevated)
            .border(1.dp, colors.borderStrong, CircleShape)
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp, horizontal = 12.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = colors.red,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            style = NothingTypography.monoMeta.copy(
                color = colors.textPrimary,
                fontSize = 11.5.sp
            ),
            maxLines = 1
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AiSettingsSection(
    settings: AppSettings,
    strings: AppStrings,
    onSelectProvider: (AiProvider) -> Unit,
    onApiKeyChange: (String) -> Unit,
    onModelChange: (String) -> Unit,
    onCustomUrlChange: (String) -> Unit
) {
    val colors = LocalNothingColors.current
    val context = LocalContext.current
    val view = LocalView.current
    val scope = rememberCoroutineScope()

    var showKey by remember { mutableStateOf(false) }
    var testing by remember { mutableStateOf(false) }
    var testStatus by remember(settings.aiProvider) { mutableStateOf<Pair<Boolean, String>?>(null) }

    val activeProvider = settings.aiProvider
    val currentKey = settings.aiApiKeys[activeProvider].orEmpty()
    val currentModel = settings.aiModels[activeProvider].orEmpty()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(colors.surface)
            .border(1.dp, colors.border, RoundedCornerShape(20.dp))
            .padding(16.dp)
    ) {
        // Section header with live configured badge
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "// ${strings.aiSectionTitle}",
                style = NothingTypography.monoLabel.copy(
                    color = colors.textTertiary,
                    fontSize = 10.5.sp
                )
            )
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(if (settings.isAiConfigured) colors.redSoft else colors.surfaceElevated)
                    .border(
                        1.dp,
                        if (settings.isAiConfigured) colors.red.copy(alpha = 0.6f) else colors.border,
                        RoundedCornerShape(6.dp)
                    )
                    .padding(horizontal = 7.dp, vertical = 3.dp)
            ) {
                Text(
                    text = if (settings.isAiConfigured) strings.aiConnected else strings.aiNotConfigured,
                    style = NothingTypography.monoLabel.copy(
                        color = if (settings.isAiConfigured) colors.red else colors.textTertiary,
                        fontSize = 9.5.sp
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = strings.aiProviderLabel,
            style = NothingTypography.monoMeta.copy(
                color = colors.textSecondary,
                fontSize = 11.sp
            )
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Provider pills
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AiProvider.entries.forEach { provider ->
                val selected = provider == activeProvider
                val hasKey = settings.aiApiKeys[provider]?.isNotBlank() == true
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if (selected) colors.red else colors.surfaceElevated)
                        .border(
                            1.dp,
                            if (selected) colors.red else colors.border,
                            CircleShape
                        )
                        .clickable {
                            view.triggerNothingHaptic(settings.hapticsEnabled)
                            onSelectProvider(provider)
                        }
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (hasKey && !selected) {
                        Box(
                            modifier = Modifier
                                .size(5.dp)
                                .clip(CircleShape)
                                .background(colors.red)
                        )
                    }
                    Text(
                        text = provider.displayName,
                        style = NothingTypography.monoMeta.copy(
                            color = if (selected) Color.White else colors.textPrimary,
                            fontSize = 11.5.sp
                        )
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // API Key Input
        Text(
            text = strings.aiApiKeyLabel,
            style = NothingTypography.monoMeta.copy(
                color = colors.textSecondary,
                fontSize = 11.sp
            )
        )
        Spacer(modifier = Modifier.height(6.dp))
        NothingSettingsTextField(
            value = currentKey,
            onValueChange = {
                testStatus = null
                onApiKeyChange(it)
            },
            placeholder = activeProvider.keyHint,
            visualTransformation = if (showKey) {
                VisualTransformation.None
            } else {
                PasswordVisualTransformation()
            },
            trailing = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (currentKey.isNotEmpty()) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .clickable {
                                    testStatus = null
                                    onApiKeyChange("")
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Clear key",
                                tint = colors.textSecondary,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .clickable { showKey = !showKey },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (showKey) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                            contentDescription = "Toggle key visibility",
                            tint = colors.textSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Model override input
        Text(
            text = strings.aiModelLabel,
            style = NothingTypography.monoMeta.copy(
                color = colors.textSecondary,
                fontSize = 11.sp
            )
        )
        Spacer(modifier = Modifier.height(6.dp))
        NothingSettingsTextField(
            value = currentModel,
            onValueChange = onModelChange,
            placeholder = activeProvider.defaultModel
        )

        // Custom URL input if CUSTOM provider is selected
        AnimatedVisibility(visible = activeProvider == AiProvider.CUSTOM) {
            Column {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = strings.aiCustomUrlLabel,
                    style = NothingTypography.monoMeta.copy(
                        color = colors.textSecondary,
                        fontSize = 11.sp
                    )
                )
                Spacer(modifier = Modifier.height(6.dp))
                NothingSettingsTextField(
                    value = settings.aiCustomBaseUrl,
                    onValueChange = onCustomUrlChange,
                    placeholder = activeProvider.endpointUrl
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Test connection button + status result
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(if (settings.isAiConfigured) colors.red else colors.surfaceElevated)
                    .border(
                        1.dp,
                        if (settings.isAiConfigured) colors.red else colors.border,
                        CircleShape
                    )
                    .clickable(enabled = settings.isAiConfigured && !testing) {
                        view.triggerNothingHaptic(settings.hapticsEnabled)
                        testing = true
                        testStatus = null
                        scope.launch {
                            val res = AiClient.testConnection(settings)
                            testing = false
                            testStatus = res.fold(
                                onSuccess = { true to "${strings.aiTestOk} (${settings.activeAiModel})" },
                                onFailure = { err -> false to (err.message ?: "Error") }
                            )
                        }
                    }
                    .padding(horizontal = 14.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (testing) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(14.dp),
                        strokeWidth = 2.dp,
                        color = Color.White
                    )
                } else {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = if (settings.isAiConfigured) Color.White else colors.textTertiary,
                        modifier = Modifier.size(14.dp)
                    )
                }
                Text(
                    text = if (testing) strings.aiTestingLabel else strings.aiTestKeyButton,
                    style = NothingTypography.monoMeta.copy(
                        color = if (settings.isAiConfigured) Color.White else colors.textTertiary,
                        fontSize = 11.5.sp
                    )
                )
            }

            if (testStatus != null) {
                val (ok, msg) = testStatus!!
                Text(
                    text = msg,
                    style = NothingTypography.monoMeta.copy(
                        color = if (ok) colors.textPrimary else colors.red,
                        fontSize = 11.sp
                    ),
                    maxLines = 2,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Plain-text beginner mini-guide card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(colors.surfaceElevated)
                .border(1.dp, colors.border, RoundedCornerShape(14.dp))
                .padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "// ${strings.aiGuideTitle}",
                    style = NothingTypography.monoLabel.copy(
                        color = colors.red,
                        fontSize = 10.sp
                    )
                )
                if (activeProvider.portalUrl.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(colors.surface)
                            .border(1.dp, colors.border, CircleShape)
                            .clickable {
                                view.triggerNothingHaptic(settings.hapticsEnabled)
                                runCatching {
                                    context.startActivity(
                                        Intent(Intent.ACTION_VIEW, Uri.parse(activeProvider.portalUrl))
                                    )
                                }
                            }
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = strings.aiOpenSite,
                            style = NothingTypography.monoMeta.copy(
                                color = colors.textPrimary,
                                fontSize = 10.sp
                            )
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                            contentDescription = strings.aiOpenSite,
                            tint = colors.red,
                            modifier = Modifier.size(11.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = aiMiniGuideFor(activeProvider, settings.language),
                style = NothingTypography.cardBody.copy(
                    color = colors.textSecondary,
                    fontSize = 12.sp,
                    lineHeight = 18.sp
                )
            )
        }
    }
}

@Composable
private fun NothingSettingsTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    trailing: (@Composable () -> Unit)? = null
) {
    val colors = LocalNothingColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(colors.surfaceElevated)
            .border(1.dp, colors.borderStrong, RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.CenterStart
        ) {
            if (value.isEmpty()) {
                Text(
                    text = placeholder,
                    style = NothingTypography.monoMeta.copy(
                        color = colors.textTertiary,
                        fontSize = 12.sp
                    ),
                    maxLines = 1
                )
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                visualTransformation = visualTransformation,
                cursorBrush = SolidColor(colors.red),
                textStyle = NothingTypography.monoMeta.copy(
                    color = colors.textPrimary,
                    fontSize = 12.sp
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }
        if (trailing != null) {
            Spacer(modifier = Modifier.width(6.dp))
            trailing()
        }
    }
}
