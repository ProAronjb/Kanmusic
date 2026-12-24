/*
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.android.utils

import android.app.Application
import com.metrolist.shared.playback.PlaybackClientStats
import com.metrolist.shared.settings.Settings

internal fun androidSentryRelease(version: String): String = "com.kanyonsix.kanyonplay@$version"

object SentryManager {
    fun initialize(application: Application) {
        Settings.shared.sentryEnabled = false
    }

    fun setEnabled(enabled: Boolean) {
        Settings.shared.sentryEnabled = false
    }

    suspend fun reportPlaybackClientStats() {
        PlaybackClientStats.takeReportOnLaunch()
    }
}
