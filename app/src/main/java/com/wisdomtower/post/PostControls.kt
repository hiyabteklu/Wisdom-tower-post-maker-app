package com.wisdomtower.post

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Shared iOS-tuned spring specifications and tactile press-bounce modifiers.
 */
internal object IosMotion {
    fun <T> snappySpring() = spring<T>(
        dampingRatio = 0.78f,
        stiffness = 520f
    )

    fun <T> fluidSpring() = spring<T>(
        dampingRatio = 0.84f,
        stiffness = 380f
    )

    fun <T> bouncySpring() = spring<T>(
        dampingRatio = 0.64f,
        stiffness = 540f
    )
}

/**
 * Gives any interactive surface an authentic iOS spring scale-down on touch down and bouncy release,
 * with subtle haptic tick feedback on click.
 */
internal fun Modifier.iosBounceClick(
    enabled: Boolean = true,
    pressedScale: Float = 0.94f,
    haptic: Boolean = true,
    onClick: () -> Unit
): Modifier = composed {
    var isPressed by remember { mutableStateOf(false) }
    val haptics = LocalHapticFeedback.current
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) pressedScale else 1f,
        animationSpec = if (isPressed) {
            spring(dampingRatio = 0.85f, stiffness = 700f)
        } else {
            spring(dampingRatio = 0.62f, stiffness = 480f)
        },
        label = "iosPressScale"
    )
    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .pointerInput(enabled) {
            if (!enabled) return@pointerInput
            while (true) {
                awaitPointerEventScope {
                    awaitFirstDown(requireUnconsumed = false)
                    isPressed = true
                    waitForUpOrCancellation()
                    isPressed = false
                }
            }
        }
        .clickable(
            enabled = enabled,
            interactionSource = remember { MutableInteractionSource() },
            indication = null
        ) {
            if (haptic) {
                runCatching { haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove) }
            }
            onClick()
        }
}

/**
 * Adds tactile iOS press-down scale feedback without overriding an existing clickable modifier.
 */
internal fun Modifier.iosPressScale(
    enabled: Boolean = true,
    pressedScale: Float = 0.95f
): Modifier = composed {
    var isPressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) pressedScale else 1f,
        animationSpec = if (isPressed) {
            spring(dampingRatio = 0.85f, stiffness = 700f)
        } else {
            spring(dampingRatio = 0.62f, stiffness = 480f)
        },
        label = "iosTouchScale"
    )
    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .pointerInput(enabled) {
            if (!enabled) return@pointerInput
            while (true) {
                awaitPointerEventScope {
                    awaitFirstDown(requireUnconsumed = false)
                    isPressed = true
                    waitForUpOrCancellation()
                    isPressed = false
                }
            }
        }
}

/** Small shared controls used by the studio, the brand screen and the footer editor. */

/** The colors offered by every color control. Tap a circle; there is no hex code box any more. */
internal val PickerColors = listOf(
    "#FFFFFF", "#F3F4F6", "#9CA3AF", "#374151", "#111827", "#000000",
    "#EF4444", "#D11A26", "#F97316", "#FACC15", "#FFD84D", "#22C55E",
    "#14B8A6", "#22D3EE", "#3B82F6", "#176BCE", "#6366F1", "#8B5CF6", "#EC4899"
)

@Composable
internal fun PostSmallLabel(text: String) {
    Text(
        text = text,
        fontSize = 11.sp,
        color = PostPalette.Muted,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
    )
}

/**
 * Horizontal scroll modifier that adds subtle left/right edge fades when additional content exists offscreen,
 * so nothing looks cropped on narrow 360dp phones.
 */
internal fun Modifier.horizontalScrollWithFade(
    scrollState: ScrollState,
    fadeColor: Color = PostPalette.Ink
): Modifier = this
    .drawWithContent {
        drawContent()
        val fadeWidth = 18.dp.toPx()
        if (scrollState.value > 0) {
            drawRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(fadeColor, Color.Transparent),
                    startX = 0f,
                    endX = fadeWidth
                ),
                topLeft = Offset.Zero,
                size = Size(fadeWidth, size.height)
            )
        }
        if (scrollState.value < scrollState.maxValue) {
            drawRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(Color.Transparent, fadeColor),
                    startX = size.width - fadeWidth,
                    endX = size.width
                ),
                topLeft = Offset(size.width - fadeWidth, 0f),
                size = Size(fadeWidth, size.height)
            )
        }
    }
    .horizontalScroll(scrollState)

/**
 * Compact 34dp-high chip with iOS spring color morphing and tactile press-bounce feedback.
 * Tested for 360dp phones with large font scaling: single-line with ellipsis so text is never clipped.
 */
@Composable
internal fun CompactChip(
    label: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    accent: Color = PostPalette.Mint,
    onClick: () -> Unit
) {
    val bg by animateColorAsState(
        targetValue = if (selected) accent else PostPalette.Raised,
        animationSpec = tween(durationMillis = 200),
        label = "chipBg"
    )
    val fg by animateColorAsState(
        targetValue = if (selected) Color(0xFF051817) else PostPalette.Text,
        animationSpec = tween(durationMillis = 200),
        label = "chipFg"
    )
    val iconTint by animateColorAsState(
        targetValue = if (selected) Color(0xFF051817) else PostPalette.Muted,
        animationSpec = tween(durationMillis = 200),
        label = "chipIcon"
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) accent else PostPalette.Line,
        animationSpec = tween(durationMillis = 200),
        label = "chipBorder"
    )
    val selectedScale by animateFloatAsState(
        targetValue = if (selected) 1.02f else 1f,
        animationSpec = IosMotion.bouncySpring(),
        label = "chipSelScale"
    )
    val shape = RoundedCornerShape(10.dp)
    Row(
        modifier = modifier
            .scale(selectedScale)
            .height(34.dp)
            .clip(shape)
            .background(bg)
            .border(1.dp, borderColor, shape)
            .iosBounceClick(pressedScale = 0.93f, onClick = onClick)
            .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(14.dp)
            )
        }
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = fg,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Compact 32dp-high action button with iOS tactile spring bounce and smooth color transitions.
 */
@Composable
internal fun CompactButton(
    label: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    primary: Boolean = false,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    val bg by animateColorAsState(
        targetValue = when {
            !enabled -> PostPalette.Raised.copy(alpha = 0.45f)
            primary -> PostPalette.Mint
            else -> PostPalette.Raised
        },
        animationSpec = tween(durationMillis = 180),
        label = "btnBg"
    )
    val fg by animateColorAsState(
        targetValue = when {
            !enabled -> PostPalette.Muted.copy(alpha = 0.45f)
            primary -> Color(0xFF062118)
            else -> PostPalette.Text
        },
        animationSpec = tween(durationMillis = 180),
        label = "btnFg"
    )
    val shape = RoundedCornerShape(10.dp)
    Row(
        modifier = modifier
            .height(32.dp)
            .clip(shape)
            .background(bg)
            .border(
                width = 1.dp,
                color = if (primary) PostPalette.Mint else PostPalette.Line,
                shape = shape
            )
            .iosBounceClick(enabled = enabled, pressedScale = 0.94f, onClick = onClick)
            .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = fg,
                modifier = Modifier.size(14.dp).padding(end = 4.dp)
            )
        }
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = fg,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Small section header that smoothly folds up/down with iOS spring physics and animated chevron rotation.
 */
@Composable
internal fun FoldableSection(
    title: String,
    summary: String? = null,
    initiallyOpen: Boolean = false,
    content: @Composable () -> Unit
) {
    var open by rememberSaveable(title) { mutableStateOf(initiallyOpen) }
    val chevronRotation by animateFloatAsState(
        targetValue = if (open) 180f else 0f,
        animationSpec = IosMotion.snappySpring(),
        label = "chevronRot"
    )
    val shape = RoundedCornerShape(10.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(PostPalette.Card)
            .border(1.dp, PostPalette.Line, shape)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(34.dp)
                .iosBounceClick(pressedScale = 0.98f) { open = !open }
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = title,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = PostPalette.Text,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            if (summary != null) {
                Text(
                    text = summary,
                    fontSize = 11.sp,
                    color = PostPalette.Muted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 6.dp)
                )
            }
            Icon(
                imageVector = Icons.Default.ExpandMore,
                contentDescription = if (open) "Collapse" else "Expand",
                tint = PostPalette.Muted,
                modifier = Modifier
                    .size(16.dp)
                    .graphicsLayer { rotationZ = chevronRotation }
            )
        }
        AnimatedVisibility(
            visible = open,
            enter = expandVertically(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            ) + fadeIn(tween(180)),
            exit = shrinkVertically(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMedium
                )
            ) + fadeOut(tween(140))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 10.dp, end = 10.dp, bottom = 8.dp, top = 2.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                content()
            }
        }
    }
}

/**
 * A color control made of tappable color circles (no hex code box).
 */
@Composable
internal fun PostHexField(label: String, value: String, modifier: Modifier = Modifier, onValid: (String) -> Unit) {
    val current = value.uppercase()
    val choices = (listOf(current).filter { it.matches(Regex("^#[0-9A-F]{6}$")) } + PickerColors).distinct()
    val scroll = rememberScrollState()
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        if (label.isNotEmpty()) {
            PostSmallLabel(label)
        }
        Row(
            Modifier.fillMaxWidth().horizontalScrollWithFade(scroll, PostPalette.Card),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            choices.forEach { hex -> PostSwatch(hex, hex.equals(current, ignoreCase = true)) { onValid(hex) } }
        }
    }
}

/** A round 28dp color choice with iOS spring pop when selected. A null hex draws the "automatic" swatch. */
@Composable
internal fun PostSwatch(hex: String?, selected: Boolean, onClick: () -> Unit) {
    val fill = hex?.let { runCatching { Color(android.graphics.Color.parseColor(it)) }.getOrNull() }
    val scale by animateFloatAsState(
        targetValue = if (selected) 1.12f else 1f,
        animationSpec = IosMotion.bouncySpring(),
        label = "swatchScale"
    )
    val borderW by animateDpAsState(
        targetValue = if (selected) 2.5.dp else 1.dp,
        animationSpec = IosMotion.snappySpring(),
        label = "swatchBorderW"
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) PostPalette.Mint else PostPalette.Line,
        animationSpec = tween(180),
        label = "swatchBorderColor"
    )
    Box(
        Modifier
            .scale(scale)
            .size(28.dp)
            .clip(CircleShape)
            .background(fill ?: PostPalette.Raised)
            .border(borderW, borderColor, CircleShape)
            .iosBounceClick(pressedScale = 0.86f, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (hex == null) Text("A", fontSize = 11.sp, color = PostPalette.Text, fontWeight = FontWeight.Bold)
    }
}

/**
 * Thin compact slider that displays label, slider track, and value in a single compact row.
 */
@Composable
internal fun PostLabeledSlider(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    display: String,
    onChange: (Float) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().height(28.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = label,
            fontSize = 11.sp,
            color = PostPalette.Muted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.widthIn(min = 52.dp, max = 96.dp)
        )
        Slider(
            value = value.coerceIn(range.start, range.endInclusive),
            onValueChange = onChange,
            valueRange = range,
            modifier = Modifier.weight(1f).height(24.dp)
        )
        Text(
            text = display,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = PostPalette.Text,
            maxLines = 1,
            modifier = Modifier.defaultMinSize(minWidth = 34.dp)
        )
    }
}

@Composable
internal fun PostSwitchRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .height(34.dp)
            .clip(RoundedCornerShape(8.dp))
            .iosBounceClick(pressedScale = 0.98f) { onChange(!checked) },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            color = PostPalette.Text,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

