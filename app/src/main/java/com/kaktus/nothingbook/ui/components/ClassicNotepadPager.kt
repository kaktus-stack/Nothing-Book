package com.kaktus.nothingbook.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.zIndex
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kaktus.nothingbook.data.AppLanguage
import com.kaktus.nothingbook.data.Note
import com.kaktus.nothingbook.data.PaperPattern
import com.kaktus.nothingbook.ui.i18n.AppStrings
import com.kaktus.nothingbook.ui.theme.LocalNothingColors
import com.kaktus.nothingbook.ui.theme.NothingTypography
import kotlinx.coroutines.launch
import kotlin.math.absoluteValue

/**
 * Interactive 3D flipping stack of notepad sheets with slotted punch holes along the top edge.
 */
@Composable
fun ClassicNotepadPager(
    notes: List<Note>,
    focusNoteId: String?,
    paperPattern: PaperPattern,
    strings: AppStrings,
    language: AppLanguage,
    textScale: Float,
    hapticsEnabled: Boolean,
    onNoteClick: (Note) -> Unit,
    onTogglePin: (Note) -> Unit,
    onCreateClick: () -> Unit,
    onConsumedFocusNote: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalNothingColors.current
    val view = LocalView.current
    val scope = rememberCoroutineScope()

    val pagerState = rememberPagerState(pageCount = { notes.size })

    // Scroll smoothly to newly created or edited note
    LaunchedEffect(focusNoteId, notes) {
        if (focusNoteId != null) {
            val targetIdx = notes.indexOfFirst { it.id == focusNoteId }
            if (targetIdx >= 0) {
                pagerState.animateScrollToPage(targetIdx)
                onConsumedFocusNote()
            }
        }
    }

    // Subtle haptic tick whenever user flips onto a new sheet
    LaunchedEffect(pagerState.settledPage) {
        if (notes.size > 1) {
            view.triggerNothingHaptic(hapticsEnabled)
        }
    }

    // Clamp pager index if list shrinks after delete/filter
    LaunchedEffect(notes.size) {
        if (notes.isNotEmpty() && pagerState.currentPage >= notes.size) {
            pagerState.animateScrollToPage((notes.size - 1).coerceAtLeast(0))
        }
    }

    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 6.dp)
        ) {
            // Underlying stacked pad backing sheets (inset below top cutout holes so holes show dot-grid cleanly)
            if (notes.size > 1) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(start = 10.dp, end = 10.dp, top = 54.dp)
                        .offset(y = 10.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(colors.surface)
                        .border(1.dp, colors.border, RoundedCornerShape(18.dp))
                )
            }
            if (notes.size > 2) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(start = 6.dp, end = 6.dp, top = 50.dp)
                        .offset(y = 5.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(colors.surfaceElevated)
                        .border(1.dp, colors.border, RoundedCornerShape(18.dp))
                )
            }

            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 2.dp),
                beyondViewportPageCount = 1,
                key = { idx -> notes[idx].id }
            ) { page ->
                val pageOffset = (pagerState.currentPage - page) + pagerState.currentPageOffsetFraction
                val absOffset = pageOffset.absoluteValue
                val note = notes[page]

                val enterBounce = remember(note.id) { Animatable(0.96f) }
                LaunchedEffect(note.id) {
                    enterBounce.animateTo(
                        1f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMediumLow
                        )
                    )
                }

                // Keep active/outgoing page strictly above underlying pages; hide inactive resting pages
                // so cutout holes reveal the dot-grid cleanly and zero text ever overlaps.
                val layerZ = if (pageOffset >= 0f) 20f - pageOffset else 10f + pageOffset

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .zIndex(layerZ)
                        .graphicsLayer {
                            cameraDistance = 16f * density
                            val clampedAbs = absOffset.coerceIn(0f, 1.4f)

                            if (absOffset >= 0.995f) {
                                alpha = 0f
                            } else if (pageOffset >= 0f) {
                                // Current or outgoing page flipping left off the top of the pad (solid opaque)
                                transformOrigin = TransformOrigin(0.05f, 0.38f)
                                rotationY = -pageOffset * 72f
                                rotationZ = -pageOffset * 4f
                                translationX = -pageOffset * size.width * 0.22f
                                alpha = if (pageOffset < 0.72f) {
                                    1f
                                } else {
                                    ((1f - pageOffset) / 0.28f).coerceIn(0f, 1f)
                                }
                                val s = enterBounce.value
                                scaleX = s
                                scaleY = s
                            } else {
                                // Next page waiting underneath the turning sheet (100% solid opaque)
                                transformOrigin = TransformOrigin.Center
                                translationX = pageOffset * size.width
                                val stackScale = (1f - clampedAbs * 0.055f).coerceIn(0.92f, 1f) * enterBounce.value
                                scaleX = stackScale
                                scaleY = stackScale
                                translationY = clampedAbs * 10.dp.toPx()
                                alpha = 1f
                            }
                        }
                ) {
                    ClassicNotepadSheet(
                        note = note,
                        pageIndex = page + 1,
                        totalPages = notes.size,
                        paperPattern = paperPattern,
                        strings = strings,
                        language = language,
                        textScale = textScale,
                        hapticsEnabled = hapticsEnabled,
                        onClick = { onNoteClick(note) },
                        onTogglePin = { onTogglePin(note) }
                    )
                }
            }
        }

        // Tactile bottom page-flip controls + Dot-Matrix page indicator
        ClassicPageControlBar(
            currentPage = pagerState.currentPage,
            totalPages = notes.size,
            notes = notes,
            strings = strings,
            onPrev = {
                if (pagerState.currentPage > 0) {
                    view.triggerNothingHaptic(hapticsEnabled)
                    scope.launch {
                        pagerState.animateScrollToPage(
                            pagerState.currentPage - 1,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioLowBouncy,
                                stiffness = Spring.StiffnessMediumLow
                            )
                        )
                    }
                }
            },
            onNext = {
                if (pagerState.currentPage < notes.lastIndex) {
                    view.triggerNothingHaptic(hapticsEnabled)
                    scope.launch {
                        pagerState.animateScrollToPage(
                            pagerState.currentPage + 1,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioLowBouncy,
                                stiffness = Spring.StiffnessMediumLow
                            )
                        )
                    }
                }
            },
            onSelectPage = { index ->
                view.triggerNothingHaptic(hapticsEnabled)
                scope.launch {
                    pagerState.animateScrollToPage(index)
                }
            },
            onCreateClick = onCreateClick,
            hapticsEnabled = hapticsEnabled,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp)
        )
    }
}

@Composable
fun ClassicNotepadSheet(
    note: Note,
    pageIndex: Int,
    totalPages: Int,
    paperPattern: PaperPattern,
    strings: AppStrings,
    language: AppLanguage,
    textScale: Float,
    hapticsEnabled: Boolean,
    onClick: () -> Unit,
    onTogglePin: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalNothingColors.current
    val view = LocalView.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val pressScale by animateFloatAsState(
        targetValue = if (isPressed) 0.985f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "sheet_press"
    )

    val cornerRadius = 18.dp
    val headerCutZone = 50.dp
    val shape = RoundedCornerShape(cornerRadius)

    Box(
        modifier = modifier
            .fillMaxSize()
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
                compositingStrategy = CompositingStrategy.Offscreen
            }
            .clip(shape)
            .clickable(
                interactionSource = interactionSource,
                indication = null
            ) {
                view.triggerNothingHaptic(hapticsEnabled)
                onClick()
            }
    ) {
        // Physical paper sheet with slotted top punch cutouts + paper pattern + red tear line
        ClassicSheetBackgroundCanvas(
            paperPattern = paperPattern,
            headerHeight = headerCutZone,
            cornerRadius = cornerRadius,
            isPinned = note.isPinned,
            holeCount = 6
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = headerCutZone + 12.dp, start = 20.dp, end = 20.dp, bottom = 16.dp)
        ) {
            // Sheet Header Meta Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "${strings.sheetWord} ${pageIndex.toString().padStart(2, '0')}/${totalPages.toString().padStart(2, '0')}",
                        style = NothingTypography.dotCounter.copy(
                            color = colors.red,
                            fontSize = 13.sp
                        )
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = DateFormatUtil.formatShort(note.updatedAt, language),
                        style = NothingTypography.monoMeta.copy(
                            color = colors.textTertiary,
                            fontSize = 10.sp
                        )
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(100.dp))
                            .background(if (note.isPinned) colors.redSoft else colors.surfaceElevated)
                            .border(
                                1.dp,
                                if (note.isPinned) colors.red else colors.border,
                                RoundedCornerShape(100.dp)
                            )
                            .clickable {
                                view.triggerNothingHaptic(hapticsEnabled)
                                onTogglePin()
                            }
                            .padding(horizontal = 9.dp, vertical = 4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PushPin,
                            contentDescription = if (note.isPinned) strings.unpin else strings.pin,
                            tint = if (note.isPinned) colors.red else colors.textSecondary,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(100.dp))
                            .background(colors.surfaceElevated)
                            .border(1.dp, colors.border, RoundedCornerShape(100.dp))
                            .padding(horizontal = 9.dp, vertical = 4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = strings.tapToEdit,
                            tint = colors.textSecondary,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Sheet Title
            Text(
                text = note.title.ifBlank { strings.untitled },
                style = NothingTypography.sheetTitle.copy(
                    fontSize = (22f * textScale).sp,
                    lineHeight = (28f * textScale).sp,
                    color = if (note.title.isBlank()) colors.textTertiary else colors.textPrimary
                ),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Subtle dot divider
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
            ) {
                drawLine(
                    color = colors.border,
                    start = Offset.Zero,
                    end = Offset(size.width, 0f),
                    strokeWidth = 1.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(4f, 8f), 0f)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Scrollable sheet body preview
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (note.content.isBlank()) {
                    Text(
                        text = strings.emptyNoteHint,
                        style = NothingTypography.sheetBody.copy(
                            color = colors.textTertiary,
                            fontSize = (15f * textScale).sp
                        )
                    )
                } else {
                    val lines = note.content.lines()
                    lines.forEach { line ->
                        val trimmed = line.trim()
                        when {
                            trimmed.startsWith("- [x] ") || trimmed.startsWith("- [X] ") -> {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(vertical = 2.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(12.dp)
                                            .background(colors.red, RoundedCornerShape(3.dp))
                                    )
                                    Spacer(modifier = Modifier.width(9.dp))
                                    Text(
                                        text = trimmed.drop(6),
                                        style = NothingTypography.sheetBody.copy(
                                            color = colors.textTertiary,
                                            fontSize = (15f * textScale).sp,
                                            textDecoration = TextDecoration.LineThrough
                                        )
                                    )
                                }
                            }
                            trimmed.startsWith("- [ ] ") -> {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(vertical = 2.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(12.dp)
                                            .border(1.4.dp, colors.textSecondary, RoundedCornerShape(3.dp))
                                    )
                                    Spacer(modifier = Modifier.width(9.dp))
                                    Text(
                                        text = trimmed.drop(6),
                                        style = NothingTypography.sheetBody.copy(
                                            color = colors.textPrimary,
                                            fontSize = (15f * textScale).sp
                                        )
                                    )
                                }
                            }
                            else -> {
                                Text(
                                    text = line,
                                    style = NothingTypography.sheetBody.copy(
                                        color = colors.textPrimary.copy(alpha = 0.92f),
                                        fontSize = (15f * textScale).sp,
                                        lineHeight = (23f * textScale).sp
                                    )
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Footer hint
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = strings.tapToEdit,
                    style = NothingTypography.monoLabel.copy(
                        color = colors.textTertiary,
                        fontSize = 9.5.sp
                    )
                )
                Text(
                    text = "${note.wordCount()} ${strings.wordsUnit}",
                    style = NothingTypography.monoMeta.copy(
                        color = colors.textTertiary,
                        fontSize = 10.sp
                    )
                )
            }
        }
    }
}

/**
 * Draws a notepad sheet with slotted circular punch holes cut out from the top edge
 * ("сверху как у блокнота эти кружки прорезанные"), red perforation tear line, and paper ruling.
 */
@Composable
fun ClassicSheetBackgroundCanvas(
    paperPattern: PaperPattern,
    headerHeight: Dp = 50.dp,
    cornerRadius: Dp = 18.dp,
    isPinned: Boolean = false,
    holeCount: Int = 6,
    modifier: Modifier = Modifier
) {
    val colors = LocalNothingColors.current
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val c = cornerRadius.toPx()
        val headerPx = headerHeight.toPx()

        // Main sheet surface
        drawRoundRect(
            color = colors.classicSheet,
            topLeft = Offset.Zero,
            size = Size(w, h),
            cornerRadius = CornerRadius(c, c)
        )

        // Subtle paper pattern across sheet body below header rule
        when (paperPattern) {
            PaperPattern.DOTS -> {
                val step = 20.dp.toPx()
                val dotR = 1.05.dp.toPx()
                var y = headerPx + step
                while (y < h - 18.dp.toPx()) {
                    var x = 22.dp.toPx()
                    while (x < w - 18.dp.toPx()) {
                        drawCircle(
                            color = colors.classicRule,
                            radius = dotR,
                            center = Offset(x, y)
                        )
                        x += step
                    }
                    y += step
                }
            }
            PaperPattern.LINES -> {
                val step = 28.dp.toPx()
                var y = headerPx + step
                while (y < h - 18.dp.toPx()) {
                    drawLine(
                        color = colors.classicRule,
                        start = Offset(16.dp.toPx(), y),
                        end = Offset(w - 16.dp.toPx(), y),
                        strokeWidth = 0.85.dp.toPx()
                    )
                    y += step
                }
                // Classic red vertical margin line
                drawLine(
                    color = colors.red.copy(alpha = 0.25f),
                    start = Offset(26.dp.toPx(), headerPx + 6.dp.toPx()),
                    end = Offset(26.dp.toPx(), h - 16.dp.toPx()),
                    strokeWidth = 1.dp.toPx()
                )
            }
            PaperPattern.BLANK -> Unit
        }

        // Signature Nothing Red perforated tear-line + rule separating the top punched header
        drawLine(
            color = colors.red,
            start = Offset(14.dp.toPx(), headerPx),
            end = Offset(w - 14.dp.toPx(), headerPx),
            strokeWidth = 1.5.dp.toPx()
        )
        drawLine(
            color = colors.red.copy(alpha = 0.35f),
            start = Offset(14.dp.toPx(), headerPx - 5.dp.toPx()),
            end = Offset(w - 14.dp.toPx(), headerPx - 5.dp.toPx()),
            strokeWidth = 1.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
        )

        // Outer sheet border
        drawRoundRect(
            color = if (isPinned) colors.red.copy(alpha = 0.55f) else colors.border,
            topLeft = Offset(0.5.dp.toPx(), 0.5.dp.toPx()),
            size = Size(w - 1.dp.toPx(), h - 1.dp.toPx()),
            cornerRadius = CornerRadius(c, c),
            style = Stroke(width = 1.dp.toPx())
        )

        // Slotted cutout circular holes along the top edge ("кружки прорезанные")
        val holeRadius = 7.2.dp.toPx()
        val slitWidth = 3.2.dp.toPx()
        val holeY = 23.dp.toPx()
        val horizontalMargin = 32.dp.toPx()
        val usableWidth = (w - horizontalMargin * 2f).coerceAtLeast(holeRadius * 4f)

        for (i in 0 until holeCount) {
            val fraction = if (holeCount == 1) 0.5f else i.toFloat() / (holeCount - 1).toFloat()
            val cx = horizontalMargin + usableWidth * fraction

            // Vertical cut slit from top edge down into the punched circle
            drawRect(
                color = Color.Transparent,
                topLeft = Offset(cx - slitWidth * 0.5f, 0f),
                size = Size(slitWidth, holeY),
                blendMode = BlendMode.Clear
            )
            // Circular hole cutout
            drawCircle(
                color = Color.Transparent,
                radius = holeRadius,
                center = Offset(cx, holeY),
                blendMode = BlendMode.Clear
            )
            // Subtle crisp cutout edge stroke around circle & slit
            drawCircle(
                color = colors.borderStrong,
                radius = holeRadius,
                center = Offset(cx, holeY),
                style = Stroke(width = 1.1.dp.toPx())
            )
            drawLine(
                color = colors.borderStrong,
                start = Offset(cx - slitWidth * 0.5f, 0f),
                end = Offset(cx - slitWidth * 0.5f, holeY - holeRadius * 0.7f),
                strokeWidth = 0.9.dp.toPx()
            )
            drawLine(
                color = colors.borderStrong,
                start = Offset(cx + slitWidth * 0.5f, 0f),
                end = Offset(cx + slitWidth * 0.5f, holeY - holeRadius * 0.7f),
                strokeWidth = 0.9.dp.toPx()
            )
        }
    }
}

@Composable
private fun ClassicPageControlBar(
    currentPage: Int,
    totalPages: Int,
    notes: List<Note>,
    strings: AppStrings,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onSelectPage: (Int) -> Unit,
    onCreateClick: () -> Unit,
    hapticsEnabled: Boolean,
    modifier: Modifier = Modifier
) {
    val colors = LocalNothingColors.current
    val view = LocalView.current
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Prev sheet pill
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(colors.surface)
                    .border(1.dp, colors.border, CircleShape)
                    .clickable(enabled = currentPage > 0, onClick = onPrev),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                    contentDescription = "Previous",
                    tint = if (currentPage > 0) colors.textPrimary else colors.textTertiary,
                    modifier = Modifier.size(22.dp)
                )
            }

            // Next sheet pill
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(colors.surface)
                    .border(1.dp, colors.border, CircleShape)
                    .clickable(enabled = currentPage < totalPages - 1, onClick = onNext),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = "Next",
                    tint = if (currentPage < totalPages - 1) colors.textPrimary else colors.textTertiary,
                    modifier = Modifier.size(22.dp)
                )
            }
        }

        // Dot-matrix indicator strip
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(100.dp))
                .background(colors.surface)
                .border(1.dp, colors.border, RoundedCornerShape(100.dp))
                .padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            val maxDots = 5
            val windowStart = when {
                totalPages <= maxDots -> 0
                currentPage < maxDots / 2 -> 0
                currentPage > totalPages - (maxDots / 2) - 1 -> totalPages - maxDots
                else -> currentPage - maxDots / 2
            }
            val windowEnd = (windowStart + maxDots).coerceAtMost(totalPages)

            for (idx in windowStart until windowEnd) {
                val isCurrent = idx == currentPage
                val isPinned = notes[idx].isPinned
                val dotW = if (isCurrent) 16.dp else 6.dp
                Box(
                    modifier = Modifier
                        .height(6.dp)
                        .width(dotW)
                        .clip(CircleShape)
                        .background(
                            when {
                                isCurrent -> colors.red
                                isPinned -> colors.red.copy(alpha = 0.45f)
                                else -> colors.borderStrong
                            }
                        )
                        .clickable { onSelectPage(idx) }
                )
            }

            Spacer(modifier = Modifier.width(4.dp))

            Text(
                text = "${(currentPage + 1).toString().padStart(2, '0')}${strings.ofWord}${totalPages.toString().padStart(2, '0')}",
                style = NothingTypography.dotCounter.copy(
                    color = colors.textPrimary,
                    fontSize = 12.sp
                )
            )
        }

        // Classic New Sheet button integrated cleanly on right of dock
        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(CircleShape)
                .background(colors.red)
                .clickable {
                    view.triggerNothingHaptic(hapticsEnabled, strong = true)
                    onCreateClick()
                },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = strings.newSheet,
                tint = Color.White,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}
