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

/** Mise en forme française des montants, des taux et des heures. */
object Formats {

    const val UNAVAILABLE = "—"
    const val DECIMAL_SEPARATOR = ','
    private const val GROUP_SEPARATOR = '\u00A0'

    /** « 3 000 389 », « 115,78 », « 0,0000361 ». */
    fun amount(value: BigDecimal?, decimals: Int): String {
        if (value == null) return UNAVAILABLE
        val rounded = value.setScale(decimals, RoundingMode.HALF_UP)
        if (rounded.signum() == 0 && value.signum() != 0) return significant(value, 3)
        val isWhole = rounded.stripTrailingZeros().scale() <= 0
        return number(rounded, if (isWhole) 0 else decimals, decimals)
    }

    /** Taux unitaire : 3 chiffres significatifs sous 1, davantage au-dessus. */
    fun rate(value: BigDecimal): String = when {
        value >= BigDecimal(1000) -> number(value, 0, 0)
        value >= BigDecimal.ONE -> significant(value, 5)
        else -> significant(value, 3)
    }

    /** Affiche une expression de [Calculator] avec séparateurs et symboles usuels. */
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

    /** « 14:40 », ou « 28/12 14:40 » si ce n'est pas aujourd'hui. */
    fun clock(timestamp: Long, now: Long = System.currentTimeMillis()): String {
        val then = Calendar.getInstance().apply { timeInMillis = timestamp }
        val today = Calendar.getInstance().apply { timeInMillis = now }
        val sameDay = then[Calendar.YEAR] == today[Calendar.YEAR] &&
            then[Calendar.DAY_OF_YEAR] == today[Calendar.DAY_OF_YEAR]
        val pattern = if (sameDay) "HH:mm" else "dd/MM HH:mm"
        return SimpleDateFormat(pattern, Locale.FRANCE).format(Date(timestamp))
    }

    /** « à l'instant », « il y a 16 min », « il y a 3 h », « il y a 2 j ». */
    fun age(timestamp: Long, now: Long = System.currentTimeMillis()): String {
        val minutes = ((now - timestamp) / 60_000).coerceAtLeast(0)
        return when {
            minutes < 1 -> "à l'instant"
            minutes < 60 -> "il y a $minutes min"
            minutes < 24 * 60 -> "il y a ${minutes / 60} h"
            else -> "il y a ${minutes / (24 * 60)} j"
        }
    }

    private fun significant(value: BigDecimal, digits: Int): String {
        val rounded = value.round(MathContext(digits, RoundingMode.HALF_UP)).stripTrailingZeros()
        return number(rounded, 0, rounded.scale().coerceAtLeast(0))
    }

    private fun number(value: BigDecimal, minDecimals: Int, maxDecimals: Int): String {
        val symbols = DecimalFormatSymbols(Locale.FRANCE).apply {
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
