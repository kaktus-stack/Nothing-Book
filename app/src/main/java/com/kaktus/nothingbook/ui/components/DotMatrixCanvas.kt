package com.kaktus.nothingbook.ui.components

import android.view.HapticFeedbackConstants
import android.view.View
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.kaktus.nothingbook.data.AppLanguage
import com.kaktus.nothingbook.ui.theme.LocalNothingColors
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun NothingDotBackground(
    modifier: Modifier = Modifier,
    dotSpacing: Dp = 18.dp,
    dotRadius: Dp = 1.1.dp,
    content: @Composable BoxScope.() -> Unit
) {
    val colors = LocalNothingColors.current
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val spacingPx = dotSpacing.toPx()
            val radiusPx = dotRadius.toPx()
            val startX = spacingPx * 0.5f
            val startY = spacingPx * 0.5f

            var y = startY
            while (y < size.height) {
                var x = startX
                while (x < size.width) {
                    drawCircle(
                        color = colors.dotGrid,
                        radius = radiusPx,
                        center = Offset(x, y)
                    )
                    x += spacingPx
                }
                y += spacingPx
            }
        }
        content()
    }
}

@Composable
fun NothingPulseDot(
    modifier: Modifier = Modifier,
    size: Dp = 8.dp,
    color: Color = LocalNothingColors.current.red
) {
    val transition = rememberInfiniteTransition(label = "pulse_dot")
    val alpha by transition.animateFloat(
        initialValue = 1f,
        targetValue = 0.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1100),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_alpha"
    )
    Canvas(modifier = modifier.size(size)) {
        drawCircle(
            color = color.copy(alpha = alpha * 0.35f),
            radius = this.size.minDimension * 0.5f
        )
        drawCircle(
            color = color.copy(alpha = alpha),
            radius = this.size.minDimension * 0.34f
        )
    }
}

object DateFormatUtil {
    fun formatShort(timestamp: Long, language: AppLanguage): String {
        val locale = if (language == AppLanguage.RU) {
            Locale.forLanguageTag("ru-RU")
        } else {
            Locale.US
        }
        val formatter = SimpleDateFormat("dd MMM · HH:mm", locale)
        return formatter.format(Date(timestamp)).uppercase(locale).replace(".", "")
    }

    fun formatTime(timestamp: Long): String {
        val formatter = SimpleDateFormat("HH:mm", Locale.US)
        return formatter.format(Date(timestamp))
    }
}

fun View.triggerNothingHaptic(enabled: Boolean, strong: Boolean = false) {
    if (!enabled) return
    val flag = if (strong) {
        HapticFeedbackConstants.LONG_PRESS
    } else {
        HapticFeedbackConstants.CLOCK_TICK
    }
    performHapticFeedback(flag)
}
