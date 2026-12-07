package com.kaktus.nothingbook.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kaktus.nothingbook.data.NoteStyle
import com.kaktus.nothingbook.ui.theme.LocalNothingColors
import com.kaktus.nothingbook.ui.theme.NothingTypography

/**
 * Tactile Nothing-OS inspired pill toggle switch (red circular thumb + dark pill track).
 */
@Composable
fun NothingPillSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    hapticsEnabled: Boolean,
    modifier: Modifier = Modifier
) {
    val colors = LocalNothingColors.current
    val view = LocalView.current

    val trackColor by animateColorAsState(
        targetValue = if (checked) colors.red else colors.surfaceElevated,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "switch_track"
    )
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 24.dp else 4.dp,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "switch_thumb"
    )

    Box(
        modifier = modifier
            .width(52.dp)
            .height(30.dp)
            .clip(CircleShape)
            .background(trackColor)
            .border(1.dp, if (checked) colors.red else colors.borderStrong, CircleShape)
            .clickable {
                view.triggerNothingHaptic(hapticsEnabled)
                onCheckedChange(!checked)
            },
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            modifier = Modifier
                .offset(x = thumbOffset)
                .size(22.dp)
                .clip(CircleShape)
                .background(Color.White)
        )
    }
}

/**
 * Compact header pill for switching between Digital and Classic note styles on the Home screen.
 */
@Composable
fun StyleQuickTogglePill(
    style: NoteStyle,
    hapticsEnabled: Boolean,
    onSelect: (NoteStyle) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalNothingColors.current
    val view = LocalView.current

    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(colors.surface)
            .border(1.dp, colors.border, CircleShape)
            .padding(3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        StyleSegmentIcon(
            selected = style == NoteStyle.DIGITAL,
            icon = {
                Icon(
                    imageVector = Icons.Rounded.GridView,
                    contentDescription = "Digital",
                    tint = if (style == NoteStyle.DIGITAL) Color.White else colors.textSecondary,
                    modifier = Modifier.size(16.dp)
                )
            },
            onClick = {
                view.triggerNothingHaptic(hapticsEnabled)
                onSelect(NoteStyle.DIGITAL)
            }
        )
        StyleSegmentIcon(
            selected = style == NoteStyle.CLASSIC,
            icon = {
                Icon(
                    imageVector = Icons.Rounded.Layers,
                    contentDescription = "Classic",
                    tint = if (style == NoteStyle.CLASSIC) Color.White else colors.textSecondary,
                    modifier = Modifier.size(16.dp)
                )
            },
            onClick = {
                view.triggerNothingHaptic(hapticsEnabled)
                onSelect(NoteStyle.CLASSIC)
            }
        )
    }
}

@Composable
private fun StyleSegmentIcon(
    selected: Boolean,
    icon: @Composable () -> Unit,
    onClick: () -> Unit
) {
    val colors = LocalNothingColors.current
    val bg by animateColorAsState(
        targetValue = if (selected) colors.red else Color.Transparent,
        label = "segment_bg"
    )
    Box(
        modifier = Modifier
            .size(30.dp)
            .clip(CircleShape)
            .background(bg)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        icon()
    }
}

@Composable
fun NothingSearchPill(
    query: String,
    placeholder: String,
    onQueryChange: (String) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalNothingColors.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(46.dp)
            .clip(CircleShape)
            .background(colors.surface)
            .border(1.dp, colors.borderStrong, CircleShape)
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Rounded.Search,
            contentDescription = null,
            tint = colors.red,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.CenterStart
        ) {
            if (query.isEmpty()) {
                Text(
                    text = placeholder,
                    style = NothingTypography.cardBody.copy(
                        color = colors.textTertiary,
                        fontSize = 14.sp
                    )
                )
            }
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                singleLine = true,
                cursorBrush = SolidColor(colors.red),
                textStyle = NothingTypography.cardBody.copy(
                    color = colors.textPrimary,
                    fontSize = 14.sp
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }
        Spacer(modifier = Modifier.width(6.dp))
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .clickable {
                    if (query.isNotEmpty()) onQueryChange("") else onClose()
                },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = "Clear search",
                tint = colors.textSecondary,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
fun NothingCreateButton(
    label: String,
    hapticsEnabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalNothingColors.current
    val view = LocalView.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.92f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "fab_scale"
    )

    Row(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(CircleShape)
            .background(colors.red)
            .clickable(
                interactionSource = interactionSource,
                indication = null
            ) {
                view.triggerNothingHaptic(hapticsEnabled, strong = true)
                onClick()
            }
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.Add,
            contentDescription = label,
            tint = Color.White,
            modifier = Modifier.size(20.dp)
        )
        Text(
            text = label.uppercase(),
            style = NothingTypography.monoLabel.copy(
                color = Color.White,
                fontSize = 11.5.sp
            )
        )
    }
}
