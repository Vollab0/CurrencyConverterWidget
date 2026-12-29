package io.github.vollab0.currencyconverter

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/** English formatting of amounts, rates and times. */
object Formats {

    const val UNAVAILABLE = "—"
    const val DECIMAL_SEPARATOR = '.'
    private const val GROUP_SEPARATOR = ','

    /** "3,000,389", "115.78", "0.0000361". */
    fun amount(value: BigDecimal?, decimals: Int): String {
        if (value == null) return UNAVAILABLE
        val rounded = value.setScale(decimals, RoundingMode.HALF_UP)
        if (rounded.signum() == 0 && value.signum() != 0) return significant(value, 3)
        val isWhole = rounded.stripTrailingZeros().scale() <= 0
        return number(rounded, if (isWhole) 0 else decimals, decimals)
    }

    /** Unit rate: 3 significant digits below 1, more above. */
    fun rate(value: BigDecimal): String = when {
        value >= BigDecimal(1000) -> number(value, 0, 0)
        value >= BigDecimal.ONE -> significant(value, 5)
        else -> significant(value, 3)
    }

    /** Displays a [Calculator] expression with the usual separators and symbols. */
    fun expression(expression: String): String {
        if (expression.isEmpty()) return "0"
        val output = StringBuilder()
        val digits = StringBuilder()
        fun flush() {
            if (digits.isEmpty()) return
            val whole = digits.takeWhile { it != '.' }.toString()
            output.append(whole.reversed().chunked(3).joinToString(GROUP_SEPARATOR.toString()).reversed())
            output.append(digits.substring(whole.length).replace('.', DECIMAL_SEPARATOR))
            digits.clear()
        }
        expression.forEachIndexed { index, char ->
            if (char.isDigit() || char == '.') {
                digits.append(char)
            } else {
                flush()
                val symbol = when (char) { '*' -> '×'; '/' -> '÷'; '-' -> '−'; else -> char }
                if (index == 0) output.append(symbol) else output.append(' ').append(symbol).append(' ')
            }
        }
        flush()
        return output.toString().trimEnd()
    }

    /** "14:40", or "Dec 28, 14:40" if it is not today. */
    fun clock(timestamp: Long, now: Long = System.currentTimeMillis()): String {
        val then = Calendar.getInstance().apply { timeInMillis = timestamp }
        val today = Calendar.getInstance().apply { timeInMillis = now }
        val sameDay = then[Calendar.YEAR] == today[Calendar.YEAR] &&
            then[Calendar.DAY_OF_YEAR] == today[Calendar.DAY_OF_YEAR]
        val pattern = if (sameDay) "HH:mm" else "MMM d, HH:mm"
        return SimpleDateFormat(pattern, Locale.US).format(Date(timestamp))
    }

    /** "just now", "16 min ago", "3 h ago", "2 d ago". */
    fun age(timestamp: Long, now: Long = System.currentTimeMillis()): String {
        val minutes = ((now - timestamp) / 60_000).coerceAtLeast(0)
        return when {
            minutes < 1 -> "just now"
            minutes < 60 -> "$minutes min ago"
            minutes < 24 * 60 -> "${minutes / 60} h ago"
            else -> "${minutes / (24 * 60)} d ago"
        }
    }

    private fun significant(value: BigDecimal, digits: Int): String {
        val rounded = value.round(MathContext(digits, RoundingMode.HALF_UP)).stripTrailingZeros()
        return number(rounded, 0, rounded.scale().coerceAtLeast(0))
    }

    private fun number(value: BigDecimal, minDecimals: Int, maxDecimals: Int): String {
        val symbols = DecimalFormatSymbols(Locale.US).apply {
            groupingSeparator = GROUP_SEPARATOR
            decimalSeparator = DECIMAL_SEPARATOR
            minusSign = '−'
        }
        return DecimalFormat("#,##0", symbols).apply {
            minimumFractionDigits = minDecimals
            maximumFractionDigits = maxDecimals
            roundingMode = RoundingMode.HALF_UP
        }.format(value)
    }
}
