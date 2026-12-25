package com.metrolist.shared.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.kanyon_icon
import com.metrolist.shared.model.PlaylistItem
import com.metrolist.shared.ui.components.images.AsyncImage
import org.jetbrains.compose.resources.painterResource

@Composable
fun PlaylistCoverImage(
    playlist: PlaylistItem,
    modifier: Modifier = Modifier,
) {
    PlaylistCoverImage(
        url = libraryArtwork(playlist.id, playlist.thumbnail, playlist.customThumbnail),
        modifier = modifier,
    )
}

@Composable
fun PlaylistCoverImage(
    url: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    previewUrl: String? = null,
) {
    val placeholder = painterResource(Res.drawable.kanyon_icon)
    val coverModifier = modifier.clip(RoundedCornerShape(6.dp)).background(Color(0xFF282828))
    if (url.isAutoPlaylistIcon()) {
        AutoPlaylistThumbnail(url, coverModifier)
    } else if (!url.isNullOrBlank()) {
        AsyncImage(
            url = url,
            modifier = coverModifier,
            contentScale = contentScale,
            error = placeholder,
            previewUrl = previewUrl,
        )
    } else {
        Box(
            modifier = coverModifier,
            contentAlignment = Alignment.Center,
        ) {
            Image(
                painter = placeholder,
                contentDescription = null,
                modifier = Modifier.fillMaxSize().padding(12.dp).clip(RoundedCornerShape(4.dp)),
                contentScale = ContentScale.Fit,
            )
        }
    }
}
