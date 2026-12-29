package io.github.vollab0.currencyconverter

import org.junit.Test
import java.math.BigDecimal
import kotlin.test.assertEquals
import kotlin.test.assertNull

class RatesTest {

    private val rates = Rates(
        mapOf("USD" to BigDecimal.ONE, "EUR" to BigDecimal("0.8"), "VND" to BigDecimal("25000")),
        fetchedAt = 0
    )

    private fun convert(amount: String, from: String, to: String) =
        rates.convert(BigDecimal(amount), from, to)?.stripTrailingZeros()?.toPlainString()

    @Test fun `converts through the dollar`() {
        assertEquals("125", convert("100", "EUR", "USD"))
        assertEquals("80", convert("100", "USD", "EUR"))
        assertEquals("3125000", convert("100", "EUR", "VND"))
        assertEquals("32", convert("1000000", "VND", "EUR"))
    }

    @Test fun `a currency without a rate gives nothing`() = assertNull(convert("1", "EUR", "XYZ"))

    @Test fun `the input currency stays visible on a small widget`() {
        val codes = listOf("EUR", "USD", "VND", "THB")
        assertEquals(listOf("EUR", "USD"), ConverterWidget.visibleCodes(codes, "EUR", 2))
        assertEquals(listOf("EUR", "THB"), ConverterWidget.visibleCodes(codes, "THB", 2))
        assertEquals(listOf("THB"), ConverterWidget.visibleCodes(codes, "THB", 1))
    }
}
