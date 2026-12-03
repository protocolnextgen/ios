package com.example.security

import android.content.Context
import android.content.Intent
import android.net.Uri
import com.example.BuildConfig
import java.net.URI

/**
 * Validates external, media, and storage URLs before opening intents, ExoPlayer streams,
 * or direct upload targets. Rejects dangerous schemes (javascript:, file:, content:, intent:)
 * and blocks non-HTTPS transport in release builds.
 */
object SafeUrl {

    fun isSafeExternalWebUrl(
        rawUrl: String?,
        allowHttpInDebug: Boolean = BuildConfig.DEBUG,
    ): Boolean {
        val trimmed = rawUrl?.trim()?.takeIf { it.isNotEmpty() } ?: return false
        if (trimmed.any { it.isWhitespace() || it.isISOControl() }) return false
        val parsed = runCatching { URI(trimmed) }.getOrNull() ?: return false
        val scheme = parsed.scheme?.lowercase() ?: return false
        val allowedScheme = scheme == "https" || (allowHttpInDebug && scheme == "http")
        if (!allowedScheme) return false
        if (!parsed.rawUserInfo.isNullOrEmpty()) return false
        val host = parsed.host?.trim()
        return !host.isNullOrEmpty()
    }

    fun openSafeExternalUrl(
        context: Context,
        rawUrl: String?,
        allowHttpInDebug: Boolean = BuildConfig.DEBUG,
    ): Boolean {
        if (!isSafeExternalWebUrl(rawUrl, allowHttpInDebug)) return false
        val trimmed = rawUrl!!.trim()
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(trimmed)).apply {
            addCategory(Intent.CATEGORY_BROWSABLE)
        }
        return runCatching {
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    fun parseSafeMediaUri(
        rawUrl: String?,
        allowHttpInDebug: Boolean = BuildConfig.DEBUG,
    ): Uri? {
        if (!isSafeExternalWebUrl(rawUrl, allowHttpInDebug)) return null
        return Uri.parse(rawUrl!!.trim())
    }
}
