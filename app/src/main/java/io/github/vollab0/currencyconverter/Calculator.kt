package io.github.vollab0.currencyconverter

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode

/**
 * Keypad input: a number or a small calculation (`12.5*3+4`).
 *
 * [expression] always uses `.` as the decimal point and `+ - * /` as operators.
 * [Formats] handles how it is displayed.
 *
 * When [replaceOnInput] is true, the next digit replaces the displayed amount.
 */
class Calculator(expression: String = "", var replaceOnInput: Boolean = true) {

    var expression: String = expression
        private set

    fun digits(digits: String) {
        startOverIfNeeded()
        for (digit in digits) {
            val number = currentNumber()
            if (number.count { it.isDigit() } >= MAX_DIGITS) return
            // No useless leading zeros: "05" becomes "5" and "000" becomes "0".
            if (number == "0") expression = expression.dropLast(1)
            expression += digit
        }
    }

    fun decimalPoint() {
        startOverIfNeeded()
        val number = currentNumber()
        if ('.' in number) return
        expression += if (number.isEmpty()) "0." else "."
    }

    fun operator(symbol: Char) {
        require(symbol in OPERATORS)
        replaceOnInput = false
        if (expression.isEmpty() || expression == "-") return
        val base = expression.trimEnd('.')
        expression = (if (base.last() in OPERATORS) base.dropLast(1) else base) + symbol
    }

    fun backspace() {
        replaceOnInput = false
        expression = expression.dropLast(1)
        if (expression == "-") expression = ""
    }

    fun clear() {
        expression = ""
        replaceOnInput = false
    }

    /** Replaces the calculation with its result. An impossible one (÷ 0) is left as is. */
    fun evaluate(decimals: Int) {
        val result = value() ?: return
        if (expression.isNotEmpty()) set(result, decimals)
    }

    fun set(value: BigDecimal, decimals: Int) {
        expression = toPlain(value, decimals)
        replaceOnInput = true
    }

    /** Current value; 0 if nothing is entered, `null` if the calculation is impossible. */
    fun value(): BigDecimal? = evaluateExpression(expression)

    private fun startOverIfNeeded() {
        if (replaceOnInput) expression = ""
        replaceOnInput = false
    }

    private fun currentNumber(): String = expression.takeLastWhile { it.isDigit() || it == '.' }

    companion object {
        const val OPERATORS = "+-*/"
        private const val MAX_DIGITS = 15

        /** Rounds to the usual decimals, or to 4 significant digits if the amount is tiny. */
        fun toPlain(value: BigDecimal, decimals: Int): String {
            var rounded = value.setScale(decimals, RoundingMode.HALF_UP)
            if (rounded.signum() == 0 && value.signum() != 0) {
                rounded = value.round(MathContext(4, RoundingMode.HALF_UP))
            }
            if (rounded.signum() == 0) return "0"
            return if (rounded.scale() > 0) {
                rounded.stripTrailingZeros().let { if (it.scale() < 0) it.setScale(0) else it }.toPlainString()
            } else {
                rounded.toPlainString()
            }
        }

        internal fun evaluateExpression(expression: String): BigDecimal? {
            val text = expression.trimEnd('+', '-', '*', '/')
            if (text.isEmpty()) return BigDecimal.ZERO

            // A sum of terms; × and ÷ apply directly to the current term.
            var sum = BigDecimal.ZERO
            var term = BigDecimal.ZERO
            var operator = '+'
            var index = 0
            while (index < text.length) {
                val start = index
                if (index == 0 && text[0] == '-') index++
                while (index < text.length && text[index] !in OPERATORS) index++
                val number = text.substring(start, index).toBigDecimalOrNull() ?: return null
                when (operator) {
                    '+' -> { sum += term; term = number }
                    '-' -> { sum += term; term = number.negate() }
                    '*' -> term = term.multiply(number, MathContext.DECIMAL64)
                    '/' -> {
                        if (number.signum() == 0) return null
                        term = term.divide(number, MathContext.DECIMAL64)
                    }
                }
                if (index < text.length) operator = text[index]
                index++
            }
            return sum + term
        }
    }
}
