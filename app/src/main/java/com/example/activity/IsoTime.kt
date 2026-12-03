package com.example.activity

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

object IsoTime {

    private val utcZone: TimeZone = TimeZone.getTimeZone("UTC")

    private val isoMillisFormat = object : ThreadLocal<SimpleDateFormat>() {
        override fun initialValue(): SimpleDateFormat {
            return SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US).apply {
                timeZone = utcZone
                isLenient = false
            }
        }
    }

    private val isoSecondsFormat = object : ThreadLocal<SimpleDateFormat>() {
        override fun initialValue(): SimpleDateFormat {
            return SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).apply {
                timeZone = utcZone
                isLenient = false
            }
        }
    }

    private val isoOffsetMillisFormat = object : ThreadLocal<SimpleDateFormat>() {
        override fun initialValue(): SimpleDateFormat {
            return SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSZ", Locale.US).apply {
                timeZone = utcZone
                isLenient = false
            }
        }
    }

    private val isoOffsetSecondsFormat = object : ThreadLocal<SimpleDateFormat>() {
        override fun initialValue(): SimpleDateFormat {
            return SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssZ", Locale.US).apply {
                timeZone = utcZone
                isLenient = false
            }
        }
    }

    fun formatUtcIso(epochMs: Long): String {
        return isoSecondsFormat.get()!!.format(Date(epochMs))
    }

    fun parseUtcMillis(raw: String?): Long? {
        val text = raw?.trim()?.takeIf { it.isNotEmpty() } ?: return null
        // Normalize trailing +00:00 / -05:30 to RFC822 (+/-HHmm) and truncate >3 fractional digits
        var normalized = text
        val fracMatch = Regex("(\\.\\d{3})\\d+").find(normalized)
        if (fracMatch != null) {
            normalized = normalized.replaceRange(fracMatch.range, fracMatch.groupValues[1])
        }
        val offsetMatch = Regex("([+-]\\d{2}):(\\d{2})$").find(normalized)
        if (offsetMatch != null) {
            normalized = normalized.replaceRange(
                offsetMatch.range,
                "${offsetMatch.groupValues[1]}${offsetMatch.groupValues[2]}",
            )
            return runCatching { isoOffsetMillisFormat.get()!!.parse(normalized)?.time }.getOrNull()
                ?: runCatching { isoOffsetSecondsFormat.get()!!.parse(normalized)?.time }.getOrNull()
        }
        return runCatching { isoMillisFormat.get()!!.parse(normalized)?.time }.getOrNull()
            ?: runCatching { isoSecondsFormat.get()!!.parse(normalized)?.time }.getOrNull()
    }
}
