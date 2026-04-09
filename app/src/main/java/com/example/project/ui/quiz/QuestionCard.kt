package com.example.project.ui.quiz

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.material3.Text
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
fun QuestionCard(
    questionId: String,
    prompt: String,
    onAnswer: (Boolean) -> Unit,
) {
    var cardOffsetX by remember(questionId) { mutableFloatStateOf(0f) }
    var cardAlpha by remember(questionId) { mutableFloatStateOf(1f) }
    var isDragging by remember(questionId) { mutableStateOf(false) }
    var cardWidthPx by remember(questionId) { mutableFloatStateOf(0f) }

    val animatedCardOffsetX by animateFloatAsState(
        targetValue = cardOffsetX, animationSpec = if (isDragging) {
            snap()
        } else {
            spring(dampingRatio = CARD_SPRING_DAMPING_RATIO, stiffness = CARD_SPRING_STIFFNESS)
        }, label = "quizCardOffsetX"
    )
    val animatedCardAlpha by animateFloatAsState(
        targetValue = cardAlpha, animationSpec = if (isDragging) {
            snap()
        } else {
            tween(durationMillis = CARD_ALPHA_ANIMATION_MS)
        }, label = "quizCardAlpha"
    )

    LaunchedEffect(questionId) {
        isDragging = false
        cardOffsetX = 0f
        cardAlpha = 1f
    }

    Text(
        text = prompt,
        modifier = Modifier
            .fillMaxWidth()
            .onSizeChanged { cardWidthPx = it.width.toFloat() }
            .offset { IntOffset(animatedCardOffsetX.roundToInt(), 0) }
            .alpha(animatedCardAlpha)
            .pointerInput(questionId) {
                var totalDrag = 0f
                detectHorizontalDragGestures(onDragStart = {
                    totalDrag = 0f
                    isDragging = true
                }, onHorizontalDrag = { change, dragAmount ->
                    change.consume()
                    totalDrag += dragAmount
                    cardOffsetX += dragAmount
                    val fadeDistance = (cardWidthPx * CARD_FADE_DISTANCE_FACTOR).coerceAtLeast(1f)
                    cardAlpha = (1f - (cardOffsetX.absoluteValue / fadeDistance)).coerceIn(
                        CARD_MIN_ALPHA, 1f
                    )
                }, onDragEnd = {
                    isDragging = false
                    val dismissDistance = cardWidthPx * CARD_DISMISS_DISTANCE_FACTOR
                    when {
                        totalDrag >= SWIPE_THRESHOLD_PX -> {
                            cardOffsetX = dismissDistance
                            cardAlpha = 0f
                            onAnswer(true)
                        }

                        totalDrag <= -SWIPE_THRESHOLD_PX -> {
                            cardOffsetX = -dismissDistance
                            cardAlpha = 0f
                            onAnswer(false)
                        }

                        else -> {
                            cardOffsetX = 0f
                            cardAlpha = 1f
                        }
                    }
                }, onDragCancel = {
                    totalDrag = 0f
                    isDragging = false
                    cardOffsetX = 0f
                    cardAlpha = 1f
                })
            })
}
