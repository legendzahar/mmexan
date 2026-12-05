package com.memories.widget.render

import android.graphics.Typeface
import com.memories.widget.domain.TextFont
import java.text.SimpleDateFormat
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.ChronoUnit
import java.util.Date
import java.util.Locale

object TextTools {

    private val ru: Locale = Locale.forLanguageTag("ru")

    fun typeface(font: TextFont): Typeface = when (font) {
        TextFont.SANS -> Typeface.create("sans-serif", Typeface.NORMAL)
        TextFont.SERIF -> Typeface.create("serif", Typeface.NORMAL)
        TextFont.MONO -> Typeface.create("monospace", Typeface.NORMAL)
        TextFont.CURSIVE -> Typeface.create("cursive", Typeface.NORMAL)
        TextFont.CONDENSED -> Typeface.create("sans-serif-condensed", Typeface.NORMAL)
    }

    fun formatDate(millis: Long): String =
        SimpleDateFormat("d MMMM yyyy", ru).format(Date(millis))

    fun since(millis: Long): String? {
        return runCatching {
            val from = Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).toLocalDate()
            val days = ChronoUnit.DAYS.between(from, LocalDate.now())
            if (days < 0) return null
            if (days < 365) "Прошло $days ${pluralDays(days)}" else {
                val years = days / 365
                "Прошло $years ${pluralYears(years)}"
            }
        }.getOrNull()
    }

    private fun pluralDays(value: Long): String {
        val mod100 = (value % 100).toInt()
        val mod10 = (value % 10).toInt()
        return when {
            mod100 in 11..14 -> "дней"
            mod10 == 1 -> "день"
            mod10 in 2..4 -> "дня"
            else -> "дней"
        }
    }

    private fun pluralYears(value: Long): String {
        val mod100 = (value % 100).toInt()
        val mod10 = (value % 10).toInt()
        return when {
            mod100 in 11..14 -> "лет"
            mod10 == 1 -> "год"
            mod10 in 2..4 -> "года"
            else -> "лет"
        }
    }
}
