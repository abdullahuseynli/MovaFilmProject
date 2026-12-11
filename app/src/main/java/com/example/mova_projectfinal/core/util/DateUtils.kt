package com.example.mova_projectfinal.core.util

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale

object DateUtils {

    private val displayFormatter = DateTimeFormatter.ofPattern("MM/dd/yyyy", Locale.US)

    fun format(date: String): String =
        runCatching { LocalDate.parse(date).format(displayFormatter) }.getOrDefault("")

    fun isRecent(date: String, days: Long = 30): Boolean =
        runCatching {
            ChronoUnit.DAYS.between(LocalDate.parse(date), LocalDate.now()) <= days
        }.getOrDefault(false)

    fun timeAgo(millis: Long, now: Long = System.currentTimeMillis()): String {
        val minutes = (now - millis).coerceAtLeast(0) / 60_000
        val hours = minutes / 60
        val days = hours / 24
        return when {
            minutes < 1 -> "Just now"
            minutes < 60 -> "$minutes min ago"
            hours < 24 -> "$hours h ago"
            days == 1L -> "1 day ago"
            days < 7 -> "$days days ago"
            days < 30 -> "${days / 7} w ago"
            days < 365 -> "${days / 30} mo ago"
            else -> "${days / 365} y ago"
        }
    }
}