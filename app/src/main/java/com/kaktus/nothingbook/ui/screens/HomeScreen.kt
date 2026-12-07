package com.kaktus.nothingbook.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kaktus.nothingbook.data.AppSettings
import com.kaktus.nothingbook.data.Note
import com.kaktus.nothingbook.data.NoteQueryHelper
import com.kaktus.nothingbook.data.NoteStyle
import com.kaktus.nothingbook.ui.components.ClassicNotepadPager
import com.kaktus.nothingbook.ui.components.DigitalPunchedRedStrip
import com.kaktus.nothingbook.ui.components.DigitalTicketCard
import com.kaktus.nothingbook.ui.components.NothingCreateButton
import com.kaktus.nothingbook.ui.components.NothingDotBackground
import com.kaktus.nothingbook.ui.components.NothingPulseDot
import com.kaktus.nothingbook.ui.components.NothingSearchPill
import com.kaktus.nothingbook.ui.components.StyleQuickTogglePill
import com.kaktus.nothingbook.ui.components.triggerNothingHaptic
import com.kaktus.nothingbook.ui.i18n.AppStrings
import com.kaktus.nothingbook.ui.theme.LocalNothingColors
import com.kaktus.nothingbook.ui.theme.NothingTypography

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun HomeScreen(
    notes: List<Note>,
    focusNoteId: String?,
    settings: AppSettings,
    strings: AppStrings,
    recentlyDeletedNote: Note?,
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope,
    onNoteClick: (Note) -> Unit,
    onCreateNote: () -> Unit,
    onTogglePin: (Note) -> Unit,
    onQuickStyleChange: (NoteStyle) -> Unit,
    onOpenSettings: () -> Unit,
    onUndoDelete: () -> Unit,
    onConsumedFocusNote: () -> Unit
) {
    val colors = LocalNothingColors.current
    val view = LocalView.current

    var searchExpanded by rememberSaveable { mutableStateOf(false) }
    var searchQuery by rememberSaveable { mutableStateOf("") }

    val filteredNotes = NoteQueryHelper.filterNotes(notes, searchQuery)

    NothingDotBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            // Top Nothing OS Brand Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        NothingPulseDot(size = 8.dp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = strings.appTitle,
                            style = NothingTypography.dotBrand.copy(
                                color = colors.textPrimary,
                                fontSize = 20.sp
                            )
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(colors.redSoft)
                                .border(1.dp, colors.red.copy(alpha = 0.55f), RoundedCornerShape(6.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = notes.size.toString().padStart(2, '0'),
                                style = NothingTypography.dotCounter.copy(
                                    color = colors.red,
                                    fontSize = 11.sp
                                )
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = if (settings.noteStyle == NoteStyle.DIGITAL) {
                            "// ${strings.digitalLabel}"
                        } else {
                            "// ${strings.classicLabel}"
                        },
                        style = NothingTypography.monoLabel.copy(
                            color = colors.textTertiary,
                            fontSize = 10.sp
                        )
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StyleQuickTogglePill(
                        style = settings.noteStyle,
                        hapticsEnabled = settings.hapticsEnabled,
                        onSelect = onQuickStyleChange
                    )

                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(if (searchExpanded) colors.red else colors.surface)
                            .border(
                                1.dp,
                                if (searchExpanded) colors.red else colors.border,
                                CircleShape
                            )
                            .clickable {
                                view.triggerNothingHaptic(settings.hapticsEnabled)
                                searchExpanded = !searchExpanded
                                if (!searchExpanded) searchQuery = ""
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = "Search",
                            tint = if (searchExpanded) Color.White else colors.textPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(colors.surface)
                            .border(1.dp, colors.border, CircleShape)
                            .clickable {
                                view.triggerNothingHaptic(settings.hapticsEnabled)
                                onOpenSettings()
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = strings.settingsTitle,
                            tint = colors.textPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // Expandable Search Pill
            AnimatedVisibility(
                visible = searchExpanded,
                enter = expandVertically(spring(dampingRatio = Spring.DampingRatioLowBouncy)) + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                NothingSearchPill(
                    query = searchQuery,
                    placeholder = strings.searchPlaceholder,
                    onQueryChange = { searchQuery = it },
                    onClose = {
                        searchQuery = ""
                        searchExpanded = false
                    },
                    modifier = Modifier.padding(start = 18.dp, end = 18.dp, bottom = 12.dp)
                )
            }

            // Main Canvas: Digital Ticket Grid vs Classic Flipping Notepad Sheets
            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                if (filteredNotes.isEmpty()) {
                    EmptyNotesView(
                        isSearching = searchQuery.isNotBlank(),
                        strings = strings,
                        hapticsEnabled = settings.hapticsEnabled,
                        onCreateNote = onCreateNote
                    )
                } else {
                    AnimatedContent(
                        targetState = settings.noteStyle,
                        transitionSpec = {
                            (fadeIn(tween(260)) + scaleIn(
                                initialScale = 0.94f,
                                animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy)
                            )) togetherWith (fadeOut(tween(180)) + scaleOut(targetScale = 0.96f))
                        },
                        label = "style_switch_content"
                    ) { activeStyle ->
                        when (activeStyle) {
                            NoteStyle.DIGITAL -> {
                                Box(modifier = Modifier.fillMaxSize()) {
                                    LazyVerticalGrid(
                                        columns = GridCells.Fixed(2),
                                        contentPadding = PaddingValues(
                                            start = 16.dp,
                                            end = 16.dp,
                                            top = 4.dp,
                                            bottom = 96.dp
                                        ),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(12.dp),
                                        modifier = Modifier.fillMaxSize()
                                    ) {
                                        itemsIndexed(
                                            items = filteredNotes,
                                            key = { _, item -> item.id }
                                        ) { index, note ->
                                            with(sharedTransitionScope) {
                                                DigitalTicketCard(
                                                    note = note,
                                                    serialNumber = index + 1,
                                                    strings = strings,
                                                    language = settings.language,
                                                    textScale = settings.textScale.multiplier,
                                                    hapticsEnabled = settings.hapticsEnabled,
                                                    onClick = { onNoteClick(note) },
                                                    onPinToggle = { onTogglePin(note) },
                                                    modifier = Modifier
                                                        .animateItem(
                                                            fadeInSpec = tween(220),
                                                            fadeOutSpec = tween(180),
                                                            placementSpec = spring(
                                                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                                                stiffness = Spring.StiffnessMediumLow
                                                            )
                                                        )
                                                        .sharedBounds(
                                                            sharedContentState = rememberSharedContentState(
                                                                key = "note_container_${note.id}"
                                                            ),
                                                            animatedVisibilityScope = animatedVisibilityScope
                                                        )
                                                )
                                            }
                                        }
                                    }

                                    NothingCreateButton(
                                        label = strings.newNote,
                                        hapticsEnabled = settings.hapticsEnabled,
                                        onClick = onCreateNote,
                                        modifier = Modifier
                                            .align(Alignment.BottomEnd)
                                            .padding(end = 18.dp, bottom = 18.dp)
                                    )
                                }
                            }

                            NoteStyle.CLASSIC -> {
                                ClassicNotepadPager(
                                    notes = filteredNotes,
                                    focusNoteId = focusNoteId,
                                    paperPattern = settings.paperPattern,
                                    strings = strings,
                                    language = settings.language,
                                    textScale = settings.textScale.multiplier,
                                    hapticsEnabled = settings.hapticsEnabled,
                                    onNoteClick = onNoteClick,
                                    onTogglePin = onTogglePin,
                                    onCreateClick = onCreateNote,
                                    onConsumedFocusNote = onConsumedFocusNote,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }
                    }
                }

                // Undo delete pill toast
                androidx.compose.animation.AnimatedVisibility(
                    visible = recentlyDeletedNote != null,
                    enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                    exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(
                            bottom = if (settings.noteStyle == NoteStyle.CLASSIC) 76.dp else 84.dp,
                            start = 20.dp,
                            end = 20.dp
                        )
                ) {
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(colors.surfaceElevated)
                            .border(1.dp, colors.borderStrong, CircleShape)
                            .padding(horizontal = 18.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = strings.deletedToast,
                            style = NothingTypography.cardBody.copy(color = colors.textPrimary)
                        )
                        Text(
                            text = strings.undo,
                            style = NothingTypography.monoLabel.copy(color = colors.red),
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .clickable {
                                    view.triggerNothingHaptic(settings.hapticsEnabled)
                                    onUndoDelete()
                                }
                                .padding(horizontal = 6.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyNotesView(
    isSearching: Boolean,
    strings: AppStrings,
    hapticsEnabled: Boolean,
    onCreateNote: () -> Unit
) {
    val colors = LocalNothingColors.current
    val view = LocalView.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(28.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(colors.surface)
                .border(1.dp, colors.border, RoundedCornerShape(22.dp)),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            DigitalPunchedRedStrip(
                serialLabel = "#00",
                isPinned = false,
                stripHeight = 38.dp,
                holeRadius = 6.8.dp,
                cornerRadius = 22.dp
            )

            Column(
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "00",
                    style = NothingTypography.dotHeroNumber.copy(color = colors.textTertiary)
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = if (isSearching) strings.emptySearchTitle else strings.emptyTitle,
                    style = NothingTypography.monoLabel.copy(
                        color = colors.textPrimary,
                        fontSize = 13.sp
                    ),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (isSearching) strings.emptySearchSubtitle else strings.emptySubtitle,
                    style = NothingTypography.cardBody.copy(
                        color = colors.textSecondary,
                        fontSize = 13.sp
                    ),
                    textAlign = TextAlign.Center
                )
                if (!isSearching) {
                    Spacer(modifier = Modifier.height(20.dp))
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(colors.red)
                            .clickable {
                                view.triggerNothingHaptic(hapticsEnabled, strong = true)
                                onCreateNote()
                            }
                            .padding(horizontal = 18.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = strings.createFirstNote,
                            style = NothingTypography.monoLabel.copy(color = Color.White)
                        )
                    }
                }
            }
        }
    }
}
