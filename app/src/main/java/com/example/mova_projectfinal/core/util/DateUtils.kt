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
}