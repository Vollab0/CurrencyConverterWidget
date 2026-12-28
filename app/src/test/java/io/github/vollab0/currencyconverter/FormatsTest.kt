package io.github.vollab0.currencyconverter

import org.junit.Test
import java.math.BigDecimal
import kotlin.test.assertEquals

class FormatsTest {

    private fun amount(value: String, decimals: Int = 2) =
        Formats.amount(BigDecimal(value), decimals)

    private fun rate(value: String) = Formats.rate(BigDecimal(value))

    private fun expression(value: String) = Formats.expression(value)

    @Test fun `amounts in English format`() {
        assertEquals("115.78", amount("115.779"))
        assertEquals("3,000,389", amount("3000388.9", 0))
        assertEquals("100", amount("100.00"))
        assertEquals("12.50", amount("12.5"))
        assertEquals("−5", amount("-5"))
        assertEquals("0", amount("0"))
    }

    @Test fun `a tiny amount does not become zero`() = assertEquals("0.0000361", amount("0.00003612"))

    @Test fun `impossible amount`() = assertEquals("—", Formats.amount(null, 2))

    @Test fun `unit rates`() {
        assertEquals("0.936", rate("0.93582"))
        assertEquals("0.0000361", rate("0.0000361111"))
        assertEquals("1.0686", rate("1.06857"))
        assertEquals("27,692", rate("27691.9"))
        assertEquals("1", rate("1"))
    }

    @Test fun `readable expression`() {
        assertEquals("0", expression(""))
        assertEquals("1,234,567.8", expression("1234567.8"))
        assertEquals("12.5 × 3 +", expression("12.5*3+"))
        assertEquals("−5 − 2 ÷ 4", expression("-5-2/4"))
        assertEquals("12.", expression("12."))
    }

    @Test fun `age of the rates`() {
        val minute = 60_000L
        assertEquals("just now", Formats.age(0, 30_000))
        assertEquals("16 min ago", Formats.age(0, 16 * minute))
        assertEquals("3 h ago", Formats.age(0, 200 * minute))
        assertEquals("2 d ago", Formats.age(0, 50 * 60 * minute))
    }
}
