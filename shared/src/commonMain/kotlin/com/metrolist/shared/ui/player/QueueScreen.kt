/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.metrolist.shared.ui.player

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalIconToggleButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxDefaults
import androidx.compose.material3.SwipeToDismissBoxState
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.focusRestorer
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.action_download
import com.metrolist.shared.generated.resources.action_like
import com.metrolist.shared.generated.resources.add_to_playlist
import com.metrolist.shared.generated.resources.clear_selection
import com.metrolist.shared.generated.resources.collapse
import com.metrolist.shared.generated.resources.delete
import com.metrolist.shared.generated.resources.deselect_all
import com.metrolist.shared.generated.resources.deselect_track_by_artist
import com.metrolist.shared.generated.resources.explicit
import com.metrolist.shared.generated.resources.filter_downloaded
import com.metrolist.shared.generated.resources.liked
import com.metrolist.shared.generated.resources.lock_queue
import com.metrolist.shared.generated.resources.more_options
import com.metrolist.shared.generated.resources.n_selected
import com.metrolist.shared.generated.resources.pause_track_by_artist
import com.metrolist.shared.generated.resources.play
import com.metrolist.shared.generated.resources.play_track_by_artist
import com.metrolist.shared.generated.resources.queue
import com.metrolist.shared.generated.resources.queue_loading
import com.metrolist.shared.generated.resources.queue_move_hint
import com.metrolist.shared.generated.resources.queue_select_hint
import com.metrolist.shared.generated.resources.queue_track_count_duration
import com.metrolist.shared.generated.resources.removed_from_queue
import com.metrolist.shared.generated.resources.repeat_mode_all
import com.metrolist.shared.generated.resources.repeat_mode_off
import com.metrolist.shared.generated.resources.repeat_mode_one
import com.metrolist.shared.generated.resources.saved_to_library
import com.metrolist.shared.generated.resources.select_all
import com.metrolist.shared.generated.resources.select_track_by_artist
import com.metrolist.shared.generated.resources.shuffle
import com.metrolist.shared.generated.resources.suggested_tracks
import com.metrolist.shared.generated.resources.undo
import com.metrolist.shared.generated.resources.unlock_queue
import com.metrolist.shared.generated.resources.up_next
import com.metrolist.shared.model.RadioQueueChip
import com.metrolist.shared.model.moveSelection
import com.metrolist.shared.playback.LocalPlayerSession
import com.metrolist.shared.playback.QueueRemoval
import com.metrolist.shared.playback.SleepTimerState
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.ui.LocalIsTv
import com.metrolist.shared.ui.components.AiBadge
import com.metrolist.shared.ui.components.ChipShelf
import com.metrolist.shared.ui.components.ContainedLoadingIndicator
import com.metrolist.shared.ui.components.LocalPlayerAppColorScheme
import com.metrolist.shared.ui.components.PlayerMenuAction
import com.metrolist.shared.ui.components.PlayingBarsIndicator
import com.metrolist.shared.ui.components.ReorderMenu
import com.metrolist.shared.ui.components.aiLabeledIds
import com.metrolist.shared.ui.components.animateCurrentSongColors
import com.metrolist.shared.ui.components.animatedCurrentSongArtworkShape
import com.metrolist.shared.ui.components.currentSongSemantics
import com.metrolist.shared.ui.components.images.AsyncImage
import com.metrolist.shared.ui.components.isAiLabeled
import com.metrolist.shared.ui.components.rememberArtworkShapeRotation
import com.metrolist.shared.ui.components.squareArtworkSlot
import com.metrolist.shared.ui.haptics.HapticEvent
import com.metrolist.shared.ui.haptics.rememberMetrolistHaptics
import com.metrolist.shared.ui.icons.MetrolistIcons
import com.metrolist.shared.ui.icons.SongStatusIcons
import com.metrolist.shared.ui.menu.ExpressiveSelectionMenu
import com.metrolist.shared.ui.menu.cursorContextMenu
import com.metrolist.shared.ui.menu.rememberCursorContextMenuState
import com.metrolist.shared.ui.navigation.NavigationBackHandler
import com.metrolist.shared.ui.navigation.navigationPopupSource
import com.metrolist.shared.ui.theme.rememberReducedMotion
import com.metrolist.shared.ui.tv.TvReorderScrollTarget
import com.metrolist.shared.ui.tv.tvFocusHighlight
import com.metrolist.shared.ui.tv.tvRowActions
import com.metrolist.shared.ui.utils.DragScrollableColumn
import com.metrolist.shared.ui.utils.queueVerticalBlur
import com.metrolist.shared.ui.utils.turn
import com.metrolist.shared.utils.Logger
import com.metrolist.shared.utils.formatQueueDuration
import com.metrolist.shared.viewmodels.PlayerViewModel
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.getPluralString
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import sh.calvin.reorderable.ReorderableItem
import sh.calvin.reorderable.rememberReorderableLazyListState

private val queueHorizontalInset = 12.dp
private val queueItemGap = 4.dp
private val queueItemShape = RoundedCornerShape(12.dp)

sealed class QueueEvent {
    data class PlayTrack(
        val entryKey: Long,
    ) : QueueEvent()

    data class OpenTrackMenu(
        val entryKey: Long,
        val offset: DpOffset = DpOffset.Zero,
    ) : QueueEvent()

    data class AddTrackToPlaylist(
        val entryKey: Long,
    ) : QueueEvent()

    data class DownloadTrack(
        val entryKey: Long,
    ) : QueueEvent()

    data class ToggleTrackLike(
        val entryKey: Long,
    ) : QueueEvent()

    data class SelectChip(
        val id: String,
    ) : QueueEvent()

    data class SelectTrack(
        val entryKey: Long,
    ) : QueueEvent()

    data class DeselectTrack(
        val entryKey: Long,
    ) : QueueEvent()

    data class ReorderTrack(
        val fromEntryKey: Long,
        val toEntryKey: Long,
    ) : QueueEvent()

    data class RemoveTrack(
        val entryKey: Long,
    ) : QueueEvent()

    data object SelectAll : QueueEvent()

    data object AddSelectedToPlaylist : QueueEvent()

    data object ClearSelection : QueueEvent()

    data object DeleteSelected : QueueEvent()

    data object DownloadSelected : QueueEvent()

    data object LikeSelected : QueueEvent()

    data object ToggleShuffle : QueueEvent()

    data object CycleRepeat : QueueEvent()

    data object ToggleSleepTimer : QueueEvent()

    data object TogglePlayPause : QueueEvent()

    data object Previous : QueueEvent()

    data object Next : QueueEvent()

    data object CommitReorder : QueueEvent()

    data object CollapseToolbar : QueueEvent()

    data object Dismiss : QueueEvent()
}

data class QueueTrack(
    val id: String,
    val title: String,
    val artist: String,
    val thumbnailUrl: String?,
    val duration: Long?,
    val isExplicit: Boolean,
    val isLiked: Boolean,
    val isSaved: Boolean,
    val isDownloaded: Boolean = false,
    val isSuggested: Boolean = false,
    val canRemove: Boolean = true,
    val queueIndex: Int = -1,
    val entryKey: Long = -1L,
    val uniqueKey: String = id,
    val thumbnailAspectRatio: Float = 1f,
    val checkAiLabel: Boolean = false,
)

internal fun prepareQueueTracks(
    items: List<PlayerViewModel.QueueItemUiModel>,
    entryKeys: List<Long>,
    downloadedSongIds: Set<String>,
): List<QueueTrack> =
    items.mapIndexed { index, item ->
        val entryKey = entryKeys[index]
        QueueTrack(
            id = item.id,
            title = item.title,
            artist = item.artists,
            thumbnailUrl = item.thumbnail,
            duration = item.duration,
            isExplicit = item.isExplicit,
            isLiked = item.isLiked,
            isSaved = item.isSaved,
            isDownloaded = item.id in downloadedSongIds,
            isSuggested = item.isSuggested,
            canRemove = entryKey >= 0,
            queueIndex = index,
            entryKey = entryKey,
            uniqueKey = entryKey.toString(),
            thumbnailAspectRatio = item.thumbnailAspectRatio,
            checkAiLabel = item.checkAiLabel,
        )
    }

internal fun QueueTrack.durationText(
    isActive: Boolean,
    currentDuration: Long?,
): String = formatQueueDuration(duration?.takeIf { it > 0L } ?: currentDuration?.takeIf { isActive && it > 0L })

internal fun queueTotalDuration(
    items: List<PlayerViewModel.QueueItemUiModel>,
    entryKeys: List<Long>,
    currentQueueIndex: Int,
    currentDuration: Long,
): Long? {
    var totalDuration = 0L
    items.forEachIndexed { index, item ->
        if (entryKeys[index] >= 0L) {
            val duration =
                item.duration?.takeIf { it > 0L }
                    ?: currentDuration.takeIf { index == currentQueueIndex && it > 0L }
                    ?: return null
            totalDuration += duration
        }
    }
    return totalDuration
}

internal fun QueueTrack.isReorderTarget(
    draggingEntryKey: Long?,
    selectedEntryKeys: Set<Long>,
): Boolean =
    canRemove && entryKey != draggingEntryKey &&
        (draggingEntryKey !in selectedEntryKeys || entryKey !in selectedEntryKeys)

internal fun reconcileReorderedTracks(
    current: List<QueueTrack>,
    incoming: List<QueueTrack>,
    hasPendingReorder: Boolean,
): List<QueueTrack> {
    if (!hasPendingReorder || current.size != incoming.size) return incoming
    val incomingByKey = incoming.associateBy(QueueTrack::uniqueKey)
    if (incomingByKey.keys != current.mapTo(mutableSetOf(), QueueTrack::uniqueKey)) return incoming
    return current.mapIndexed { index, track -> incomingByKey.getValue(track.uniqueKey).copy(queueIndex = index) }
}

data class PlaylistInfo(
    val name: String,
    val trackCount: Int,
    val totalDuration: String,
)

data class QueueScreenState(
    val playlist: PlaylistInfo? = null,
    val chips: List<RadioQueueChip> = emptyList(),
    val tracks: List<QueueTrack> = emptyList(),
    val suggestedTracks: List<QueueTrack> = emptyList(),
    val isShuffleOn: Boolean = false,
    val repeatMode: Int = 0,
    val toolbarExpanded: Boolean = false,
    val isQueueLoading: Boolean = false,
    val selectedEntryKeys: Set<Long> = emptySet(),
    val canControlPlayback: Boolean = true,
    val currentEntryKey: Long? = null,
    val isPlaying: Boolean = false,
    val currentDuration: Long? = null,
)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun QueueScreen(
    queueState: QueueScreenState,
    onEvent: (QueueEvent) -> Unit,
    onDismiss: () -> Unit,
    isListenTogetherGuest: Boolean = false,
    modifier: Modifier = Modifier,
    nestedScrollConnection: NestedScrollConnection? = null,
    backHandlerEnabled: Boolean = true,
    handleDismissalBack: Boolean = true,
    reorderEnabled: Boolean = true,
    onReorderingChanged: (Boolean) -> Unit = {},
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    session: QueueSession? = null,
    isDesktopPanel: Boolean = false,
    headerActions: @Composable RowScope.() -> Unit = {},
) {
    // Suggested tracks are a feed, so labeled songs leave them. Queued songs stay and show a badge.
    val labeled = aiLabeledIds()
    val suggestions =
        remember(queueState.suggestedTracks, labeled) {
            if (labeled.isEmpty()) {
                queueState.suggestedTracks
            } else {
                queueState.suggestedTracks.filterNot {
                    it.checkAiLabel && it.id in labeled
                }
            }
        }
    val state = if (suggestions === queueState.suggestedTracks) queueState else queueState.copy(suggestedTracks = suggestions)
    val lazyListState = session?.listState ?: rememberLazyListState()
    val hapticManager = rememberMetrolistHaptics()
    val hasSelection = state.selectedEntryKeys.isNotEmpty()
    var draggingEntryKey by remember { mutableStateOf<Long?>(null) }
    val isUnlocked = !Settings.shared.isQueueLocked
    val isTv = LocalIsTv.current
    val swipeToRemoveWhenLocked = !isDesktopPanel && !isTv && Settings.shared.swipeToRemoveFromQueue
    val queueFocusRequester = remember { FocusRequester() }
    var tvMovement by remember { mutableStateOf(TvQueueMovement()) }
    var tvSelecting by remember { mutableStateOf(hasSelection) }
    var tvMenuOpen by remember { mutableStateOf(false) }
    var tvMenuEntryKey by remember { mutableStateOf<Long?>(null) }
    var focusedEntryKey by remember { mutableStateOf<Long?>(null) }
    var restoreFocusKey by remember { mutableStateOf<Long?>(null) }
    val tvEntryKeys = remember(state.tracks) { state.tracks.filter { it.canRemove }.map(QueueTrack::entryKey) }
    LaunchedEffect(tvEntryKeys, state.canControlPlayback, isListenTogetherGuest) {
        tvMovement = if (state.canControlPlayback && !isListenTogetherGuest) tvMovement.reconcile(tvEntryKeys) else TvQueueMovement()
    }
    val trackEvent: (QueueEvent) -> Unit = { event ->
        if (isTv && event is QueueEvent.OpenTrackMenu) {
            tvMovement = tvMovement.place()
            tvMenuEntryKey = event.entryKey
            tvMenuOpen = true
        } else {
            onEvent(event)
        }
    }
    val dismissTvMenu = {
        tvMenuOpen = false
        restoreFocusKey = focusedEntryKey
    }
    val canControlPlayback = state.canControlPlayback && !isListenTogetherGuest
    val showReorderHandleSpace = !isTv && isUnlocked && canControlPlayback
    val navigationBarBottomPadding = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val allTracks = remember(state.tracks, state.suggestedTracks) { state.tracks + state.suggestedTracks }
    val queueSelectionActions =
        if (hasSelection) {
            listOfNotNull(
                state.tracks
                    .firstOrNull { it.entryKey in state.selectedEntryKeys }
                    ?.takeIf { canControlPlayback }
                    ?.let { track ->
                        PlayerMenuAction(MetrolistIcons.Rounded.PlayArrow, stringResource(Res.string.play)) {
                            onEvent(QueueEvent.PlayTrack(track.entryKey))
                        }
                    },
                PlayerMenuAction(MetrolistIcons.AutoMirrored.Outlined.PlaylistAdd, stringResource(Res.string.add_to_playlist)) {
                    onEvent(QueueEvent.AddSelectedToPlaylist)
                },
                PlayerMenuAction(MetrolistIcons.Outlined.Download, stringResource(Res.string.action_download)) {
                    onEvent(QueueEvent.DownloadSelected)
                },
                PlayerMenuAction(
                    MetrolistIcons.Outlined.Delete,
                    stringResource(Res.string.delete),
                    enabled = canControlPlayback && allTracks.any { it.canRemove && it.entryKey in state.selectedEntryKeys },
                ) { onEvent(QueueEvent.DeleteSelected) },
                PlayerMenuAction(MetrolistIcons.Rounded.FavoriteBorder, stringResource(Res.string.action_like)) {
                    onEvent(QueueEvent.LikeSelected)
                },
            )
        } else {
            emptyList()
        }
    var hasScrolledToCurrent by remember { mutableStateOf(false) }
    val queueHeadingCount = if (!isDesktopPanel && state.tracks.isNotEmpty()) 1 else 0
    var tvScrollTarget by remember { mutableStateOf<TvReorderScrollTarget?>(null) }
    val trackKeys = remember(state.tracks) { state.tracks.map(QueueTrack::uniqueKey) }
    LaunchedEffect(tvScrollTarget, trackKeys, queueHeadingCount) {
        val target = tvScrollTarget ?: return@LaunchedEffect
        val index = target.listIndex(trackKeys, queueHeadingCount) ?: return@LaunchedEffect
        withFrameNanos { }
        val layout = lazyListState.layoutInfo
        val visible =
            layout.visibleItemsInfo.any {
                it.key == target.key && it.index == index && it.offset >= layout.viewportStartOffset &&
                    it.offset + it.size <= layout.viewportEndOffset
            }
        if (!visible) lazyListState.animateScrollToItem(index)
        tvScrollTarget = null
    }
    val currentListIndex =
        remember(state.tracks, state.suggestedTracks, state.currentEntryKey, queueHeadingCount) {
            state.tracks
                .indexOfFirst { it.entryKey == state.currentEntryKey }
                .takeIf { it >= 0 }
                ?.plus(queueHeadingCount)
                ?: state.suggestedTracks
                    .indexOfFirst { it.entryKey == state.currentEntryKey }
                    .takeIf { it >= 0 }
                    ?.let { state.tracks.size + queueHeadingCount + 2 + it }
                ?: -1
        }

    LaunchedEffect(state.currentEntryKey) {
        lazyListState.scrollToItem(0)
        hasScrolledToCurrent = true
    }

    val handlesBack = handleDismissalBack || hasSelection || state.toolbarExpanded || (isTv && (tvMovement.enabled || tvSelecting))
    NavigationBackHandler(enabled = backHandlerEnabled && !tvMenuOpen && handlesBack) {
        if (isTv && tvMovement.grabbedEntryKey != null) {
            tvMovement = tvMovement.place()
        } else if (isTv && tvMovement.enabled) {
            tvMovement = TvQueueMovement()
        } else if (isTv && tvSelecting) {
            tvSelecting = false
            onEvent(QueueEvent.ClearSelection)
        } else if (hasSelection) {
            onEvent(QueueEvent.ClearSelection)
        } else if (state.toolbarExpanded) {
            onEvent(QueueEvent.CollapseToolbar)
        } else {
            onDismiss()
        }
    }

    Box(modifier = modifier.fillMaxSize().background(Color(0xFF181818))) {
        Scaffold(
            containerColor = Color(0xFF181818),
            snackbarHost = {
                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier.padding(bottom = navigationBarBottomPadding + 84.dp),
                )
            },
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            modifier = Modifier.fillMaxSize(),
        ) { padding ->
            Column(
                modifier =
                    Modifier
                        .padding(padding)
                        .fillMaxSize(),
            ) {
                PlaylistHeader(
                    playlist = state.playlist,
                    shape = RoundedCornerShape(0.dp),
                    isQueueLoading = state.isQueueLoading,
                    selectedCount = state.selectedEntryKeys.size,
                    allSelected =
                        state.tracks.map { it.entryKey }.filter { it >= 0 }.let { keys ->
                            keys.isNotEmpty() && state.selectedEntryKeys.containsAll(keys)
                        },
                    onClearSelection = {
                        tvSelecting = false
                        onEvent(QueueEvent.ClearSelection)
                    },
                    onSelectAll = { onEvent(QueueEvent.SelectAll) },
                    isUnlocked = true,
                    onUnlockedChange = {},
                    actions = {},
                )

                if (isTv && (tvMovement.enabled || tvSelecting)) {
                    Text(
                        stringResource(if (tvMovement.enabled) Res.string.queue_move_hint else Res.string.queue_select_hint),
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                val reorderableState =
                    rememberReorderableLazyListState(lazyListState) { from, to ->
                        val fromTrack = allTracks.firstOrNull { it.uniqueKey == from.key }
                        val toTrack = state.tracks.firstOrNull { it.uniqueKey == to.key }
                        if (fromTrack != null && toTrack != null) {
                            // Anchor index 0 cleanly when moving around the top so songs never disappear above the viewport.
                            if (to.index == 0 || from.index == 0) {
                                lazyListState.requestScrollToItem(0, 0)
                            } else {
                                lazyListState.requestScrollToItem(
                                    lazyListState.firstVisibleItemIndex.coerceAtLeast(0),
                                    lazyListState.firstVisibleItemScrollOffset,
                                )
                            }
                            hapticManager.perform(HapticEvent.DRAG_SNAP)
                            onEvent(QueueEvent.ReorderTrack(fromTrack.entryKey, toTrack.entryKey))
                        }
                    }

                val isDragging = reorderableState.isAnyItemDragging
                DisposableEffect(Unit) {
                    onDispose { onReorderingChanged(false) }
                }
                LaunchedEffect(isDragging) {
                    onReorderingChanged(isDragging)
                    if (!isDragging) {
                        onEvent(QueueEvent.CommitReorder)
                    }
                }

                val onMoveTrack: (Int, Int) -> Unit = { from, to ->
                    if (isTv) {
                        tvScrollTarget = TvReorderScrollTarget(state.tracks[from].uniqueKey, from)
                    } else {
                        val firstIndex = lazyListState.firstVisibleItemIndex
                        val firstOffset = lazyListState.firstVisibleItemScrollOffset
                        lazyListState.requestScrollToItem(firstIndex, firstOffset)
                    }
                    onEvent(QueueEvent.ReorderTrack(state.tracks[from].entryKey, state.tracks[to].entryKey))
                    onEvent(QueueEvent.CommitReorder)
                }

                Box(
                    modifier =
                        Modifier
                            .padding(horizontal = queueHorizontalInset)
                            .weight(1f)
                            .fillMaxWidth()
                            .clipToBounds(),
                ) {
                    val baseListModifier =
                        // Scrolling to a focused row reaches the sheet as a drag, so on TV moving down could close the queue.
                        if (nestedScrollConnection != null && !isTv && !isDragging) {
                            Modifier.fillMaxSize().nestedScroll(nestedScrollConnection)
                        } else {
                            Modifier.fillMaxSize()
                        }
                    val listModifier = baseListModifier

                    DragScrollableColumn(
                        state = lazyListState,
                        modifier =
                            listModifier
                                .focusRequester(queueFocusRequester)
                                .focusRestorer()
                                .onPreviewKeyEvent { event ->
                                    if (isTv && tvMovement.grabbedEntryKey == null && event.key == Key.DirectionRight) {
                                        if (event.type == KeyEventType.KeyDown) {
                                            tvMenuEntryKey = focusedEntryKey
                                            tvMenuOpen = true
                                        }
                                        true
                                    } else {
                                        false
                                    }
                                }.focusGroup(),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                        contentPadding =
                            PaddingValues(
                                bottom = 12.dp,
                            ),
                    ) {
                        itemsIndexed(
                            items = state.tracks,
                            key = { _, item -> item.uniqueKey },
                            contentType = { _, _ -> "track" },
                        ) { index, track ->
                            val queueIndex = track.queueIndex
                            val isSelected = track.entryKey in state.selectedEntryKeys
                            val isActive = track.entryKey == state.currentEntryKey
                            val rowFocusRequester = remember(track.entryKey) { FocusRequester() }
                            val grabbed = isTv && tvMovement.grabbedEntryKey == track.entryKey
                            LaunchedEffect(grabbed, index, restoreFocusKey, tvMenuOpen) {
                                if (isTv && !tvMenuOpen && (grabbed || restoreFocusKey == track.entryKey)) {
                                    rowFocusRequester.requestFocus()
                                    restoreFocusKey = null
                                }
                            }

                            ReorderableItem(
                                state = reorderableState,
                                key = track.uniqueKey,
                                // A no-op drop inside the selection leaves the drag library waiting for a move.
                                enabled = track.isReorderTarget(draggingEntryKey, state.selectedEntryKeys),
                            ) {
                                val dragModifier =
                                    if (canControlPlayback && track.canRemove && !isActive) {
                                        Modifier
                                            .draggableHandle(
                                                enabled = reorderEnabled,
                                                onDragStarted = {
                                                    draggingEntryKey = track.entryKey
                                                    hapticManager.perform(HapticEvent.DRAG_START)
                                                },
                                                onDragStopped = { draggingEntryKey = null },
                                            )
                                    } else {
                                        Modifier
                                    }
                                val canSwipeRemove = track.canRemove && !hasSelection && canControlPlayback && !isDragging
                                QueueTrackSwipeToDismissBox(
                                    trackKey = track.uniqueKey,
                                    enableStartToEnd = false,
                                    enableEndToStart = canSwipeRemove,
                                    onDismiss = {
                                        if (canControlPlayback) {
                                            onEvent(QueueEvent.RemoveTrack(track.entryKey))
                                        }
                                    },
                                ) {
                                    TrackItem(
                                        track = track,
                                        isActive = isActive,
                                        isPlaying = isActive && state.isPlaying,
                                        currentDuration = state.currentDuration.takeIf { isActive },
                                        trackIndex = queueIndex,
                                        isSelected = isSelected,
                                        showSelectionCheckbox = hasSelection,
                                        isReorderable = !isActive && track.canRemove,
                                        showReorderHandleSpace = false,
                                        isMoving = grabbed,
                                        movementMode = isTv && tvMovement.enabled,
                                        modifier =
                                            Modifier
                                                .focusRequester(rowFocusRequester)
                                                .onFocusChanged { if (it.isFocused) focusedEntryKey = track.entryKey }
                                                .onPreviewKeyEvent { event ->
                                                    if (!grabbed ||
                                                        event.key !in
                                                        listOf(
                                                            Key.DirectionUp,
                                                            Key.DirectionDown,
                                                            Key.DirectionLeft,
                                                            Key.DirectionRight,
                                                        )
                                                    ) {
                                                        return@onPreviewKeyEvent false
                                                    }
                                                    if (event.type == KeyEventType.KeyDown && reorderEnabled) {
                                                        val direction =
                                                            when (event.key) {
                                                                Key.DirectionUp -> -1
                                                                Key.DirectionDown -> 1
                                                                else -> 0
                                                            }
                                                        tvMovement.target(tvEntryKeys, direction)?.let { target ->
                                                            tvScrollTarget = TvReorderScrollTarget(track.uniqueKey, index)
                                                            onEvent(QueueEvent.ReorderTrack(track.entryKey, target))
                                                            onEvent(QueueEvent.CommitReorder)
                                                        }
                                                    }
                                                    true
                                                },
                                        onMoveUp =
                                            if (reorderEnabled && index > 0) {
                                                { onMoveTrack(index, index - 1) }
                                            } else {
                                                null
                                            },
                                        onMoveDown =
                                            if (reorderEnabled && index < state.tracks.lastIndex) {
                                                { onMoveTrack(index, index + 1) }
                                            } else {
                                                null
                                            },
                                        onMoveToTop =
                                            if (reorderEnabled && index > 0) {
                                                { onMoveTrack(index, 0) }
                                            } else {
                                                null
                                            },
                                        onMoveToBottom =
                                            if (reorderEnabled && index < state.tracks.lastIndex) {
                                                { onMoveTrack(index, state.tracks.lastIndex) }
                                            } else {
                                                null
                                            },
                                        onEvent = trackEvent,
                                        onClick = {
                                            if (hasSelection) {
                                                onEvent(
                                                    if (isSelected) {
                                                        QueueEvent.DeselectTrack(track.entryKey)
                                                    } else {
                                                        QueueEvent.SelectTrack(track.entryKey)
                                                    },
                                                )
                                            } else {
                                                onEvent(
                                                    if (isActive) {
                                                        QueueEvent.TogglePlayPause
                                                    } else {
                                                        QueueEvent.PlayTrack(track.entryKey)
                                                    },
                                                )
                                            }
                                        },
                                        dragHandleModifier = dragModifier,
                                    )
                                }
                            }
                        }

                        if (state.suggestedTracks.isNotEmpty()) {
                            item(key = "suggested-gap", contentType = "spacer") {
                                Spacer(modifier = Modifier.height(3.dp))
                            }
                            item(key = "suggested-heading", contentType = "heading") {
                                QueueSectionHeading(stringResource(Res.string.suggested_tracks))
                            }
                            items(
                                items = state.suggestedTracks,
                                key = { item -> item.uniqueKey },
                                contentType = { "suggested-track" },
                            ) { track ->
                                val isActive = track.entryKey == state.currentEntryKey
                                Box {
                                    val canSwipeRemove = track.canRemove && !hasSelection && canControlPlayback
                                    QueueTrackSwipeToDismissBox(
                                        trackKey = track.uniqueKey,
                                        enableStartToEnd = isUnlocked && canSwipeRemove,
                                        enableEndToStart = (isUnlocked || swipeToRemoveWhenLocked) && canSwipeRemove,
                                        onDismiss = {
                                            if (canControlPlayback) {
                                                onEvent(QueueEvent.RemoveTrack(track.entryKey))
                                            }
                                        },
                                    ) {
                                        TrackItem(
                                            track = track,
                                            isActive = isActive,
                                            isPlaying = isActive && state.isPlaying,
                                            currentDuration = state.currentDuration.takeIf { isActive },
                                            trackIndex = track.queueIndex,
                                            isSelected = false,
                                            isReorderable = false,
                                            showReorderHandleSpace = showReorderHandleSpace,
                                            onEvent = trackEvent,
                                            modifier = Modifier.onFocusChanged { if (it.isFocused) focusedEntryKey = track.entryKey },
                                            onClick = {
                                                onEvent(
                                                    if (isActive) {
                                                        QueueEvent.TogglePlayPause
                                                    } else {
                                                        QueueEvent.PlayTrack(track.entryKey)
                                                    },
                                                )
                                            },
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                if (!isTv && (hasSelection || canControlPlayback)) {
                    QueueBottomToolbar(
                        isShuffleOn = state.isShuffleOn,
                        repeatMode = state.repeatMode,
                        collapseIcon =
                            if (isDesktopPanel) {
                                MetrolistIcons.AutoMirrored.Filled.KeyboardArrowRight
                            } else {
                                MetrolistIcons.Rounded.KeyboardArrowDown
                            },
                        selectionActions = queueSelectionActions.takeIf { hasSelection },
                        onEvent = onEvent,
                        modifier = Modifier.fillMaxWidth().focusGroup(),
                    )
                }
            }
        }

        if (isTv && tvMenuOpen) {
            val menuTrack = allTracks.firstOrNull { it.entryKey == tvMenuEntryKey }
            TvQueueMenu(
                state = state,
                track = menuTrack,
                selecting = tvSelecting,
                canControlPlayback = canControlPlayback,
                canMove = canControlPlayback && reorderEnabled && menuTrack?.entryKey in tvEntryKeys,
                onMove = {
                    menuTrack?.let { tvMovement = tvMovement.grab(it.entryKey) }
                    tvSelecting = false
                    onEvent(QueueEvent.ClearSelection)
                    dismissTvMenu()
                },
                onMultiSelect = {
                    tvMovement = TvQueueMovement()
                    tvSelecting = true
                    menuTrack?.let { onEvent(QueueEvent.SelectTrack(it.entryKey)) }
                    dismissTvMenu()
                },
                onFinish = {
                    tvSelecting = false
                    onEvent(QueueEvent.ClearSelection)
                    dismissTvMenu()
                },
                onEvent = onEvent,
                onDismiss = dismissTvMenu,
            )
        }
    }
}

@Composable
private fun QueueSectionHeading(text: String) {
    Text(
        text = text,
        style =
            MaterialTheme.typography.titleLarge.copy(
                fontSize = 22.sp,
                fontWeight = FontWeight.Medium,
                lineHeight = 28.sp,
                letterSpacing = 0.sp,
            ),
        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun QueueSheetDragHandle(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.padding(top = 10.dp, bottom = 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier =
                Modifier
                    .size(width = 36.dp, height = 4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(Color(0xFF535353)),
        )
    }
}

@Composable
private fun QueueBottomToolbar(
    isShuffleOn: Boolean,
    repeatMode: Int,
    collapseIcon: ImageVector,
    selectionActions: List<PlayerMenuAction>? = null,
    onEvent: (QueueEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val sleepTimerState by LocalPlayerSession.current?.sleepTimerState?.collectWhilePlayerActive()
        ?: remember { mutableStateOf(SleepTimerState()) }
    val hapticManager = rememberMetrolistHaptics()
    Box(
        modifier =
            modifier
                .fillMaxWidth()
                .background(Color(0xFF181818))
                .navigationBarsPadding()
                .padding(horizontal = 12.dp, vertical = 10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (selectionActions != null) {
                selectionActions.take(3).forEach { action ->
                    Surface(
                        onClick = {
                            hapticManager.perform(HapticEvent.PRESS)
                            action.onClick()
                        },
                        enabled = action.enabled,
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0xFF282828),
                        modifier = Modifier.weight(1f).height(54.dp),
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                        ) {
                            Icon(action.icon, contentDescription = action.title, tint = Color.White, modifier = Modifier.size(20.dp))
                        }
                    }
                }
            } else {
                Surface(
                    onClick = {
                        hapticManager.perform(HapticEvent.PRESS)
                        onEvent(QueueEvent.ToggleShuffle)
                    },
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFF282828),
                    modifier = Modifier.weight(1f).height(54.dp),
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(3.dp, Alignment.CenterVertically),
                    ) {
                        val tint = if (isShuffleOn) Color(0xFF1DB954) else Color.White
                        Icon(
                            imageVector = MetrolistIcons.Rounded.Shuffle,
                            contentDescription = stringResource(Res.string.shuffle),
                            tint = tint,
                            modifier = Modifier.size(20.dp),
                        )
                        Text(
                            text = "Shuffle",
                            color = tint,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                        )
                    }
                }
                Surface(
                    onClick = {
                        hapticManager.perform(HapticEvent.PRESS)
                        onEvent(QueueEvent.CycleRepeat)
                    },
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFF282828),
                    modifier = Modifier.weight(1f).height(54.dp),
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(3.dp, Alignment.CenterVertically),
                    ) {
                        val tint = if (repeatMode == 0) Color.White else Color(0xFF1DB954)
                        Icon(
                            imageVector = if (repeatMode == 1) MetrolistIcons.Rounded.RepeatOne else MetrolistIcons.Rounded.Repeat,
                            contentDescription =
                                stringResource(
                                    when (repeatMode) {
                                        1 -> Res.string.repeat_mode_one
                                        2 -> Res.string.repeat_mode_all
                                        else -> Res.string.repeat_mode_off
                                    },
                                ),
                            tint = tint,
                            modifier = Modifier.size(20.dp),
                        )
                        Text(
                            text = "Repeat",
                            color = tint,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                        )
                    }
                }
                Surface(
                    onClick = {
                        hapticManager.perform(HapticEvent.PRESS)
                        onEvent(QueueEvent.ToggleSleepTimer)
                    },
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFF282828),
                    modifier = Modifier.weight(1f).height(54.dp),
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(3.dp, Alignment.CenterVertically),
                    ) {
                        val tint = if (sleepTimerState.isActive) Color(0xFF1DB954) else Color.White
                        Icon(
                            imageVector = MetrolistIcons.Outlined.Bedtime,
                            contentDescription = sleepTimerContentDescription(sleepTimerState),
                            tint = tint,
                            modifier = Modifier.size(20.dp),
                        )
                        Text(
                            text = "Timer",
                            color = tint,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PlaylistHeader(
    playlist: PlaylistInfo?,
    shape: Shape,
    isQueueLoading: Boolean,
    selectedCount: Int,
    allSelected: Boolean,
    onClearSelection: () -> Unit,
    onSelectAll: () -> Unit,
    isUnlocked: Boolean,
    onUnlockedChange: (Boolean) -> Unit,
    actions: @Composable RowScope.() -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier =
            modifier
                .fillMaxWidth()
                .background(Color(0xFF181818))
                .padding(horizontal = 16.dp, vertical = 10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text =
                        if (selectedCount > 0) {
                            pluralStringResource(Res.plurals.n_selected, selectedCount, selectedCount)
                        } else {
                            "Queue"
                        },
                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (selectedCount == 0) {
                    val sourceName = playlist?.name?.takeIf { it.isNotBlank() }
                    if (sourceName != null) {
                        Text(
                            text = "Playing $sourceName",
                            color = Color(0xFFB3B3B3),
                            fontSize = 13.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            if (selectedCount > 0) {
                val selectAllLabel = stringResource(if (allSelected) Res.string.deselect_all else Res.string.select_all)
                Checkbox(
                    modifier =
                        Modifier.semantics(mergeDescendants = true) {
                            contentDescription = selectAllLabel
                        },
                    checked = allSelected,
                    onCheckedChange = { checked -> if (checked) onSelectAll() else onClearSelection() },
                )
                IconButton(
                    onClick = onClearSelection,
                    modifier = Modifier.size(40.dp),
                ) {
                    Icon(
                        imageVector = MetrolistIcons.Filled.Close,
                        contentDescription = stringResource(Res.string.clear_selection),
                        tint = Color.White,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun QueueTrackSwipeToDismissBox(
    trackKey: String,
    enableStartToEnd: Boolean,
    enableEndToStart: Boolean,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit,
) {
    val hapticManager = rememberMetrolistHaptics()
    val positionalThreshold = SwipeToDismissBoxDefaults.positionalThreshold
    val dismissState =
        remember(trackKey) {
            SwipeToDismissBoxState(
                initialValue = SwipeToDismissBoxValue.Settled,
                positionalThreshold = positionalThreshold,
            )
        }

    val isThresholdReached = dismissState.targetValue != SwipeToDismissBoxValue.Settled
    LaunchedEffect(isThresholdReached) {
        if (isThresholdReached) {
            hapticManager.perform(HapticEvent.DRAG_SNAP)
        }
    }

    val backgroundColor by animateColorAsState(
        targetValue =
            if (isThresholdReached) {
                MaterialTheme.colorScheme.errorContainer
            } else {
                MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.5f)
            },
        animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
        label = "swipeBackgroundColor",
    )
    val iconColor by animateColorAsState(
        targetValue =
            if (isThresholdReached) {
                MaterialTheme.colorScheme.onErrorContainer
            } else {
                MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.7f)
            },
        animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
        label = "swipeIconColor",
    )
    val iconScale by animateFloatAsState(
        targetValue = if (isThresholdReached) 1.2f else 0.9f,
        animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec(),
        label = "swipeIconScale",
    )

    SwipeToDismissBox(
        state = dismissState,
        modifier = modifier.clip(queueItemShape),
        backgroundContent = {
            val direction = dismissState.dismissDirection
            val alignment =
                when (direction) {
                    SwipeToDismissBoxValue.StartToEnd -> Alignment.CenterStart
                    SwipeToDismissBoxValue.EndToStart -> Alignment.CenterEnd
                    SwipeToDismissBoxValue.Settled -> Alignment.Center
                }
            Box(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .background(if (direction == SwipeToDismissBoxValue.Settled) Color.Transparent else backgroundColor)
                        .padding(horizontal = 20.dp),
                contentAlignment = alignment,
            ) {
                if (direction != SwipeToDismissBoxValue.Settled) {
                    Icon(
                        imageVector = MetrolistIcons.Outlined.Delete,
                        contentDescription = stringResource(Res.string.delete),
                        tint = iconColor,
                        modifier =
                            Modifier.graphicsLayer {
                                scaleX = iconScale
                                scaleY = iconScale
                            },
                    )
                }
            }
        },
        enableDismissFromStartToEnd = enableStartToEnd,
        enableDismissFromEndToStart = enableEndToStart,
        gesturesEnabled = enableStartToEnd || enableEndToStart,
        onDismiss = { _ ->
            onDismiss()
        },
        content = content,
    )
}

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun TrackItem(
    track: QueueTrack,
    isActive: Boolean,
    isPlaying: Boolean,
    currentDuration: Long?,
    trackIndex: Int,
    isSelected: Boolean,
    isReorderable: Boolean,
    showReorderHandleSpace: Boolean,
    onEvent: (QueueEvent) -> Unit,
    onClick: () -> Unit,
    showSelectionCheckbox: Boolean = false,
    isMoving: Boolean = false,
    movementMode: Boolean = false,
    modifier: Modifier = Modifier,
    dragHandleModifier: Modifier = Modifier,
    onMoveUp: (() -> Unit)? = null,
    onMoveDown: (() -> Unit)? = null,
    onMoveToTop: (() -> Unit)? = null,
    onMoveToBottom: (() -> Unit)? = null,
) {
    val hapticManager = rememberMetrolistHaptics()
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val isHovered by interactionSource.collectIsHoveredAsState()
    val highlightProgress =
        animateFloatAsState(
            targetValue = if (isActive) 1f else 0f,
            animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec(),
            label = "queueCurrentShape",
        ).value.coerceIn(0f, 1f)
    val shape =
        remember(highlightProgress) {
            RoundedCornerShape(
                object : CornerSize {
                    override fun toPx(
                        shapeSize: Size,
                        density: Density,
                    ): Float =
                        lerp(
                            queueItemShape.topStart.toPx(shapeSize, density),
                            CircleShape.topStart.toPx(shapeSize, density),
                            highlightProgress,
                        )
                },
            )
        }
    val artworkShape = animatedCurrentSongArtworkShape(isActive, RoundedCornerShape(6.dp))
    val motionScale = rememberCoroutineScope().coroutineContext[MotionDurationScale]?.scaleFactor ?: 1f
    val motionEnabled = isActive && motionScale > 0f && !rememberReducedMotion()
    val artworkRotation = rememberArtworkShapeRotation(spinning = isPlaying, motionEnabled = motionEnabled)
    val contextMenu = rememberCursorContextMenuState()
    LaunchedEffect(contextMenu.expanded) {
        if (contextMenu.expanded) {
            onEvent(QueueEvent.OpenTrackMenu(track.entryKey, contextMenu.offset))
            contextMenu.dismiss()
        }
    }

    val trackActionDescription =
        stringResource(
            when {
                (showSelectionCheckbox && isSelected) || isMoving -> Res.string.deselect_track_by_artist
                showSelectionCheckbox || movementMode -> Res.string.select_track_by_artist
                isPlaying -> Res.string.pause_track_by_artist
                else -> Res.string.play_track_by_artist
            },
            track.title,
            track.artist,
        )
    val colors =
        animateCurrentSongColors(
            isCurrent = isActive,
            container =
                if (isSelected || isMoving) {
                    Color(0xFF282828)
                } else {
                    Color.Transparent
                },
            content = Color.White,
            subtitle = Color(0xFFB3B3B3),
        )
    val backgroundColor = colors.container
    val contentColor = colors.content
    val secondaryContentColor = Color(0xFFB3B3B3)

    Surface(
        color = backgroundColor,
        contentColor = contentColor,
        shape = RoundedCornerShape(4.dp),
        modifier =
            modifier
                .fillMaxWidth()
                .heightIn(min = 60.dp)
                .tvFocusHighlight(RoundedCornerShape(4.dp), outlined = true)
                .currentSongSemantics(isActive, isPlaying)
                .cursorContextMenu(contextMenu)
                .tvRowActions()
                .combinedClickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = onClick,
                    onLongClickLabel = stringResource(Res.string.more_options),
                    onLongClick = { onEvent(QueueEvent.SelectTrack(track.entryKey)) },
                ).semantics {
                    contentDescription = trackActionDescription
                    selected = isSelected || isMoving
                },
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier =
                    Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color(0xFF282828)),
                contentAlignment = Alignment.Center,
            ) {
                if (track.thumbnailUrl != null) {
                    AsyncImage(
                        url = track.thumbnailUrl,
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop,
                    )
                } else {
                    Icon(
                        imageVector = MetrolistIcons.Rounded.MusicNote,
                        contentDescription = null,
                        tint = Color(0xFFB3B3B3),
                        modifier = Modifier.size(22.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    if (isActive) {
                        PlayingBarsIndicator(isPlaying = isPlaying)
                    }
                    Text(
                        text = track.title,
                        color = if (isActive) Color(0xFF1DB954) else Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                }
                Text(
                    text = track.artist,
                    color = secondaryContentColor,
                    fontSize = 13.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            if (showSelectionCheckbox || isSelected) {
                Box(
                    modifier = Modifier.size(40.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Checkbox(checked = isSelected, onCheckedChange = null)
                }
            } else if (isActive) {
                Box(
                    modifier =
                        Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color.White)
                            .clickable { onEvent(QueueEvent.TogglePlayPause) },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = if (isPlaying) MetrolistIcons.Filled.Pause else MetrolistIcons.Filled.PlayArrow,
                        contentDescription = null,
                        tint = Color.Black,
                        modifier = Modifier.size(22.dp),
                    )
                }
            } else if (isReorderable) {
                Box(
                    modifier = Modifier.size(48.dp).then(dragHandleModifier),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = MetrolistIcons.Filled.Menu,
                        contentDescription = null,
                        tint = Color(0xFFB3B3B3),
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun MetadataIcons(
    track: QueueTrack,
    aiLabeled: Boolean,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(1.3.dp),
    ) {
        if (aiLabeled) AiBadge()
        if (track.isLiked) {
            Icon(
                imageVector = SongStatusIcons.Liked,
                contentDescription = stringResource(Res.string.liked),
                tint = Color.Unspecified,
                modifier = Modifier.size(13.dp),
            )
        }
        if (track.isExplicit) {
            ExplicitTag(size = 13.dp)
        }
        if (track.isSaved) {
            Icon(
                imageVector = SongStatusIcons.Saved,
                contentDescription = stringResource(Res.string.saved_to_library),
                tint = Color.Unspecified,
                modifier = Modifier.size(13.dp),
            )
        }
        if (track.isDownloaded) {
            Icon(
                imageVector = SongStatusIcons.Downloaded,
                contentDescription = stringResource(Res.string.filter_downloaded),
                tint = Color.Unspecified,
                modifier = Modifier.size(13.dp),
            )
        }
    }
}

@Composable
private fun ExplicitTag(
    modifier: Modifier = Modifier,
    size: Dp = 10.dp,
) {
    Icon(
        imageVector = SongStatusIcons.Explicit,
        contentDescription = stringResource(Res.string.explicit),
        tint = Color.Unspecified,
        modifier = modifier.size(size),
    )
}

@Stable
class QueueSession internal constructor(
    val listState: LazyListState,
) {
    internal var selectedEntryKeys by mutableStateOf(setOf<Long>())
    internal var reorderableTracks by mutableStateOf(listOf<QueueTrack>())
    internal var trackMenuEntryKey by mutableStateOf<Long?>(null)
    internal var pendingReorder by mutableStateOf<List<Long>?>(null)
    internal var awaitingReorder by mutableStateOf(false)
    internal var pendingRemovals by mutableStateOf(emptyList<QueueRemoval>())
}

@Composable
fun rememberQueueSession(viewModel: PlayerViewModel): QueueSession {
    val listState = rememberLazyListState()
    val session = remember(viewModel) { QueueSession(listState) }
    DisposableEffect(viewModel, session) {
        onDispose { viewModel.discardQueueUndo(session.pendingRemovals) }
    }
    return session
}

@Composable
fun QueueScreen(
    onClose: () -> Unit,
    onShowSleepTimer: () -> Unit = {},
    onNavigateToAlbum: (String) -> Unit = {},
    onNavigateToArtist: (String) -> Unit = {},
    onNavigateToListenTogether: () -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: PlayerViewModel,
    session: QueueSession = rememberQueueSession(viewModel),
    nestedScrollConnection: NestedScrollConnection? = null,
    onReorderingChanged: (Boolean) -> Unit = {},
    backHandlerEnabled: Boolean = true,
    handleDismissalBack: Boolean = true,
) {
    val uiState by viewModel.uiState.collectAsState()
    var selectedEntryKeys by session::selectedEntryKeys
    var reorderableTracks by session::reorderableTracks
    var trackMenuEntryKey by session::trackMenuEntryKey
    var pendingReorder by session::pendingReorder
    var awaitingReorder by session::awaitingReorder
    var pendingRemovals by session::pendingRemovals
    val platform = LocalPlayerPlatform.current
    val isListenTogetherGuest = platform.isListenTogetherGuest()
    val canControlPlayback = !isListenTogetherGuest
    val downloadedSongIds = platform.downloadedSongIds()
    val downloadSongs = platform.rememberSongDownloader()
    val addToPlaylist = platform.rememberPlaylistAdder()
    val queueTitleFallback = stringResource(Res.string.queue)
    val snackbarHostState = remember { SnackbarHostState() }
    val currentEntryKey = uiState.queueEntryKeys.getOrNull(uiState.currentQueueIndex)

    val tracks =
        remember(
            uiState.queueItems,
            uiState.queueEntryKeys,
            downloadedSongIds,
        ) {
            prepareQueueTracks(uiState.queueItems, uiState.queueEntryKeys, downloadedSongIds)
        }

    LaunchedEffect(uiState.queueEntryKeys, tracks) {
        selectedEntryKeys =
            selectedEntryKeys.intersect(tracks.filter { !it.isSuggested && it.canRemove }.mapTo(mutableSetOf(), QueueTrack::entryKey))
        trackMenuEntryKey = trackMenuEntryKey?.takeIf { it in uiState.queueEntryKeys }
        reorderableTracks = reconcileReorderedTracks(reorderableTracks, tracks, pendingReorder != null)
        if (pendingReorder != null && reorderableTracks.map(QueueTrack::uniqueKey) == tracks.map(QueueTrack::uniqueKey)) {
            pendingReorder = null
            awaitingReorder = false
        }
    }

    val latestTracks by rememberUpdatedState(tracks)
    LaunchedEffect(awaitingReorder) {
        if (awaitingReorder) {
            // shortcut: Remote moves have no acknowledgement; roll back after 3 seconds without a matching queue.
            delay(3_000)
            reorderableTracks = latestTracks
            pendingReorder = null
            awaitingReorder = false
        }
    }

    val removals = pendingRemovals
    if (removals.isNotEmpty()) {
        val count = removals.sumOf { it.items.size }
        LaunchedEffect(removals) {
            val result =
                snackbarHostState.showSnackbar(
                    message = getPluralString(Res.plurals.removed_from_queue, count, count),
                    actionLabel = getString(Res.string.undo),
                    duration = SnackbarDuration.Short,
                )
            if (result == SnackbarResult.ActionPerformed) {
                viewModel.restoreQueueItems(removals)
            } else {
                viewModel.discardQueueUndo(removals)
            }
            pendingRemovals = pendingRemovals.drop(removals.size)
        }
    }

    fun downloadQueueSongs(entryKeys: Set<Long>) {
        downloadSongs(viewModel.getQueueSongs(entryKeys))
    }

    fun showRemovalUndo(removed: QueueRemoval?) {
        if (removed != null) pendingRemovals = viewModel.pendingQueueRemovals()
    }

    fun removeQueueSongs(entryKeys: Set<Long>) {
        val removed = viewModel.removeQueueEntries(entryKeys)
        selectedEntryKeys = emptySet()
        showRemovalUndo(removed)
    }

    val totalDuration =
        remember(uiState.queueItems, uiState.queueEntryKeys, uiState.currentQueueIndex, uiState.duration) {
            queueTotalDuration(uiState.queueItems, uiState.queueEntryKeys, uiState.currentQueueIndex, uiState.duration)
        }
    val (queuedTracks, suggestedTracks) =
        remember(reorderableTracks, tracks) {
            reorderableTracks.ifEmpty { tracks }.partition { !it.isSuggested }
        }

    val state =
        remember(
            uiState.currentSong,
            currentEntryKey,
            uiState.isPlaying,
            uiState.duration,
            uiState.queueTitle,
            uiState.queueChips,
            uiState.queueItems.size,
            uiState.isShuffleOn,
            uiState.repeatMode,
            uiState.isQueueLoading,
            selectedEntryKeys,
            tracks,
            totalDuration,
            reorderableTracks,
            canControlPlayback,
            queueTitleFallback,
        ) {
            QueueScreenState(
                playlist =
                    PlaylistInfo(
                        name =
                            uiState.queueTitle?.takeIf { it.isNotBlank() }
                                ?: uiState.currentSong?.title?.takeIf { it.isNotBlank() }
                                ?: queueTitleFallback,
                        trackCount = uiState.queueEntryKeys.count { it >= 0 },
                        totalDuration = formatQueueDuration(totalDuration),
                    ),
                chips = uiState.queueChips,
                tracks = queuedTracks,
                suggestedTracks = suggestedTracks,
                isShuffleOn = uiState.isShuffleOn,
                repeatMode = uiState.repeatMode,
                toolbarExpanded = false,
                isQueueLoading = uiState.isQueueLoading,
                selectedEntryKeys = selectedEntryKeys,
                canControlPlayback = canControlPlayback,
                currentEntryKey = currentEntryKey,
                isPlaying = uiState.isPlaying,
                currentDuration = uiState.duration,
            )
        }

    QueueScreen(
        queueState = state,
        session = session,
        isListenTogetherGuest = isListenTogetherGuest,
        onEvent = { event ->
            if (!canControlPlayback &&
                (
                    event is QueueEvent.PlayTrack || event is QueueEvent.SelectChip || event is QueueEvent.ReorderTrack ||
                        event is QueueEvent.RemoveTrack ||
                        event == QueueEvent.CommitReorder ||
                        event == QueueEvent.DeleteSelected ||
                        event == QueueEvent.ToggleShuffle ||
                        event == QueueEvent.CycleRepeat ||
                        event == QueueEvent.TogglePlayPause ||
                        event == QueueEvent.Previous ||
                        event == QueueEvent.Next
                )
            ) {
                return@QueueScreen
            }
            when (event) {
                is QueueEvent.PlayTrack -> {
                    if (pendingReorder == null) viewModel.playQueueEntry(event.entryKey)
                }

                is QueueEvent.OpenTrackMenu -> {
                    trackMenuEntryKey = event.entryKey
                }

                is QueueEvent.AddTrackToPlaylist -> {
                    addToPlaylist(viewModel.getQueueSongs(setOf(event.entryKey)))
                }

                is QueueEvent.DownloadTrack -> {
                    downloadQueueSongs(setOf(event.entryKey))
                }

                is QueueEvent.ToggleTrackLike -> {
                    viewModel.toggleLikeQueueEntry(event.entryKey)
                }

                is QueueEvent.SelectChip -> {
                    viewModel.selectQueueChip(event.id)
                }

                is QueueEvent.SelectTrack -> {
                    selectedEntryKeys = selectedEntryKeys + event.entryKey
                }

                is QueueEvent.DeselectTrack -> {
                    selectedEntryKeys = selectedEntryKeys - event.entryKey
                }

                is QueueEvent.ReorderTrack -> {
                    if (awaitingReorder || event.fromEntryKey < 0 || event.toEntryKey < 0) return@QueueScreen
                    val from = reorderableTracks.indexOfFirst { it.entryKey == event.fromEntryKey }
                    val to = reorderableTracks.indexOfFirst { it.entryKey == event.toEntryKey }
                    if (from in reorderableTracks.indices && to in reorderableTracks.indices) {
                        val selected =
                            reorderableTracks.indices.filterTo(mutableSetOf()) {
                                reorderableTracks[it].entryKey in
                                    selectedEntryKeys
                            }
                        reorderableTracks =
                            reorderableTracks
                                .moveSelection(from, to, selected)
                                .mapIndexed { index, track -> track.copy(queueIndex = index) }
                        pendingReorder =
                            reorderableTracks
                                .map(QueueTrack::entryKey)
                                .takeUnless { it == tracks.map(QueueTrack::entryKey) }
                    }
                }

                QueueEvent.CommitReorder -> {
                    pendingReorder?.let { entryKeys ->
                        if (viewModel.reorderQueueEntries(entryKeys.filter { it >= 0 })) {
                            awaitingReorder = true
                        } else {
                            reorderableTracks = tracks
                            pendingReorder = null
                        }
                    }
                }

                is QueueEvent.RemoveTrack -> {
                    showRemovalUndo(viewModel.removeQueueEntry(event.entryKey))
                }

                QueueEvent.SelectAll -> {
                    selectedEntryKeys =
                        tracks.filter { !it.isSuggested && it.canRemove }.mapTo(mutableSetOf(), QueueTrack::entryKey)
                }

                QueueEvent.AddSelectedToPlaylist -> {
                    addToPlaylist(viewModel.getQueueSongs(selectedEntryKeys))
                }

                QueueEvent.ClearSelection -> {
                    selectedEntryKeys = emptySet()
                }

                QueueEvent.DeleteSelected -> {
                    removeQueueSongs(selectedEntryKeys)
                }

                QueueEvent.DownloadSelected -> {
                    downloadQueueSongs(selectedEntryKeys)
                    selectedEntryKeys = emptySet()
                }

                QueueEvent.LikeSelected -> {
                    viewModel.likeQueueEntries(selectedEntryKeys)
                    selectedEntryKeys = emptySet()
                }

                QueueEvent.ToggleShuffle -> {
                    viewModel.toggleShuffle()
                }

                QueueEvent.CycleRepeat -> {
                    viewModel.toggleRepeat()
                }

                QueueEvent.ToggleSleepTimer -> {
                    onShowSleepTimer()
                }

                QueueEvent.TogglePlayPause -> {
                    viewModel.togglePlayPause()
                }

                QueueEvent.Previous -> {
                    viewModel.previous()
                }

                QueueEvent.Next -> {
                    viewModel.next()
                }

                QueueEvent.CollapseToolbar -> { }

                QueueEvent.Dismiss -> {
                    onClose()
                }
            }
        },
        onDismiss = onClose,
        modifier = modifier,
        nestedScrollConnection = nestedScrollConnection,
        onReorderingChanged = onReorderingChanged,
        backHandlerEnabled = backHandlerEnabled,
        handleDismissalBack = handleDismissalBack,
        reorderEnabled = !awaitingReorder,
        snackbarHostState = snackbarHostState,
    )

    val menuEntryKey = trackMenuEntryKey
    if (menuEntryKey != null) {
        val track = tracks.firstOrNull { it.entryKey == menuEntryKey }
        val song = viewModel.getQueueSong(menuEntryKey)
        if (track != null && song != null) {
            val appColorScheme = LocalPlayerAppColorScheme.current ?: MaterialTheme.colorScheme
            MaterialTheme(colorScheme = appColorScheme) {
                platform.QueueMenu(
                    song = song.copy(thumbnail = track.thumbnailUrl ?: song.thumbnail),
                    isLiked = track.isLiked,
                    onDismiss = { trackMenuEntryKey = null },
                    onRemoveFromQueue =
                        if (track.canRemove && canControlPlayback) {
                            { showRemovalUndo(viewModel.removeQueueEntry(menuEntryKey)) }
                        } else {
                            null
                        },
                    onPlayNext = {
                        viewModel.playNextQueueEntry(menuEntryKey)
                    },
                    onStartRadio = {
                        viewModel.startRadio(song)
                    },
                    onAddToQueue = {
                        viewModel.addQueueEntry(menuEntryKey)
                    },
                    onLike = {
                        viewModel.toggleLikeQueueEntry(menuEntryKey)
                    },
                    onGoToAlbum = song.album?.id?.let { albumId -> { onNavigateToAlbum(albumId) } },
                    onGoToArtist = onNavigateToArtist,
                    onShare = {
                        viewModel.shareSong(song)
                    },
                    onAltShare = {
                        viewModel.copySongLink(song)
                    },
                    onDownload = {
                        downloadQueueSongs(setOf(menuEntryKey))
                    },
                    onNavigateToListenTogether = {
                        platform.prepareListenTogetherQueueImport(song.title, listOf(song))
                        onNavigateToListenTogether()
                    },
                )
            }
        } else {
            trackMenuEntryKey = null
        }
    }
}
