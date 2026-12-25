package com.metrolist.shared.ui.player

import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.UIKitView
import kotlinx.cinterop.ExperimentalForeignApi
import platform.AVKit.AVRoutePickerView
import platform.UIKit.UIColor
import platform.UIKit.UIView

@OptIn(ExperimentalForeignApi::class)
@Composable
actual fun AirPlayRouteButton(modifier: Modifier) {
    UIKitView(
        factory = {
            AVRoutePickerView().apply {
                backgroundColor = UIColor.clearColor
                opaque = false
                tintColor = UIColor.whiteColor
                activeTintColor =
                    UIColor(
                        red = 0.114,
                        green = 0.725,
                        blue = 0.329,
                        alpha = 1.0,
                    )
                prioritizesVideoDevices = false
                // Ensure any internal button subviews remain transparent over the dark player.
                subviews.forEach { child ->
                    (child as? UIView)?.apply {
                        backgroundColor = UIColor.clearColor
                        opaque = false
                    }
                }
            }
        },
        update = { picker ->
            picker.backgroundColor = UIColor.clearColor
            picker.opaque = false
            picker.tintColor = UIColor.whiteColor
        },
        modifier = modifier.size(32.dp),
    )
}
