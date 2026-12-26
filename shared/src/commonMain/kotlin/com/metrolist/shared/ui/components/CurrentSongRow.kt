package com.metrolist.shared.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.queue_current_paused
import com.metrolist.shared.generated.resources.queue_current_playing
import org.jetbrains.compose.resources.stringResource

private val NeutralSubtitleColor = Color(0xFFB3B3B3)
private val SpotifyGreen = Color(0xFF1DB954)

data class CurrentSongColors(
    val container: Color,
    val content: Color,
    val subtitle: Color,
    val link: Color,
)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun animateCurrentSongColors(
    isCurrent: Boolean,
    colorScheme: ColorScheme = MaterialTheme.colorScheme,
    container: Color = Color.Transparent,
    content: Color = Color.White,
    subtitle: Color = NeutralSubtitleColor,
): CurrentSongColors {
    val initialCurrent = remember { isCurrent }
    var hasBeenCurrent by remember { mutableStateOf(initialCurrent) }
    if (isCurrent) hasBeenCurrent = true
    if (!hasBeenCurrent) {
        return CurrentSongColors(
            container = container,
            content = content,
            subtitle = NeutralSubtitleColor,
            link = SpotifyGreen,
        )
    }
    val progress = remember { Animatable(if (initialCurrent) 1f else 0f) }
    val spec = MaterialTheme.motionScheme.fastEffectsSpec<Float>()
    LaunchedEffect(isCurrent, spec) {
        val target = if (isCurrent) 1f else 0f
        if (progress.value != target) {
            progress.animateTo(target, spec)
        }
    }
    val value = progress.value
    return CurrentSongColors(
        container = container,
        content = lerp(content, SpotifyGreen, value),
        subtitle = NeutralSubtitleColor,
        link = SpotifyGreen,
    )
}

/**
 * Tiny zero-lag Spotify-style 3-bar active track visualizer (12.dp x 12.dp).
 * Animates only while [isPlaying] is true; paused renders 3 static short bars with zero animation ticks.
 */
@Composable
fun PlayingBarsIndicator(
    isPlaying: Boolean,
    modifier: Modifier = Modifier,
    color: Color = SpotifyGreen,
) {
    if (!isPlaying) {
        Canvas(modifier = modifier.size(12.dp)) {
            val barW = size.width / 5f
            val gap = barW
            val h = size.height * 0.28f
            val y = size.height - h
            for (i in 0..2) {
                drawRoundRect(
                    color = color,
                    topLeft = Offset(x = i * (barW + gap), y = y),
                    size = Size(width = barW, height = h),
                    cornerRadius = CornerRadius(barW / 2f, barW / 2f),
                )
            }
        }
        return
    }
    val transition = rememberInfiniteTransition(label = "playingBars")
    val bar1 by transition.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(tween(420, easing = LinearEasing), RepeatMode.Reverse),
        label = "bar1",
    )
    val bar2 by transition.animateFloat(
        initialValue = 0.90f,
        targetValue = 0.30f,
        animationSpec = infiniteRepeatable(tween(340, easing = LinearEasing), RepeatMode.Reverse),
        label = "bar2",
    )
    val bar3 by transition.animateFloat(
        initialValue = 0.40f,
        targetValue = 0.85f,
        animationSpec = infiniteRepeatable(tween(500, easing = LinearEasing), RepeatMode.Reverse),
        label = "bar3",
    )
    Canvas(modifier = modifier.size(12.dp)) {
        val barW = size.width / 5f
        val gap = barW
        val heights = floatArrayOf(bar1, bar2, bar3)
        for (i in 0..2) {
            val h = (size.height * heights[i]).coerceAtLeast(barW)
            drawRoundRect(
                color = color,
                topLeft = Offset(x = i * (barW + gap), y = size.height - h),
                size = Size(width = barW, height = h),
                cornerRadius = CornerRadius(barW / 2f, barW / 2f),
            )
        }
    }
}

@Composable
fun Modifier.currentSongSemantics(
    isCurrent: Boolean,
    isPlaying: Boolean,
): Modifier {
    if (!isCurrent) return this
    val description = stringResource(if (isPlaying) Res.string.queue_current_playing else Res.string.queue_current_paused)
    return semantics { stateDescription = description }
}
