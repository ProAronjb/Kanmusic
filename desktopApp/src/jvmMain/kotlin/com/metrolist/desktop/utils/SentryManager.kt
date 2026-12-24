/*
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.desktop.utils

import com.metrolist.shared.playback.PlaybackClientStats
import com.metrolist.shared.settings.Settings

internal fun desktopSentryRelease(version: String): String = "com.kanyonsix.kanyonplay.desktop@$version"

object SentryManager {
    @Volatile
    var isEnabled: Boolean = false
        private set

    fun initialize() {
        Settings.shared.sentryEnabled = false
        Settings.shared.desktopPendingOnboardingSentryConsent = ""
        isEnabled = false
    }

    fun setEnabled(enabled: Boolean) {
        Settings.shared.sentryEnabled = false
        Settings.shared.desktopPendingOnboardingSentryConsent = ""
        isEnabled = false
    }

    suspend fun reportPlaybackClientStats() {
        PlaybackClientStats.takeReportOnLaunch()
    }

    internal fun reportPreviousExit(previous: PreviousDesktopExit): Boolean = false

    fun shutdown() {
        isEnabled = false
    }
}
