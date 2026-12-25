package com.metrolist.shared.ui.player

import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.UIKitView
import kotlinx.cinterop.ExperimentalForeignApi
import platform.AVKit.AVRoutePickerView
import platform.UIKit.UIColor

@OptIn(ExperimentalForeignApi::class)
@Composable
actual fun AirPlayRouteButton(modifier: Modifier) {
    UIKitView(
        factory = {
            AVRoutePickerView().apply {
                tintColor = UIColor.whiteColor.colorWithAlphaComponent(0.85)
                activeTintColor =
                    UIColor.colorWithRed(
                        red = 29.0 / 255.0,
                        green = 185.0 / 255.0,
                        blue = 84.0 / 255.0,
                        alpha = 1.0,
                    )
                prioritizesVideoDevices = false
                backgroundColor = UIColor.clearColor
            }
        },
        modifier = modifier.size(32.dp),
    )
}
