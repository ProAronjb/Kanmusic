package com.metrolist.shared.ui.player

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.UIKitView
import com.metrolist.shared.ui.icons.MetrolistIcons
import kotlinx.cinterop.ExperimentalForeignApi
import platform.AVKit.AVRoutePickerView
import platform.UIKit.UIButton
import platform.UIKit.UIColor
import platform.UIKit.UIControlEventTouchUpInside

/**
 * Pure Compose transparent AirPlay button backed by an invisible 1.dp [AVRoutePickerView].
 * Avoids Compose Multiplatform iOS 15's opaque white backing rectangle on visible UIKitViews.
 */
@OptIn(ExperimentalForeignApi::class)
@Composable
actual fun AirPlayRouteButton(modifier: Modifier) {
    var pickerRef by remember { mutableStateOf<AVRoutePickerView?>(null) }

    Box(modifier = modifier.size(40.dp), contentAlignment = Alignment.Center) {
        UIKitView(
            factory = {
                AVRoutePickerView().apply {
                    backgroundColor = UIColor.clearColor
                    opaque = false
                    prioritizesVideoDevices = false
                    pickerRef = this
                }
            },
            modifier = Modifier.size(1.dp).alpha(0.01f),
        )
        IconButton(
            onClick = {
                val button = pickerRef?.subviews?.firstNotNullOfOrNull { it as? UIButton }
                button?.sendActionsForControlEvents(UIControlEventTouchUpInside)
            },
            modifier = Modifier.size(40.dp),
        ) {
            Icon(
                imageVector = MetrolistIcons.Outlined.Cast,
                contentDescription = "AirPlay",
                tint = Color.White.copy(alpha = 0.85f),
                modifier = Modifier.size(22.dp),
            )
        }
    }
}
