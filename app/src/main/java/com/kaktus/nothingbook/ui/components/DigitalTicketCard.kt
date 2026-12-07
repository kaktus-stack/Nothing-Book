package com.kaktus.nothingbook.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kaktus.nothingbook.data.AppLanguage
import com.kaktus.nothingbook.data.Note
import com.kaktus.nothingbook.ui.i18n.AppStrings
import com.kaktus.nothingbook.ui.theme.LocalNothingColors
import com.kaktus.nothingbook.ui.theme.NothingTypography

/**
 * Renders a rounded-square Digital Ticket note with a signature Nothing Red top band
 * and two circular holes punched straight through via BlendMode.Clear.
 */
@Composable
fun DigitalTicketCard(
    note: Note,
    serialNumber: Int,
    strings: AppStrings,
    language: AppLanguage,
    textScale: Float,
    hapticsEnabled: Boolean,
    onClick: () -> Unit,
    onPinToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalNothingColors.current
    val view = LocalView.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.945f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "ticket_press_scale"
    )

    val cornerRadius = 22.dp
    val stripHeight = 38.dp
    val holeRadius = 6.8.dp
    val shape = RoundedCornerShape(cornerRadius)

    Box(
        modifier = modifier
            .aspectRatio(0.94f)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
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
        // Ticket base + red strip + punched circular holes
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val cornerPx = cornerRadius.toPx()
            val stripPx = stripHeight.toPx()
            val holeR = holeRadius.toPx()

            // Base rounded ticket body
            drawRoundRect(
                color = colors.surface,
                topLeft = Offset.Zero,
                size = Size(w, h),
                cornerRadius = CornerRadius(cornerPx, cornerPx)
            )

            // Signature Nothing Red top strip with matching top rounded corners
            val redPath = Path().apply {
                moveTo(0f, cornerPx)
                quadraticTo(0f, 0f, cornerPx, 0f)
                lineTo(w - cornerPx, 0f)
                quadraticTo(w, 0f, w, cornerPx)
                lineTo(w, stripPx)
                lineTo(0f, stripPx)
                close()
            }
            drawPath(path = redPath, color = colors.red)

            // Perforated tear-off micro-dash seam under red strip
            drawLine(
                color = Color.Black.copy(alpha = 0.28f),
                start = Offset(10.dp.toPx(), stripPx),
                end = Offset(w - 10.dp.toPx(), stripPx),
                strokeWidth = 1.2.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
            )

            // Outer border around ticket
            drawRoundRect(
                color = if (note.isPinned) colors.red.copy(alpha = 0.65f) else colors.border,
                topLeft = Offset(0.5.dp.toPx(), 0.5.dp.toPx()),
                size = Size(w - 1.dp.toPx(), h - 1.dp.toPx()),
                cornerRadius = CornerRadius(cornerPx, cornerPx),
                style = Stroke(width = 1.dp.toPx())
            )

            // Two machine-punched circular holes through the red top strip
            val holeCenters = listOf(
                Offset(w * 0.27f, stripPx * 0.5f),
                Offset(w * 0.73f, stripPx * 0.5f)
            )
            holeCenters.forEach { center ->
                drawCircle(
                    color = Color.Transparent,
                    radius = holeR,
                    center = center,
                    blendMode = BlendMode.Clear
                )
                // Inner die-punch rim shadow + bottom highlight
                drawCircle(
                    color = Color.Black.copy(alpha = 0.55f),
                    radius = holeR,
                    center = center,
                    style = Stroke(width = 1.4.dp.toPx())
                )
                drawArc(
                    color = Color.White.copy(alpha = 0.28f),
                    startAngle = 25f,
                    sweepAngle = 130f,
                    useCenter = false,
                    topLeft = Offset(center.x - holeR, center.y - holeR),
                    size = Size(holeR * 2f, holeR * 2f),
                    style = Stroke(width = 0.9.dp.toPx())
                )
            }
        }

        // Ticket strip center code + pin indicator
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(stripHeight)
                .padding(horizontal = 12.dp)
        ) {
            Text(
                text = "#${serialNumber.toString().padStart(2, '0')}",
                style = NothingTypography.dotCounter.copy(
                    color = Color.White,
                    fontSize = 12.sp
                ),
                modifier = Modifier.align(Alignment.Center)
            )
            if (note.isPinned) {
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .size(7.dp)
                        .background(Color.White, RoundedCornerShape(2.dp))
                )
            }
        }

        // Ticket content body below the red strip
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = stripHeight + 11.dp, start = 14.dp, end = 14.dp, bottom = 12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f, fill = true)) {
                Text(
                    text = note.title.ifBlank { strings.untitled },
                    style = NothingTypography.cardTitle.copy(
                        fontSize = (15.5f * textScale).sp,
                        lineHeight = (20f * textScale).sp,
                        color = if (note.title.isBlank()) colors.textTertiary else colors.textPrimary
                    ),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(7.dp))

                TicketContentPreview(
                    content = note.content,
                    emptyHint = strings.emptyNoteHint,
                    textScale = textScale
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Micro telemetry footer
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = DateFormatUtil.formatShort(note.updatedAt, language),
                    style = NothingTypography.monoMeta.copy(
                        color = colors.textTertiary,
                        fontSize = 9.5.sp
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .clickable {
                            view.triggerNothingHaptic(hapticsEnabled)
                            onPinToggle()
                        }
                        .padding(horizontal = 4.dp, vertical = 2.dp)
                ) {
                    if (note.isPinned) {
                        Text(
                            text = strings.pinnedBadge,
                            style = NothingTypography.monoLabel.copy(
                                color = colors.red,
                                fontSize = 9.sp
                            )
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(5.dp)
                                .background(colors.borderStrong, RoundedCornerShape(1.5.dp))
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TicketContentPreview(
    content: String,
    emptyHint: String,
    textScale: Float
) {
    val colors = LocalNothingColors.current
    if (content.isBlank()) {
        Text(
            text = emptyHint,
            style = NothingTypography.cardBody.copy(
                color = colors.textTertiary,
                fontSize = (12.5f * textScale).sp
            ),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        return
    }

    val lines = remember(content) {
        content.lines().filter { it.isNotBlank() }.take(4)
    }

    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        lines.forEach { rawLine ->
            val trimmed = rawLine.trim()
            when {
                trimmed.startsWith("- [x] ") || trimmed.startsWith("- [X] ") -> {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .background(colors.red, RoundedCornerShape(2.dp))
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = trimmed.drop(6),
                            style = NothingTypography.cardBody.copy(
                                color = colors.textTertiary,
                                fontSize = (12f * textScale).sp,
                                textDecoration = TextDecoration.LineThrough
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                trimmed.startsWith("- [ ] ") -> {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .background(Color.Transparent, RoundedCornerShape(2.dp))
                                .padding(0.5.dp)
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                drawRoundRect(
                                    color = colors.textSecondary,
                                    cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx()),
                                    style = Stroke(width = 1.2.dp.toPx())
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = trimmed.drop(6),
                            style = NothingTypography.cardBody.copy(
                                color = colors.textSecondary,
                                fontSize = (12f * textScale).sp
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                else -> {
                    Text(
                        text = trimmed,
                        style = NothingTypography.cardBody.copy(
                            color = colors.textSecondary,
                            fontSize = (12.5f * textScale).sp,
                            lineHeight = (16.5f * textScale).sp
                        ),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

/**
 * Machine-punched Nothing Red header strip with 2 true circular holes, used in
 * the Digital Note Editor & live preview widget inside Settings.
 */
@Composable
fun DigitalPunchedRedStrip(
    serialLabel: String,
    isPinned: Boolean,
    stripHeight: Dp = 42.dp,
    holeRadius: Dp = 7.5.dp,
    cornerRadius: Dp = 20.dp,
    modifier: Modifier = Modifier
) {
    val colors = LocalNothingColors.current
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(stripHeight)
            .graphicsLayer {
                compositingStrategy = CompositingStrategy.Offscreen
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val c = cornerRadius.toPx()
            val holeR = holeRadius.toPx()

            val redPath = Path().apply {
                moveTo(0f, c)
                quadraticTo(0f, 0f, c, 0f)
                lineTo(w - c, 0f)
                quadraticTo(w, 0f, w, c)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawPath(path = redPath, color = colors.red)

            drawLine(
                color = Color.Black.copy(alpha = 0.25f),
                start = Offset(12.dp.toPx(), h - 1.dp.toPx()),
                end = Offset(w - 12.dp.toPx(), h - 1.dp.toPx()),
                strokeWidth = 1.2.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f)
            )

            val centers = listOf(
                Offset(w * 0.28f, h * 0.5f),
                Offset(w * 0.72f, h * 0.5f)
            )
            centers.forEach { center ->
                drawCircle(
                    color = Color.Transparent,
                    radius = holeR,
                    center = center,
                    blendMode = BlendMode.Clear
                )
                drawCircle(
                    color = Color.Black.copy(alpha = 0.55f),
                    radius = holeR,
                    center = center,
                    style = Stroke(width = 1.4.dp.toPx())
                )
                drawArc(
                    color = Color.White.copy(alpha = 0.30f),
                    startAngle = 25f,
                    sweepAngle = 130f,
                    useCenter = false,
                    topLeft = Offset(center.x - holeR, center.y - holeR),
                    size = Size(holeR * 2f, holeR * 2f),
                    style = Stroke(width = 1.dp.toPx())
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = serialLabel,
                style = NothingTypography.dotCounter.copy(
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
            )
            if (isPinned) {
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .background(Color.White, RoundedCornerShape(1.5.dp))
                )
            }
        }
    }
}
