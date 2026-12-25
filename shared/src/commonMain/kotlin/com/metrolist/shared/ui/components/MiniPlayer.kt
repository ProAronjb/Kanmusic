/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.shared.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.currentStateAsState
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.pause
import com.metrolist.shared.generated.resources.play
import com.metrolist.shared.model.SongItem
import com.metrolist.shared.model.previewThumbnailUrl
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.settings.displayNames
import com.metrolist.shared.ui.components.images.AsyncImage
import com.metrolist.shared.ui.haptics.HapticEvent
import com.metrolist.shared.ui.haptics.rememberMetrolistHaptics
import com.metrolist.shared.ui.icons.MetrolistIcons
import com.metrolist.shared.ui.theme.rememberArtworkSeedColor
import org.jetbrains.compose.resources.stringResource

/**
 * Flat Spotify-style mini-player with zero live blur, zero shadows, and draw-phase-only progress.
 * Reads [positionMs] strictly inside [drawBehind] so playback ticks never trigger recomposition.
 */
@Composable
fun MiniPlayer(
    song: SongItem,
    isPlaying: Boolean,
    isLoading: Boolean,
    positionMs: () -> Long,
    durationMs: Long,
    onTogglePlay: () -> Unit,
    onSkipNext: () -> Unit,
    onSkipPrevious: () -> Unit,
    onExpand: () -> Unit,
    modifier: Modifier = Modifier,
    isLiked: Boolean = false,
    onLike: (() -> Unit)? = null,
    artistId: String? = null,
    isArtistSubscribed: Boolean = false,
    onSubscribeToggle: (() -> Unit)? = null,
    onAddToPlaylist: (() -> Unit)? = null,
    canSkipNext: Boolean = true,
    canSkipPrevious: Boolean = true,
    error: String? = null,
    isActive: Boolean = true,
    playbackEnabled: Boolean = true,
) {
    val haptics = rememberMetrolistHaptics()
    val lifecycleState by LocalLifecycleOwner.current.lifecycle.currentStateAsState()
    val active = isActive && lifecycleState == Lifecycle.State.RESUMED
    val artworkSeedColor = if (active) rememberArtworkSeedColor(song.thumbnail) else null
    val backgroundColor =
        remember(artworkSeedColor) {
            if (artworkSeedColor != null) {
                Color(
                    red = (artworkSeedColor.red * 0.28f + 0.08f).coerceIn(0f, 1f),
                    green = (artworkSeedColor.green * 0.28f + 0.08f).coerceIn(0f, 1f),
                    blue = (artworkSeedColor.blue * 0.28f + 0.08f).coerceIn(0f, 1f),
                    alpha = 1f,
                )
            } else {
                Color(0xFF282828)
            }
        }
    val artistNames = remember(song.id, song.artists) { song.artists.displayNames() }
    val layoutDirection = LocalLayoutDirection.current
    val swipeThreshold = with(LocalDensity.current) { 72.dp.toPx() }
    var dragAccumulator by remember(song.id) { mutableFloatStateOf(0f) }
    val shape = RoundedCornerShape(6.dp)
    val trackBgColor = Color.White.copy(alpha = 0.22f)
    val trackFillColor = Color.White

    Box(
        modifier =
            modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp)
                .height(56.dp)
                .clip(shape)
                .background(backgroundColor)
                .pointerInput(song.id, canSkipNext, canSkipPrevious, layoutDirection, swipeThreshold) {
                    detectHorizontalDragGestures(
                        onDragStart = { dragAccumulator = 0f },
                        onHorizontalDrag = { _, dragAmount -> dragAccumulator += dragAmount },
                        onDragEnd = {
                            val logical = if (layoutDirection == LayoutDirection.Rtl) -dragAccumulator else dragAccumulator
                            if (logical < -swipeThreshold && canSkipNext) {
                                onSkipNext()
                            } else if (logical > swipeThreshold && canSkipPrevious) {
                                onSkipPrevious()
                            }
                            dragAccumulator = 0f
                        },
                        onDragCancel = { dragAccumulator = 0f },
                    )
                }.clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onExpand,
                ).drawBehind {
                    val lineHeightPx = 2.dp.toPx()
                    val y = size.height - lineHeightPx
                    drawRect(
                        color = trackBgColor,
                        topLeft = Offset(0f, y),
                        size = Size(size.width, lineHeightPx),
                    )
                    if (durationMs > 0L) {
                        val fraction = (positionMs().toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
                        drawRect(
                            color = trackFillColor,
                            topLeft = Offset(0f, y),
                            size = Size(size.width * fraction, lineHeightPx),
                        )
                    }
                },
    ) {
        Row(
            modifier = Modifier.fillMaxSize().padding(start = 8.dp, end = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AsyncImage(
                url = song.previewThumbnailUrl ?: song.thumbnail,
                contentDescription = song.title,
                contentScale = ContentScale.Crop,
                shape = RoundedCornerShape(4.dp),
                modifier = Modifier.size(40.dp).clip(RoundedCornerShape(4.dp)).background(Color(0xFF181818)),
            )

            Spacer(Modifier.width(10.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = song.title,
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (artistNames.isNotBlank()) {
                    Text(
                        text = artistNames,
                        color = Color(0xFFB3B3B3),
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Spacer(Modifier.width(8.dp))

            Box(
                modifier =
                    Modifier
                        .size(40.dp)
                        .clickable(
                            enabled = playbackEnabled,
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                        ) {
                            haptics.perform(HapticEvent.PRESS)
                            onTogglePlay()
                        },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (isPlaying) MetrolistIcons.Filled.Pause else MetrolistIcons.Filled.PlayArrow,
                    contentDescription = stringResource(if (isPlaying) Res.string.pause else Res.string.play),
                    tint = Color.White,
                    modifier = Modifier.size(26.dp),
                )
            }
        }
    }
}
