package com.example.core

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.abs

object CurrencyFormatter {
    fun symbolFor(currencyCode: String): String = when (currencyCode.uppercase(Locale.US)) {
        "USD" -> "$"
        "EUR" -> "€"
        "GBP" -> "£"
        else -> "₹"
    }

    fun format(amount: Double, currencyCode: String, showSign: Boolean = false, decimals: Boolean = false): String {
        val symbol = symbolFor(currencyCode)
        val absValue = abs(amount)
        val pattern = if (currencyCode.equals("INR", ignoreCase = true)) {
            if (decimals) "#,##,##0.00" else "#,##,##0"
        } else {
            if (decimals) "#,##0.00" else "#,##0"
        }
        val formattedNumber = formatIndianIfNeeded(absValue, currencyCode, decimals, pattern)
        val sign = when {
            amount < 0 -> "-"
            showSign && amount > 0 -> "+"
            else -> ""
        }
        return "$sign$symbol$formattedNumber"
    }

    private fun formatIndianIfNeeded(value: Double, currencyCode: String, decimals: Boolean, pattern: String): String {
        if (!currencyCode.equals("INR", ignoreCase = true)) {
            return DecimalFormat(pattern, DecimalFormatSymbols(Locale.US)).format(value)
        }
        val intPart = value.toLong()
        val fracPart = ((value - intPart) * 100).toInt()
        val raw = intPart.toString()
        val grouped = if (raw.length <= 3) {
            raw
        } else {
            val lastThree = raw.takeLast(3)
            val rest = raw.dropLast(3)
            val pairs = rest.reversed().chunked(2).joinToString(",").reversed()
            "$pairs,$lastThree"
        }
        return if (decimals) {
            "$grouped.${fracPart.toString().padStart(2, '0')}"
        } else {
            grouped
        }
    }

    fun formatCompact(amount: Double, currencyCode: String): String {
        val symbol = symbolFor(currencyCode)
        val absValue = abs(amount)
        val sign = if (amount < 0) "-" else ""
        return when {
            currencyCode.equals("INR", ignoreCase = true) && absValue >= 100_000 ->
                "${sign}${symbol}${String.format(Locale.US, "%.1fL", absValue / 100_000.0)}"
            absValue >= 1_000_000 ->
                "${sign}${symbol}${String.format(Locale.US, "%.1fM", absValue / 1_000_000.0)}"
            absValue >= 1_000 ->
                "${sign}${symbol}${String.format(Locale.US, "%.1fk", absValue / 1_000.0)}"
            else -> format(amount, currencyCode)
        }
    }
}

object DateUtilsCompat {
    private val isoDateFormat get() = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    private val isoMonthFormat get() = SimpleDateFormat("yyyy-MM", Locale.US)
    private val displayMonthFormat get() = SimpleDateFormat("MMM yyyy", Locale.US)
    private val displayMonthFullFormat get() = SimpleDateFormat("MMMM yyyy", Locale.US)
    private val shortMonthFormat get() = SimpleDateFormat("MMM", Locale.US)
    private val displayDateFormat get() = SimpleDateFormat("dd MMM", Locale.US)

    fun todayIso(): String = isoDateFormat.format(Date())

    fun currentMonthKey(): String = isoMonthFormat.format(Date())

    fun monthKeyOf(dateIso: String): String =
        if (dateIso.length >= 7) dateIso.substring(0, 7) else currentMonthKey()

    fun shiftMonth(monthKey: String, delta: Int): String {
        val cal = parseMonthCalendar(monthKey)
        cal.add(Calendar.MONTH, delta)
        return isoMonthFormat.format(cal.time)
    }

    fun monthDisplayShort(monthKey: String): String {
        val cal = parseMonthCalendar(monthKey)
        return displayMonthFormat.format(cal.time)
    }

    fun monthDisplayFull(monthKey: String): String {
        val cal = parseMonthCalendar(monthKey)
        return displayMonthFullFormat.format(cal.time)
    }

    fun shortMonthLabel(monthKey: String): String {
        val cal = parseMonthCalendar(monthKey)
        return shortMonthFormat.format(cal.time)
    }

    fun lastSixMonths(endingAtMonthKey: String): List<String> =
        (5 downTo 0).map { shiftMonth(endingAtMonthKey, -it) }

    fun displayShortDate(dateIso: String): String {
        return try {
            val date = isoDateFormat.parse(dateIso) ?: return dateIso
            displayDateFormat.format(date)
        } catch (_: Exception) {
            dateIso
        }
    }

    fun daysInMonth(monthKey: String): Int =
        parseMonthCalendar(monthKey).getActualMaximum(Calendar.DAY_OF_MONTH)

    /** Returns 0 for Sunday, 1 for Monday, ... 6 for Saturday */
    fun firstDayOfWeekOffset(monthKey: String): Int {
        val cal = parseMonthCalendar(monthKey)
        cal.set(Calendar.DAY_OF_MONTH, 1)
        return cal.get(Calendar.DAY_OF_WEEK) - Calendar.SUNDAY
    }

    fun dateIsoFor(monthKey: String, day: Int): String =
        "$monthKey-${day.toString().padStart(2, '0')}"

    fun dayOfMonth(dateIso: String): Int =
        dateIso.takeLast(2).toIntOrNull() ?: 1

    fun daysRemainingInMonth(monthKey: String): Int {
        val now = Calendar.getInstance()
        val current = currentMonthKey()
        val total = daysInMonth(monthKey)
        return if (monthKey == current) {
            (total - now.get(Calendar.DAY_OF_MONTH) + 1).coerceAtLeast(1)
        } else {
            total
        }
    }

    fun isValidIsoDate(dateIso: String): Boolean {
        if (!Regex("^\\d{4}-\\d{2}-\\d{2}$").matches(dateIso)) return false
        return try {
            val fmt = isoDateFormat.apply { isLenient = false }
            fmt.parse(dateIso) != null
        } catch (_: Exception) {
            false
        }
    }

    private fun parseMonthCalendar(monthKey: String): Calendar {
        val cal = Calendar.getInstance()
        val parts = monthKey.split("-")
        if (parts.size == 2) {
            val year = parts[0].toIntOrNull()
            val month = parts[1].toIntOrNull()
            if (year != null && month != null && month in 1..12) {
                cal.set(Calendar.YEAR, year)
                cal.set(Calendar.MONTH, month - 1)
                cal.set(Calendar.DAY_OF_MONTH, 1)
                cal.set(Calendar.HOUR_OF_DAY, 0)
                cal.set(Calendar.MINUTE, 0)
                cal.set(Calendar.SECOND, 0)
                cal.set(Calendar.MILLISECOND, 0)
                return cal
            }
        }
        cal.set(Calendar.DAY_OF_MONTH, 1)
        return cal
    }
}
