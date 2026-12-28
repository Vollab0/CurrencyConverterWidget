package io.github.vollab0.currencyconverter

import org.junit.Test
import java.math.BigDecimal
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class CalculatorTest {

    /** Replays a sequence of keys: digits, `.`, operators, `=`, `C` and `<`. */
    private fun type(keys: String, from: Calculator = Calculator()): Calculator {
        for (key in keys) when (key) {
            in '0'..'9' -> from.digits(key.toString())
            '.' -> from.decimalPoint()
            '=' -> from.evaluate(2)
            'C' -> from.clear()
            '<' -> from.backspace()
            else -> from.operator(key)
        }
        return from
    }

    private fun assertValue(expected: String, calculator: Calculator) =
        assertEquals(0, BigDecimal(expected).compareTo(calculator.value()), "got ${calculator.value()}")

    @Test fun `enters an amount`() = assertEquals("108.35", type("108.35").expression)

    @Test fun `ignores a second decimal point`() = assertEquals("1.25", type("1.2.5").expression)

    @Test fun `a lone decimal point starts with zero`() = assertEquals("0.5", type(".5").expression)

    @Test fun `drops leading zeros`() {
        assertEquals("5", type("05").expression)
        assertEquals("0", Calculator().apply { digits("000") }.expression)
    }

    @Test fun `the 000 key multiplies by a thousand`() =
        assertEquals("5000", type("5").apply { digits("000") }.expression)

    @Test fun `respects operator precedence`() {
        assertValue("14", type("2+3*4"))
        assertValue("7", type("10-6/2"))
        assertValue("6", type("2*3"))
        assertValue("1", type("8/4/2"))
        assertValue("5", type("10-3-2"))
    }

    @Test fun `ignores a pending operator`() = assertValue("12", type("12+"))

    @Test fun `the last operator replaces the previous one`() = assertEquals("12*", type("12+*").expression)

    @Test fun `dividing by zero does not crash`() {
        assertNull(type("5/0").value())
        assertEquals("5/0", type("5/0=").expression)
    }

    @Test fun `equals shows the result then typing replaces it`() {
        val calculator = type("10/4=")
        assertEquals("2.5", calculator.expression)
        assertTrue(calculator.replaceOnInput)
        assertEquals("7", type("7", calculator).expression)
    }

    @Test fun `a calculation can continue after equals`() = assertValue("8", type("2+3=+3"))

    @Test fun `a negative result stays usable`() {
        assertEquals("-5", type("5-10=").expression)
        assertValue("-3", type("5-10=+2"))
    }

    @Test fun `deleting removes one character or everything`() {
        assertEquals("12", type("123<").expression)
        assertEquals("", type("123C").expression)
        assertValue("0", type("123C"))
    }

    @Test fun `a restored amount can be replaced or edited`() {
        assertEquals("9", type("9", Calculator("108.35")).expression)
        assertEquals("108.3", type("<", Calculator("108.35")).expression)
        assertValue("216.7", type("*2", Calculator("108.35")))
    }

    @Test fun `rounds to the decimals of the currency`() {
        assertEquals("3000389", Calculator.toPlain(BigDecimal("3000388.96"), 0))
        assertEquals("115.78", Calculator.toPlain(BigDecimal("115.7799"), 2))
        assertEquals("100", Calculator.toPlain(BigDecimal("100.00"), 2))
        assertEquals("0.00003612", Calculator.toPlain(BigDecimal("0.0000361234"), 2))
        assertEquals("0", Calculator.toPlain(BigDecimal.ZERO, 2))
    }
}
