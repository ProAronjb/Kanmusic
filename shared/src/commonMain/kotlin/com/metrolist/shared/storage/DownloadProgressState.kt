package com.metrolist.shared.storage

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class ActiveDownloadStatus {
    QUEUED,
    DOWNLOADING,
    FAILED,
}

data class ActiveDownloadItem(
    val songId: String,
    val title: String,
    val artist: String,
    val thumbnailUrl: String?,
    val status: ActiveDownloadStatus,
    val progress: Float,
    val bytesDownloaded: Long,
    val totalBytes: Long?,
)

/**
 * Reactive cross-platform state for active, queued, and failed audio downloads.
 * Populated by the platform download manager so the Downloads playlist can render
 * live progress bars, retry failed items, and cancel queued/running items.
 */
object LiveDownloadProgressState {
    private val _items = MutableStateFlow<List<ActiveDownloadItem>>(emptyList())
    val items: StateFlow<List<ActiveDownloadItem>> = _items.asStateFlow()

    var onCancel: ((String) -> Unit)? = null
    var onRetry: ((String) -> Unit)? = null

    fun update(items: List<ActiveDownloadItem>) {
        _items.value = items
    }

    fun cancelDownload(songId: String) {
        onCancel?.invoke(songId)
    }

    fun retryDownload(songId: String) {
        onRetry?.invoke(songId)
    }
}
