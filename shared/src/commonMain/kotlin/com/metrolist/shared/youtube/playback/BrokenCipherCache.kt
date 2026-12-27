package com.metrolist.shared.youtube.playback

import kotlinx.atomicfu.locks.SynchronizedObject
import kotlinx.atomicfu.locks.synchronized
import kotlin.time.Clock

/**
 * In-memory fail-fast cache for YouTube player cipher hashes that fail to evaluate on iOS.
 *
 * When the Kotlin cipher player is unavailable for a player hash, cipher-dependent clients
 * (WEB_REMIX / WEB_CREATOR) are skipped for [TTL_MS] so resolution falls straight through
 * to cipherless clients in under a second and proactive renewal does not hammer the network.
 */
object BrokenCipherCache {
    private const val TTL_MS = 10 * 60 * 1000L
    private val PLAYER_HASH_PATTERN = Regex("player=([A-Za-z0-9_-]+)")
    private val CIPHER_DEPENDENT_PROFILES =
        setOf(
            "WEB_REMIX__po",
            "WEB_REMIX__nopo",
            "WEB_REMIX_SABR__po",
            "WEB_REMIX_SABR__nopo",
            "WEB_CREATOR__po",
            "WEB_CREATOR__nopo",
            "WEB_CREATOR_SABR__po",
            "WEB_CREATOR_SABR__nopo",
        )

    private val lock = SynchronizedObject()
    private val brokenHashes = mutableMapOf<String, Long>()

    fun markBrokenFromLog(
        tag: String,
        message: String,
    ) {
        if (!tag.contains("YouTubeCipherService", ignoreCase = true)) return
        if (!message.contains("unavailable", ignoreCase = true) &&
            !message.contains("IllegalStateException", ignoreCase = true)
        ) {
            return
        }
        val hash = PLAYER_HASH_PATTERN.find(message)?.groupValues?.getOrNull(1) ?: "unknown"
        markBroken(hash)
    }

    fun markBroken(playerHash: String) {
        val expiresAt = Clock.System.now().toEpochMilliseconds() + TTL_MS
        synchronized(lock) {
            pruneLocked(expiresAt - TTL_MS)
            brokenHashes[playerHash] = expiresAt
        }
    }

    fun hasBrokenCipher(): Boolean {
        val now = Clock.System.now().toEpochMilliseconds()
        return synchronized(lock) {
            pruneLocked(now)
            brokenHashes.isNotEmpty()
        }
    }

    fun excludedProfiles(): Set<String> = if (hasBrokenCipher()) CIPHER_DEPENDENT_PROFILES else emptySet()

    private fun pruneLocked(nowMs: Long) {
        brokenHashes.entries.removeAll { it.value <= nowMs }
    }
}
