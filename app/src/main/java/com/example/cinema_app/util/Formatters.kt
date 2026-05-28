package com.example.cinema_app.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private val RU = Locale("ru", "RU")

object Formatters {

    fun price(amount: Int): String = "%,d ₽".format(RU, amount).replace(',', ' ')

    fun duration(minutes: Int): String {
        val h = minutes / 60
        val m = minutes % 60
        return when {
            h > 0 && m > 0 -> "$h ч $m мин"
            h > 0 -> "$h ч"
            else -> "$m мин"
        }
    }

    /** "19:30" */
    fun time(epochMillis: Long): String =
        SimpleDateFormat("HH:mm", RU).format(Date(epochMillis))

    /** "Пн", "Вт" … */
    fun weekdayShort(epochMillis: Long): String =
        SimpleDateFormat("EE", RU).format(Date(epochMillis)).replaceFirstChar { it.uppercase() }

    /** "27" */
    fun dayOfMonth(epochMillis: Long): String =
        SimpleDateFormat("d", RU).format(Date(epochMillis))

    /** "27 мая" */
    fun dayMonth(epochMillis: Long): String =
        SimpleDateFormat("d MMMM", RU).format(Date(epochMillis))

    /** "27 мая 2026, 19:30" */
    fun fullDateTime(epochMillis: Long): String =
        SimpleDateFormat("d MMMM yyyy, HH:mm", RU).format(Date(epochMillis))

    /** Human label for a day relative to today: "Сегодня" / "Завтра" / "Пн, 29". */
    fun relativeDay(epochMillis: Long): String = when (daysFromToday(epochMillis)) {
        0 -> "Сегодня"
        1 -> "Завтра"
        else -> "${weekdayShort(epochMillis)}, ${dayOfMonth(epochMillis)}"
    }

    fun isSameDay(a: Long, b: Long): Boolean {
        val ca = Calendar.getInstance().apply { timeInMillis = a }
        val cb = Calendar.getInstance().apply { timeInMillis = b }
        return ca.get(Calendar.YEAR) == cb.get(Calendar.YEAR) &&
            ca.get(Calendar.DAY_OF_YEAR) == cb.get(Calendar.DAY_OF_YEAR)
    }

    private fun daysFromToday(epochMillis: Long): Int {
        val today = startOfDay(System.currentTimeMillis())
        val other = startOfDay(epochMillis)
        return ((other - today) / (24L * 60 * 60 * 1000)).toInt()
    }

    fun startOfDay(epochMillis: Long): Long = Calendar.getInstance().apply {
        timeInMillis = epochMillis
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis
}
