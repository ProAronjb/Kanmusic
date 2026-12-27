package com.metrolist.shared.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex

/**
 * Edge-to-edge tap modifier for pinned top-bar buttons.
 *
 * Observes pointers during [PointerEventPass.Initial] so taps fire immediately
 * even while a sibling scroll container is flinging, and never draws a rectangular
 * ripple across an oversized hit box.
 */
@Composable
fun Modifier.fastEdgeTap(
    onClick: () -> Unit,
    onPressedChange: (Boolean) -> Unit = {},
): Modifier {
    val currentOnClick by rememberUpdatedState(onClick)
    val currentOnPressedChange by rememberUpdatedState(onPressedChange)
    return this
        .semantics {
            role = Role.Button
            this.onClick(label = null) {
                currentOnClick()
                true
            }
        }.pointerInput(Unit) {
            awaitEachGesture {
                val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                val downPos = down.position
                val pointerId = down.id
                val slop = viewConfiguration.touchSlop * 2.5f
                currentOnPressedChange(true)
                var movedTooFar = false
                try {
                    while (true) {
                        val event = awaitPointerEvent(pass = PointerEventPass.Initial)
                        val change = event.changes.firstOrNull { it.id == pointerId } ?: break
                        if ((change.position - downPos).getDistance() > slop) {
                            movedTooFar = true
                            currentOnPressedChange(false)
                        }
                        if (!change.pressed) {
                            if (!movedTooFar) {
                                change.consume()
                                currentOnClick()
                            }
                            break
                        }
                    }
                } finally {
                    currentOnPressedChange(false)
                }
            }
        }
}

/**
 * Oversized hit-target container with circular press feedback confined to the inner icon/circle.
 */
@Composable
fun FastEdgeTapBox(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    contentAlignment: Alignment = Alignment.Center,
    innerAlignmentPaddingStart: Dp = 0.dp,
    innerAlignmentPaddingEnd: Dp = 0.dp,
    pressedHighlightColor: Color = Color.White.copy(alpha = 0.16f),
    highlightSize: Dp = 40.dp,
    content: @Composable (pressed: Boolean) -> Unit,
) {
    var pressed by remember { mutableStateOf(false) }
    Box(
        modifier =
            modifier
                .zIndex(30f)
                .fastEdgeTap(
                    onClick = onClick,
                    onPressedChange = { pressed = it },
                ),
        contentAlignment = contentAlignment,
    ) {
        Box(
            modifier =
                Modifier
                    .padding(start = innerAlignmentPaddingStart, end = innerAlignmentPaddingEnd)
                    .size(highlightSize)
                    .clip(CircleShape)
                    .background(if (pressed) pressedHighlightColor else Color.Transparent),
            contentAlignment = Alignment.Center,
        ) {
            content(pressed)
        }
    }
}
