package com.example.project.ui.common

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntOffset
import kotlin.math.absoluteValue
import kotlin.math.roundToInt

private const val SWIPE_THRESHOLD_PX = 300f
private const val CARD_SPRING_DAMPING_RATIO = 0.8f
private const val CARD_SPRING_STIFFNESS = 450f
private const val CARD_ALPHA_ANIMATION_MS = 150
private const val CARD_FADE_DISTANCE_FACTOR = 0.65f
private const val CARD_MIN_ALPHA = 0.35f
private const val CARD_DISMISS_DISTANCE_FACTOR = 1.15f

@Composable
fun Swipeable(
    key: Any,
    modifier: Modifier = Modifier,
    canSwipeRight: Boolean = true,
    canSwipeLeft: Boolean = true,
    onSwipeRight: () -> Unit,
    onSwipeLeft: () -> Unit,
    content: @Composable () -> Unit,
) {
    var offsetX by remember(key) { mutableFloatStateOf(0f) }
    var alpha by remember(key) { mutableFloatStateOf(1f) }
    var isDragging by remember(key) { mutableStateOf(false) }
    var widthPx by remember(key) { mutableFloatStateOf(0f) }

    val animatedOffsetX by animateFloatAsState(
        targetValue = offsetX, animationSpec = if (isDragging) {
            snap()
        } else {
            spring(dampingRatio = CARD_SPRING_DAMPING_RATIO, stiffness = CARD_SPRING_STIFFNESS)
        }, label = "swipeableItemOffsetX"
    )
    val animatedAlpha by animateFloatAsState(
        targetValue = alpha, animationSpec = if (isDragging) {
            snap()
        } else {
            tween(durationMillis = CARD_ALPHA_ANIMATION_MS)
        }, label = "swipeableItemAlpha"
    )

    LaunchedEffect(key) {
        isDragging = false
        offsetX = 0f
        alpha = 1f
    }

    Box(modifier = modifier
        .onSizeChanged { widthPx = it.width.toFloat() }
        .offset { IntOffset(animatedOffsetX.roundToInt(), 0) }
        .alpha(animatedAlpha)
        .pointerInput(key, canSwipeLeft, canSwipeRight) {
            var totalDrag = 0f
            detectHorizontalDragGestures(onDragStart = {
                totalDrag = 0f
                isDragging = true
            }, onHorizontalDrag = { change, dragAmount ->
                change.consume()
                totalDrag += dragAmount
                offsetX += dragAmount
                val fadeDistance = (widthPx * CARD_FADE_DISTANCE_FACTOR).coerceAtLeast(1f)
                alpha = (1f - (offsetX.absoluteValue / fadeDistance)).coerceIn(
                    CARD_MIN_ALPHA, 1f
                )
            }, onDragEnd = {
                isDragging = false
                val dismissDistance = widthPx * CARD_DISMISS_DISTANCE_FACTOR
                when {
                    totalDrag >= SWIPE_THRESHOLD_PX && canSwipeRight -> {
                        offsetX = dismissDistance
                        alpha = 0f
                        onSwipeRight()
                    }

                    totalDrag <= -SWIPE_THRESHOLD_PX && canSwipeLeft -> {
                        offsetX = -dismissDistance
                        alpha = 0f
                        onSwipeLeft()
                    }

                    else -> {
                        offsetX = 0f
                        alpha = 1f
                    }
                }
            }, onDragCancel = {
                totalDrag = 0f
                isDragging = false
                offsetX = 0f
                alpha = 1f
            })
        }) {
        content()
    }
}