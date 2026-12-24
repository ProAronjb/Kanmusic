/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.metrolist.shared.ui.player

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.metrolist.shared.constants.QueuePeekHeight
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.collapse
import com.metrolist.shared.generated.resources.hours
import com.metrolist.shared.generated.resources.hours_and_minutes
import com.metrolist.shared.generated.resources.less_than_one_minute
import com.metrolist.shared.generated.resources.minutes
import com.metrolist.shared.generated.resources.more_options
import com.metrolist.shared.generated.resources.mute
import com.metrolist.shared.generated.resources.sleep_timer
import com.metrolist.shared.generated.resources.sleep_timer_end_current_song_description
import com.metrolist.shared.generated.resources.sleep_timer_end_of_playlist_description
import com.metrolist.shared.generated.resources.sleep_timer_remaining
import com.metrolist.shared.generated.resources.unmute
import com.metrolist.shared.generated.resources.volume
import com.metrolist.shared.model.RepeatMode
import com.metrolist.shared.playback.LocalPlayerSession
import com.metrolist.shared.playback.SleepTimerState
import com.metrolist.shared.ui.LocalIsTv
import com.metrolist.shared.ui.components.PlayerConnectedButtonGroup
import com.metrolist.shared.ui.components.focusOutline
import com.metrolist.shared.ui.components.formatSleepTimerRemaining
import com.metrolist.shared.ui.components.playerControlBlend
import com.metrolist.shared.ui.components.playerControlContentColor
import com.metrolist.shared.ui.components.playerInactiveControlContainerColor
import com.metrolist.shared.ui.haptics.HapticEvent
import com.metrolist.shared.ui.haptics.rememberMetrolistHaptics
import com.metrolist.shared.ui.icons.MetrolistIcons
import com.metrolist.shared.ui.navigation.navigationPopupSource
import com.metrolist.shared.utils.Logger
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun Modifier.focusedPlayerBorder(
    shape: Shape,
    color: Color = MaterialTheme.colorScheme.primary,
    borderWidth: Dp = 3.dp,
): Modifier = focusOutline(shape, color, borderWidth)

@Composable
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
internal fun PlayerBottomControls(
    sleepTimerState: SleepTimerState,
    onShowSleepTimer: () -> Unit,
    isShuffleOn: Boolean,
    onToggleShuffle: (() -> Unit)?,
    repeatMode: Int,
    onToggleRepeat: () -> Unit,
    navigationBarBottomPadding: Dp,
    onOpenQueue: () -> Unit,
    onShowPlayerMenu: () -> Unit,
    isLyricsVisible: Boolean,
    onIsLyricsVisibleChange: (Boolean) -> Unit,
    isVideoAvailable: Boolean = false,
    onFullscreenClick: (() -> Unit)? = null,
    isFullscreen: Boolean = false,
    onDeviceConnectClick: (() -> Unit)? = null,
    isDeviceConnectActive: Boolean = false,
    onCastClick: (() -> Unit)? = null,
    isCasting: Boolean = false,
    onVideoClick: (() -> Unit)? = null,
    isVideoActive: Boolean = false,
    isVideoEnabled: Boolean = true,
    onCollapse: (() -> Unit)? = null,
    showSleepTimerButton: Boolean = true,
    // Drops the space kept for a drag handle that only TV draws.
    compactHandleSpace: Boolean = false,
    modifier: Modifier = Modifier,
    isListenTogetherGuest: Boolean = false,
    controlHeight: Dp = QueuePeekHeight,
    touchTarget: Dp = 40.dp,
    showQueueHandle: Boolean = true,
) {
    val hapticManager = rememberMetrolistHaptics()
    val playerConnection = LocalPlayerSession.current
    val volume by playerConnection?.volume?.collectAsState() ?: remember { mutableFloatStateOf(1f) }
    var lastAudibleVolume by remember { mutableFloatStateOf(1f) }

    LaunchedEffect(volume) {
        if (volume > 0.01f) lastAudibleVolume = volume
    }

    Column(
        modifier =
            modifier
                .fillMaxWidth()
                .focusProperties { canFocus = false }
                .clickable(
                    enabled = showQueueHandle,
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {
                        hapticManager.perform(HapticEvent.PRESS)
                        onOpenQueue()
                    },
                ).padding(bottom = navigationBarBottomPadding),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (showQueueHandle) {
            Spacer(modifier = Modifier.height(8.dp))
            if (LocalIsTv.current) {
                Box(
                    modifier =
                        Modifier
                            .width(36.dp)
                            .height(4.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)),
                )
                Spacer(modifier = Modifier.height(12.dp))
            } else {
                Spacer(modifier = Modifier.height(if (compactHandleSpace) 8.dp else 16.dp))
            }
        }
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .padding(top = 4.dp, bottom = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Slim Apple Music-style volume slider row.
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(
                    imageVector = MetrolistIcons.AutoMirrored.Filled.VolumeDown,
                    contentDescription = stringResource(Res.string.mute),
                    tint = Color.White.copy(alpha = 0.55f),
                    modifier =
                        Modifier
                            .size(18.dp)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                            ) {
                                hapticManager.perform(HapticEvent.PRESS)
                                if (volume > 0.01f) {
                                    playerConnection?.setVolume(0f)
                                } else {
                                    playerConnection?.setVolume(lastAudibleVolume.coerceAtLeast(0.25f))
                                }
                            },
                )
                Slider(
                    value = volume.coerceIn(0f, 1f),
                    onValueChange = { newVolume -> playerConnection?.setVolume(newVolume.coerceIn(0f, 1f)) },
                    modifier = Modifier.weight(1f).height(24.dp),
                    colors =
                        SliderDefaults.colors(
                            thumbColor = Color.Transparent,
                            activeTrackColor = Color.White.copy(alpha = 0.85f),
                            inactiveTrackColor = Color.White.copy(alpha = 0.22f),
                        ),
                )
                Icon(
                    imageVector = MetrolistIcons.AutoMirrored.Filled.VolumeUp,
                    contentDescription = stringResource(Res.string.volume),
                    tint = Color.White.copy(alpha = 0.55f),
                    modifier =
                        Modifier
                            .size(18.dp)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                            ) {
                                hapticManager.perform(HapticEvent.PRESS)
                                playerConnection?.setVolume(1f)
                            },
                )
            }

            // Apple Music-style 3-icon bottom utility row: Lyrics | Output/Cast | Queue.
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val lyricsActive = isLyricsVisible
                Box(
                    modifier =
                        Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (lyricsActive) Color.White.copy(alpha = 0.18f) else Color.Transparent)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                            ) {
                                Logger.d("Haptics", "Trigger PlayerScreen lyrics button click")
                                hapticManager.toggle(!isLyricsVisible)
                                onIsLyricsVisibleChange(!isLyricsVisible)
                            },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = MetrolistIcons.Outlined.Lyrics,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = if (lyricsActive) 1f else 0.65f),
                        modifier = Modifier.size(22.dp),
                    )
                }

                val outputClick = onCastClick ?: onDeviceConnectClick
                val outputActive = isCasting || isDeviceConnectActive
                Box(
                    modifier =
                        Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (outputActive) Color.White.copy(alpha = 0.18f) else Color.Transparent)
                            .clickable(
                                enabled = outputClick != null,
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                            ) {
                                hapticManager.perform(HapticEvent.PRESS)
                                outputClick?.invoke()
                            },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = MetrolistIcons.Outlined.Cast,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = if (outputActive) 1f else 0.65f),
                        modifier = Modifier.size(22.dp),
                    )
                }

                val hasQueueModeActive = isShuffleOn || repeatMode != 0
                Box(
                    modifier =
                        Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                            ) {
                                hapticManager.perform(HapticEvent.PRESS)
                                onOpenQueue()
                            },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = MetrolistIcons.AutoMirrored.Outlined.QueueMusic,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = if (hasQueueModeActive) 1f else 0.65f),
                        modifier = Modifier.size(24.dp),
                    )
                    if (hasQueueModeActive) {
                        Box(
                            modifier =
                                Modifier
                                    .align(Alignment.BottomCenter)
                                    .padding(bottom = 5.dp)
                                    .size(4.dp)
                                    .clip(CircleShape)
                                    .background(Color.White),
                        )
                    }
                }
            }
        }
    }
}

internal fun shouldShowVideoButton(
    isListenTogetherGuest: Boolean,
    hideVideoSongs: Boolean,
    videoPlaybackEnabled: Boolean,
    songId: String?,
    musicVideoType: String?,
    isLocalSong: Boolean,
    isUploadedSong: Boolean,
): Boolean {
    if (isListenTogetherGuest) return false
    if (hideVideoSongs || !videoPlaybackEnabled) return false
    if (songId == null) return false
    if (isLocalSong || isUploadedSong || songId.startsWith("local_")) return false
    return true
}

@Composable
internal fun sleepTimerContentDescription(state: SleepTimerState): String {
    if (state.isActive && state.stopAtEndOfPlaylist) return stringResource(Res.string.sleep_timer_end_of_playlist_description)
    if (state.isActive && state.stopAfterCurrentSong) return stringResource(Res.string.sleep_timer_end_current_song_description)
    val remainingMs = state.remainingMs?.takeIf { state.isActive } ?: return stringResource(Res.string.sleep_timer)
    val totalMinutes = (remainingMs / 60_000L).coerceAtLeast(0L)
    val hours = totalMinutes / 60L
    val minutes = totalMinutes % 60L
    val duration =
        when {
            hours > 0L && minutes > 0L -> {
                stringResource(
                    Res.string.hours_and_minutes,
                    pluralStringResource(Res.plurals.hours, hours.toInt(), hours),
                    pluralStringResource(Res.plurals.minutes, minutes.toInt(), minutes),
                )
            }

            hours > 0L -> {
                pluralStringResource(Res.plurals.hours, hours.toInt(), hours)
            }

            totalMinutes > 0L -> {
                pluralStringResource(Res.plurals.minutes, totalMinutes.toInt(), totalMinutes)
            }

            else -> {
                stringResource(Res.string.less_than_one_minute)
            }
        }
    return stringResource(Res.string.sleep_timer_remaining, duration)
}
