package com.memories.widget.ui

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.time.LocalDate

enum class DissolveStyle(val title: String) {
    DISSOLVE("Растворение"),
    SHRINK("Сжатие"),
    FLY_AWAY("Улёт"),
    INSTANT("Мгновенно");

    companion object {
        fun from(value: String?): DissolveStyle =
            entries.firstOrNull { it.name == value } ?: DISSOLVE
    }
}

object SettingsStore {

    private const val PREFS = "app_settings"
    private const val KEY_HOLIDAY = "holiday_mode"
    private const val KEY_DISSOLVE = "dissolve_style"

    var holiday by mutableStateOf(true)
        private set

    var dissolve by mutableStateOf(DissolveStyle.DISSOLVE)
        private set

    val holidaySeason: Boolean get() = isHolidaySeason(LocalDate.now())

    val holidayActive: Boolean get() = holiday && holidaySeason

    fun init(context: Context) {
        val prefs = prefs(context)
        holiday = prefs.getBoolean(KEY_HOLIDAY, true)
        dissolve = DissolveStyle.from(prefs.getString(KEY_DISSOLVE, null))
    }

    fun setHoliday(context: Context, value: Boolean) {
        holiday = value
        prefs(context).edit().putBoolean(KEY_HOLIDAY, value).apply()
    }

    fun setDissolve(context: Context, style: DissolveStyle) {
        dissolve = style
        prefs(context).edit().putString(KEY_DISSOLVE, style.name).apply()
    }

    fun isHolidaySeason(date: LocalDate): Boolean =
        date.monthValue == 12 || (date.monthValue == 1 && date.dayOfMonth <= 10)

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
}
