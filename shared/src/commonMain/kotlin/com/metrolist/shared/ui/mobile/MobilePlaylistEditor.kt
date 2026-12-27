@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.metrolist.shared.ui.mobile

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil3.compose.AsyncImage
import com.metrolist.shared.db.MusicDatabase
import com.metrolist.shared.db.entities.toSongItem
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.cancel
import com.metrolist.shared.generated.resources.choose_from_library
import com.metrolist.shared.generated.resources.delete
import com.metrolist.shared.generated.resources.delete_playlist_question
import com.metrolist.shared.generated.resources.description
import com.metrolist.shared.generated.resources.edit_playlist
import com.metrolist.shared.generated.resources.kanyon_icon
import com.metrolist.shared.generated.resources.playlist_cover_update_failed
import com.metrolist.shared.generated.resources.playlist_update_failed
import com.metrolist.shared.generated.resources.remove_custom_image
import com.metrolist.shared.generated.resources.save
import com.metrolist.shared.model.PlaylistItem
import com.metrolist.shared.model.SongItem
import com.metrolist.shared.model.canEdit
import com.metrolist.shared.playlist.PlaylistPartiallyUpdatedException
import com.metrolist.shared.playlist.moveSongInStoredPlaylist
import com.metrolist.shared.playlist.removeSongsFromStoredPlaylist
import com.metrolist.shared.state.GlobalYouTubeRepository
import com.metrolist.shared.ui.components.AlertDialog
import com.metrolist.shared.ui.components.PlaylistCoverMethodDialog
import com.metrolist.shared.ui.components.fastEdgeTap
import com.metrolist.shared.ui.haptics.HapticEvent
import com.metrolist.shared.ui.haptics.rememberMetrolistHaptics
import com.metrolist.shared.ui.icons.MetrolistIcons
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import sh.calvin.reorderable.ReorderableItem
import sh.calvin.reorderable.rememberReorderableLazyListState

internal data class EditablePlaylistSong(
    val mapId: Int,
    val song: SongItem,
)

internal class MobilePlaylistEditor(
    private val scope: CoroutineScope,
    private val database: MusicDatabase? = null,
    private val update: suspend (PlaylistItem, String, String) -> Result<Unit>,
    private val delete: suspend (String) -> Result<Unit>,
    private val canEditRemote: () -> Boolean = { false },
    private val pickCover: (suspend () -> ByteArray?)? = null,
    private val saveCover: (suspend (PlaylistItem, ByteArray?, Boolean) -> Result<Unit>)? = null,
) {
    var playlist by mutableStateOf<PlaylistItem?>(null)
        private set
    var deleting by mutableStateOf(false)
        private set
    val name = TextFieldState()
    val description = TextFieldState()
    var busy by mutableStateOf(false)
        private set
    var failed by mutableStateOf(false)
        private set

    var coverBytes by mutableStateOf<ByteArray?>(null)
        private set
    var removeCover by mutableStateOf(false)
        private set
    var coverFailed by mutableStateOf(false)
        private set
    var choosingCoverMethod by mutableStateOf(false)
        private set

    private var originalSongs: List<EditablePlaylistSong> = emptyList()
    var draftSongs by mutableStateOf<List<EditablePlaylistSong>>(emptyList())
        private set
    var pendingRemoveSong by mutableStateOf<EditablePlaylistSong?>(null)
        private set

    val canEditMetadata: Boolean
        get() = playlist?.let { it.canEdit && (it.isLocal || canEditRemote()) } == true
    val canEditCover: Boolean
        get() = playlist != null && pickCover != null && saveCover != null
    private val canUploadCover: Boolean
        get() = playlist?.isLocal == false && canEditMetadata

    fun requestRemoveSong(item: EditablePlaylistSong) {
        if (!busy) pendingRemoveSong = item
    }

    fun dismissRemoveSong() {
        pendingRemoveSong = null
    }

    fun confirmRemoveSong() {
        val target = pendingRemoveSong ?: return
        draftSongs = draftSongs.filterNot { it.mapId == target.mapId }
        pendingRemoveSong = null
    }

    fun moveDraftSong(
        fromMapId: Int,
        toMapId: Int,
    ) {
        val fromIdx = draftSongs.indexOfFirst { it.mapId == fromMapId }
        val toIdx = draftSongs.indexOfFirst { it.mapId == toMapId }
        if (fromIdx < 0 || toIdx < 0 || fromIdx == toIdx) return
        val mutable = draftSongs.toMutableList()
        val moved = mutable.removeAt(fromIdx)
        mutable.add(toIdx, moved)
        draftSongs = mutable
    }

    fun chooseCover() {
        if (busy || deleting || !canEditCover) return
        busy = true
        coverFailed = false
        scope.launch {
            try {
                pickCover?.invoke()?.let {
                    require(it.isNotEmpty())
                    coverBytes = it
                    removeCover = false
                }
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                coverFailed = true
            } finally {
                busy = false
            }
        }
    }

    fun removeCustomCover() {
        if (busy || deleting || !canEditCover) return
        coverBytes = null
        removeCover = true
        coverFailed = false
    }

    fun show(
        playlist: PlaylistItem,
        deleting: Boolean,
    ) {
        if (busy || (deleting && (!playlist.canEdit || (!playlist.isLocal && !canEditRemote())))) return
        this.playlist = playlist
        this.deleting = deleting
        name.setTextAndPlaceCursorAtEnd(playlist.title)
        description.setTextAndPlaceCursorAtEnd(playlist.description.orEmpty())
        failed = false
        coverFailed = false
        coverBytes = null
        removeCover = false
        choosingCoverMethod = false
        pendingRemoveSong = null
        originalSongs = emptyList()
        draftSongs = emptyList()
        if (!deleting && database != null) {
            val playlistId = playlist.id
            scope.launch {
                val loaded =
                    runCatching {
                        val entity =
                            database.dao().findPlaylistEntity(playlistId)
                                ?: database.dao().findPlaylistEntity(playlistId.removePrefix("VL"))
                        val localId = entity?.id ?: playlistId
                        database.dao().playlistSongs(localId).first().map { entry ->
                            EditablePlaylistSong(entry.map.id, entry.toSongItem())
                        }
                    }.getOrDefault(emptyList())
                if (this@MobilePlaylistEditor.playlist?.id == playlistId) {
                    originalSongs = loaded
                    draftSongs = loaded
                }
            }
        }
    }

    fun dismiss() {
        if (!busy) {
            playlist = null
            coverBytes = null
            removeCover = false
            choosingCoverMethod = false
            pendingRemoveSong = null
            originalSongs = emptyList()
            draftSongs = emptyList()
        }
    }

    fun dismissCoverMethod() {
        choosingCoverMethod = false
    }

    fun confirm(uploadToYouTube: Boolean? = null) {
        val selected = playlist ?: return
        if (busy) return
        if (deleting && !canEditMetadata) {
            failed = true
            return
        }
        val requestedName = if (canEditMetadata) name.text.toString().trim() else selected.title
        val requestedDescription = if (canEditMetadata) description.text.toString().trim() else selected.description.orEmpty()
        if (!deleting && canEditMetadata && requestedName.isEmpty()) return
        val deleteRequested = deleting
        val coverChanged = !deleteRequested && canEditCover && (coverBytes != null || removeCover)
        if (coverChanged && canUploadCover && uploadToYouTube == null) {
            choosingCoverMethod = true
            return
        }
        choosingCoverMethod = false
        if (coverChanged && uploadToYouTube == true && !canUploadCover) {
            coverFailed = true
            return
        }
        val metadataChanged =
            canEditMetadata &&
                (
                    requestedName != selected.title.trim() ||
                        (!selected.isLocal && requestedDescription != selected.description.orEmpty().trim())
                )
        val draftIds = draftSongs.mapTo(mutableSetOf()) { it.mapId }
        val removedSongs = if (!deleteRequested) originalSongs.filter { it.mapId !in draftIds } else emptyList()
        val survivingOriginalOrder = originalSongs.filter { it.mapId in draftIds }.map { it.mapId }
        val newOrder = draftSongs.map { it.mapId }
        val orderChanged = !deleteRequested && newOrder != survivingOriginalOrder

        busy = true
        failed = false
        coverFailed = false
        scope.launch {
            try {
                val result =
                    when {
                        deleteRequested -> delete(selected.id)
                        metadataChanged -> update(selected, requestedName, requestedDescription)
                        else -> Result.success(Unit)
                    }
                if (result.isFailure) {
                    (result.exceptionOrNull() as? PlaylistPartiallyUpdatedException)?.let { error ->
                        playlist = selected.copy(title = error.updatedName)
                    }
                    failed = true
                    return@launch
                }

                if (!deleteRequested && database != null) {
                    if (removedSongs.isNotEmpty()) {
                        val removeResult =
                            removeSongsFromStoredPlaylist(
                                database = database,
                                repository = GlobalYouTubeRepository.instance,
                                playlistId = selected.id,
                                songs = removedSongs.map { it.song },
                            )
                        if (removeResult.isFailure) {
                            failed = true
                            return@launch
                        }
                    }
                    if (orderChanged) {
                        val working = survivingOriginalOrder.toMutableList()
                        for (targetIdx in newOrder.indices) {
                            val movingId = newOrder[targetIdx]
                            val currentIdx = working.indexOf(movingId)
                            if (currentIdx < 0 || currentIdx == targetIdx) continue
                            val successorId = newOrder.getOrNull(targetIdx + 1)
                            val moveResult =
                                moveSongInStoredPlaylist(
                                    database = database,
                                    repository = GlobalYouTubeRepository.instance,
                                    playlistId = selected.id,
                                    mappingId = movingId,
                                    successorMappingId = successorId,
                                )
                            if (moveResult.isFailure) {
                                failed = true
                                return@launch
                            }
                            working.removeAt(currentIdx)
                            working.add(targetIdx, movingId)
                        }
                    }
                }

                if (coverChanged) {
                    val updated =
                        if (metadataChanged) {
                            selected.copy(
                                title = requestedName,
                                description = if (selected.isLocal) selected.description else requestedDescription,
                            )
                        } else {
                            selected
                        }
                    playlist = updated
                    val coverResult = checkNotNull(saveCover).invoke(updated, coverBytes, uploadToYouTube == true)
                    if (coverResult.isSuccess) {
                        playlist = null
                        coverBytes = null
                        removeCover = false
                        originalSongs = emptyList()
                        draftSongs = emptyList()
                    } else {
                        coverFailed = true
                    }
                } else {
                    playlist = null
                    originalSongs = emptyList()
                    draftSongs = emptyList()
                }
            } finally {
                busy = false
            }
        }
    }
}

@Composable
internal fun MobilePlaylistEditDialog(editor: MobilePlaylistEditor) {
    val playlist = editor.playlist ?: return
    if (editor.deleting) {
        AlertDialog(
            onDismissRequest = editor::dismiss,
            title = { Text(stringResource(Res.string.delete_playlist_question)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(playlist.title)
                    if (editor.failed) {
                        Text(stringResource(Res.string.playlist_update_failed), color = MaterialTheme.colorScheme.error)
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = !editor.busy,
                    onClick = { editor.confirm() },
                    shapes = ButtonDefaults.shapes(),
                ) { Text(stringResource(Res.string.delete)) }
            },
            dismissButton = {
                TextButton(
                    enabled = !editor.busy,
                    onClick = editor::dismiss,
                    shapes = ButtonDefaults.shapes(),
                ) { Text(stringResource(Res.string.cancel)) }
            },
        )
        return
    }
    val hapticManager = rememberMetrolistHaptics()
    val listState = rememberLazyListState()
    val headerItemsCount = 1
    val reorderableState =
        rememberReorderableLazyListState(listState) { from, to ->
            val fromIdx = from.index - headerItemsCount
            val toIdx = to.index - headerItemsCount
            val fromItem = editor.draftSongs.getOrNull(fromIdx)
            val toItem = editor.draftSongs.getOrNull(toIdx)
            if (fromItem != null && toItem != null) {
                hapticManager.perform(HapticEvent.DRAG_SNAP)
                editor.moveDraftSong(fromItem.mapId, toItem.mapId)
            }
        }

    Dialog(
        onDismissRequest = editor::dismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = Color(0xFF121212),
        ) {
            Column(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .navigationBarsPadding(),
            ) {
                // Pinned Top Bar: Cancel | Edit Playlist | Save (#1DB954) with generous edge-to-edge targets
                Row(
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier =
                            Modifier
                                .height(56.dp)
                                .fastEdgeTap(onClick = { if (!editor.busy) editor.dismiss() })
                                .padding(horizontal = 20.dp),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        Text(
                            text = stringResource(Res.string.cancel),
                            color = Color.White,
                            fontSize = 15.sp,
                        )
                    }
                    Text(
                        text = stringResource(Res.string.edit_playlist),
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    val canSave = !editor.busy && (!editor.canEditMetadata || editor.name.text.isNotBlank())
                    Box(
                        modifier =
                            Modifier
                                .height(56.dp)
                                .fastEdgeTap(onClick = { if (canSave) editor.confirm() })
                                .padding(horizontal = 20.dp),
                        contentAlignment = Alignment.CenterEnd,
                    ) {
                        Text(
                            text = stringResource(Res.string.save),
                            color = if (canSave) Color(0xFF1DB954) else Color(0xFF535353),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }

                LazyColumn(
                    state = listState,
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentPadding = PaddingValues(bottom = 24.dp),
                ) {
                    item(key = "edit_header") {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Spacer(Modifier.height(16.dp))
                            val coverModel =
                                editor.coverBytes ?: if (editor.removeCover) null else playlist.customThumbnail ?: playlist.thumbnail
                            Box(
                                modifier = Modifier.size(128.dp).clip(RoundedCornerShape(6.dp)).background(Color(0xFF282828)),
                                contentAlignment = Alignment.Center,
                            ) {
                                if (coverModel != null) {
                                    AsyncImage(
                                        model = coverModel,
                                        contentDescription = null,
                                        fallback = painterResource(Res.drawable.kanyon_icon),
                                        error = painterResource(Res.drawable.kanyon_icon),
                                        contentScale = ContentScale.Crop,
                                        filterQuality = FilterQuality.Medium,
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                } else {
                                    Image(
                                        painter = painterResource(Res.drawable.kanyon_icon),
                                        contentDescription = null,
                                        contentScale = ContentScale.Fit,
                                        modifier = Modifier.fillMaxSize().padding(20.dp).clip(RoundedCornerShape(4.dp)),
                                    )
                                }
                            }
                            if (editor.canEditCover) {
                                Spacer(Modifier.height(8.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    TextButton(onClick = editor::chooseCover, enabled = !editor.busy) {
                                        Text(stringResource(Res.string.choose_from_library), color = Color(0xFFB3B3B3), fontSize = 13.sp)
                                    }
                                    if (editor.coverBytes != null || (!editor.removeCover && !playlist.customThumbnail.isNullOrBlank())) {
                                        TextButton(onClick = editor::removeCustomCover, enabled = !editor.busy) {
                                            Text(stringResource(Res.string.remove_custom_image), color = Color(0xFFB3B3B3), fontSize = 13.sp)
                                        }
                                    }
                                }
                            }
                            Spacer(Modifier.height(16.dp))
                            if (editor.canEditMetadata) {
                                BasicTextField(
                                    state = editor.name,
                                    enabled = !editor.busy,
                                    lineLimits = TextFieldLineLimits.SingleLine,
                                    textStyle =
                                        TextStyle(
                                            color = Color.White,
                                            fontSize = 24.sp,
                                            fontWeight = FontWeight.Bold,
                                            textAlign = TextAlign.Center,
                                        ),
                                    cursorBrush = SolidColor(Color(0xFF1DB954)),
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                                )
                                HorizontalDivider(
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
                                    thickness = 1.dp,
                                    color = Color(0xFF3E3E3E),
                                )
                                if (!playlist.isLocal) {
                                    Spacer(Modifier.height(16.dp))
                                    OutlinedTextField(
                                        state = editor.description,
                                        label = { Text(stringResource(Res.string.description)) },
                                        enabled = !editor.busy,
                                        modifier = Modifier.fillMaxWidth(),
                                    )
                                }
                            }
                            if (editor.coverFailed) {
                                Spacer(Modifier.height(12.dp))
                                Text(stringResource(Res.string.playlist_cover_update_failed), color = MaterialTheme.colorScheme.error)
                            }
                            if (editor.failed) {
                                Spacer(Modifier.height(12.dp))
                                Text(stringResource(Res.string.playlist_update_failed), color = MaterialTheme.colorScheme.error)
                            }
                            if (editor.draftSongs.isNotEmpty()) {
                                Spacer(Modifier.height(20.dp))
                                HorizontalDivider(thickness = 1.dp, color = Color(0xFF282828))
                                Spacer(Modifier.height(8.dp))
                            }
                        }
                    }

                    itemsIndexed(
                        items = editor.draftSongs,
                        key = { _, item -> item.mapId },
                    ) { _, entry ->
                        ReorderableItem(state = reorderableState, key = entry.mapId) {
                            Row(
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .background(Color(0xFF121212))
                                        .padding(horizontal = 8.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                // Left: 48.dp touch target circle-minus remove button
                                Box(
                                    modifier =
                                        Modifier
                                            .size(48.dp)
                                            .clickable(enabled = !editor.busy) { editor.requestRemoveSong(entry) },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Box(
                                        modifier =
                                            Modifier
                                                .size(22.dp)
                                                .border(1.5.dp, Color.White, CircleShape),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Box(
                                            modifier =
                                                Modifier
                                                    .size(width = 10.dp, height = 1.8.dp)
                                                    .background(Color.White),
                                        )
                                    }
                                }
                                // Cover art thumbnail
                                Box(
                                    modifier =
                                        Modifier
                                            .size(44.dp)
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(Color(0xFF282828)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    AsyncImage(
                                        model = entry.song.thumbnail,
                                        contentDescription = null,
                                        fallback = painterResource(Res.drawable.kanyon_icon),
                                        error = painterResource(Res.drawable.kanyon_icon),
                                        contentScale = ContentScale.Crop,
                                        filterQuality = FilterQuality.Low,
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                }
                                Spacer(Modifier.width(10.dp))
                                // Middle: Title + Artist/Album subtitle
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp),
                                ) {
                                    Text(
                                        text = entry.song.title,
                                        color = Color.White,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    val subtitle =
                                        listOfNotNull(
                                            entry.song.artists.joinToString(", ") { it.name }.takeIf { it.isNotBlank() },
                                            entry.song.album?.name?.takeIf { it.isNotBlank() },
                                        ).joinToString(" • ")
                                    if (subtitle.isNotBlank()) {
                                        Text(
                                            text = subtitle,
                                            color = Color(0xFFB3B3B3),
                                            fontSize = 13.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                                // Right: 48.dp drag handle
                                Box(
                                    modifier =
                                        Modifier
                                            .size(48.dp)
                                            .draggableHandle(
                                                enabled = !editor.busy,
                                                onDragStarted = { hapticManager.perform(HapticEvent.DRAG_START) },
                                            ),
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
            }
        }
    }

    editor.pendingRemoveSong?.let { pending ->
        AlertDialog(
            onDismissRequest = editor::dismissRemoveSong,
            title = { Text("Remove song?") },
            text = { Text("Remove \"${pending.song.title}\" from this playlist?") },
            confirmButton = {
                TextButton(
                    onClick = editor::confirmRemoveSong,
                    shapes = ButtonDefaults.shapes(),
                ) { Text("Remove", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(
                    onClick = editor::dismissRemoveSong,
                    shapes = ButtonDefaults.shapes(),
                ) { Text(stringResource(Res.string.cancel)) }
            },
        )
    }

    if (editor.choosingCoverMethod) {
        PlaylistCoverMethodDialog(
            onDismiss = editor::dismissCoverMethod,
            onSelect = { editor.confirm(it) },
        )
    }
}

/**
 * Tracks-only Spotify-style song order & removal dialog for system playlists (Downloads, Liked).
 */
@Composable
internal fun MobileSystemPlaylistOrderDialog(
    songs: List<SongItem>,
    onDismiss: () -> Unit,
    onSave: (orderedSongIds: List<String>, removedSongs: List<SongItem>) -> Unit,
) {
    val hapticManager = rememberMetrolistHaptics()
    val listState = rememberLazyListState()
    var draftSongs by remember(songs) { mutableStateOf(songs) }
    var pendingRemove by remember { mutableStateOf<SongItem?>(null) }
    val reorderableState =
        rememberReorderableLazyListState(listState) { from, to ->
            val fromIdx = draftSongs.indexOfFirst { it.id == from.key }
            val toIdx = draftSongs.indexOfFirst { it.id == to.key }
            if (fromIdx >= 0 && toIdx >= 0 && fromIdx != toIdx) {
                val mutable = draftSongs.toMutableList()
                val moved = mutable.removeAt(fromIdx)
                mutable.add(toIdx, moved)
                draftSongs = mutable
                hapticManager.perform(HapticEvent.DRAG_SNAP)
            }
        }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = Color(0xFF121212),
        ) {
            Column(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .navigationBarsPadding(),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier =
                            Modifier
                                .height(56.dp)
                                .fastEdgeTap(onClick = onDismiss)
                                .padding(horizontal = 20.dp),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        Text(
                            text = stringResource(Res.string.cancel),
                            color = Color.White,
                            fontSize = 15.sp,
                        )
                    }
                    Text(
                        text = "Edit order",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Box(
                        modifier =
                            Modifier
                                .height(56.dp)
                                .fastEdgeTap(
                                    onClick = {
                                        val keptIds = draftSongs.mapTo(mutableSetOf()) { it.id }
                                        val removed = songs.filter { it.id !in keptIds }
                                        onSave(draftSongs.map { it.id }, removed)
                                    },
                                ).padding(horizontal = 20.dp),
                        contentAlignment = Alignment.CenterEnd,
                    ) {
                        Text(
                            text = stringResource(Res.string.save),
                            color = Color(0xFF1DB954),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
                HorizontalDivider(thickness = 1.dp, color = Color(0xFF282828))
                LazyColumn(
                    state = listState,
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentPadding = PaddingValues(vertical = 8.dp),
                ) {
                    itemsIndexed(
                        items = draftSongs,
                        key = { _, item -> item.id },
                    ) { _, song ->
                        ReorderableItem(state = reorderableState, key = song.id) {
                            Row(
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .background(Color(0xFF121212))
                                        .padding(horizontal = 8.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(
                                    modifier =
                                        Modifier
                                            .size(48.dp)
                                            .clickable { pendingRemove = song },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Box(
                                        modifier =
                                            Modifier
                                                .size(22.dp)
                                                .border(1.5.dp, Color.White, CircleShape),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Box(
                                            modifier =
                                                Modifier
                                                    .size(width = 10.dp, height = 1.8.dp)
                                                    .background(Color.White),
                                        )
                                    }
                                }
                                Box(
                                    modifier =
                                        Modifier
                                            .size(44.dp)
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(Color(0xFF282828)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    AsyncImage(
                                        model = song.thumbnail,
                                        contentDescription = null,
                                        fallback = painterResource(Res.drawable.kanyon_icon),
                                        error = painterResource(Res.drawable.kanyon_icon),
                                        contentScale = ContentScale.Crop,
                                        filterQuality = FilterQuality.Low,
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                }
                                Spacer(Modifier.width(10.dp))
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp),
                                ) {
                                    Text(
                                        text = song.title,
                                        color = Color.White,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    val subtitle =
                                        listOfNotNull(
                                            song.artists.joinToString(", ") { it.name }.takeIf { it.isNotBlank() },
                                            song.album?.name?.takeIf { it.isNotBlank() },
                                        ).joinToString(" • ")
                                    if (subtitle.isNotBlank()) {
                                        Text(
                                            text = subtitle,
                                            color = Color(0xFFB3B3B3),
                                            fontSize = 13.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                                Box(
                                    modifier =
                                        Modifier
                                            .size(48.dp)
                                            .draggableHandle(
                                                onDragStarted = { hapticManager.perform(HapticEvent.DRAG_START) },
                                            ),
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
            }
        }
    }

    pendingRemove?.let { target ->
        AlertDialog(
            onDismissRequest = { pendingRemove = null },
            title = { Text("Remove song?") },
            text = { Text("Remove \"${target.title}\" from this playlist?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        draftSongs = draftSongs.filterNot { it.id == target.id }
                        pendingRemove = null
                    },
                    shapes = ButtonDefaults.shapes(),
                ) { Text("Remove", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(
                    onClick = { pendingRemove = null },
                    shapes = ButtonDefaults.shapes(),
                ) { Text(stringResource(Res.string.cancel)) }
            },
        )
    }
}
