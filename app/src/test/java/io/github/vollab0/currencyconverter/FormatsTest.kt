package io.github.vollab0.currencyconverter

import org.junit.Test
import java.math.BigDecimal
import kotlin.test.assertEquals

class FormatsTest {

    private fun amount(value: String, decimals: Int = 2) =
        Formats.amount(BigDecimal(value), decimals).replace('\u00A0', ' ')

    private fun rate(value: String) = Formats.rate(BigDecimal(value)).replace('\u00A0', ' ')

    private fun expression(value: String) = Formats.expression(value).replace('\u00A0', ' ')

    @Test fun `montants a la francaise`() {
        assertEquals("115,78", amount("115.779"))
        assertEquals("3 000 389", amount("3000388.9", 0))
        assertEquals("100", amount("100.00"))
        assertEquals("12,50", amount("12.5"))
        assertEquals("−5", amount("-5"))
        assertEquals("0", amount("0"))
    }

    @Test fun `un montant infime ne devient pas zero`() = assertEquals("0,0000361", amount("0.00003612"))

    @Test fun `montant impossible`() = assertEquals("—", Formats.amount(null, 2))

    @Test fun `taux unitaires`() {
        assertEquals("0,936", rate("0.93582"))
        assertEquals("0,0000361", rate("0.0000361111"))
        assertEquals("1,0686", rate("1.06857"))
        assertEquals("27 692", rate("27691.9"))
        assertEquals("1", rate("1"))
    }

    @Test fun `expression lisible`() {
        assertEquals("0", expression(""))
        assertEquals("1 234 567,8", expression("1234567.8"))
        assertEquals("12,5 × 3 +", expression("12.5*3+"))
        assertEquals("−5 − 2 ÷ 4", expression("-5-2/4"))
        assertEquals("12,", expression("12."))
    }

    @Test fun `anciennete des taux`() {
        val minute = 60_000L
        assertEquals("à l'instant", Formats.age(0, 30_000))
        assertEquals("il y a 16 min", Formats.age(0, 16 * minute))
        assertEquals("il y a 3 h", Formats.age(0, 200 * minute))
        assertEquals("il y a 2 j", Formats.age(0, 50 * 60 * minute))
    }
}
