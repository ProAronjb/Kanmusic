package com.metrolist.shared.ui.components

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.pulltorefresh.PullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RefreshIndicator(
    state: PullToRefreshState,
    isRefreshing: Boolean,
    modifier: Modifier = Modifier,
) {
    val visible = isRefreshing || state.distanceFraction > 0.05f
    if (!visible) return
    val alpha = if (isRefreshing) 1f else state.distanceFraction.coerceIn(0f, 1f)
    CircularProgressIndicator(
        modifier =
            modifier
                .padding(top = 12.dp)
                .size(26.dp)
                .alpha(alpha)
                .then(
                    if (!isRefreshing && state.distanceFraction == 0f) Modifier.clearAndSetSemantics {} else Modifier,
                ),
        color = Color(0xFF1DB954),
        strokeWidth = 2.5.dp,
    )
}
