package io.github.vollab0.currencyconverter

import org.json.JSONObject
import java.math.BigDecimal
import java.math.MathContext

/** Exchange rates: [perUsd] holds the value of one dollar in each currency. */
class Rates(private val perUsd: Map<String, BigDecimal>, val fetchedAt: Long) {

    operator fun contains(code: String) = code in perUsd

    /** Converts [amount], or returns `null` if either rate is missing. */
    fun convert(amount: BigDecimal, from: String, to: String): BigDecimal? {
        if (from == to) return amount
        val fromRate = perUsd[from] ?: return null
        val toRate = perUsd[to] ?: return null
        return amount.multiply(toRate).divide(fromRate, MathContext.DECIMAL64)
    }

    fun toJson(): String = JSONObject(perUsd.mapValues { it.value.toPlainString() }).toString()

    companion object {
        /** Reads a JSON object `{"EUR": "0.93", …}`, keeping the currencies in the catalogue. */
        fun fromJson(json: JSONObject, fetchedAt: Long): Rates {
            val rates = Currencies.all.mapNotNull { currency ->
                json.optString(currency.code).toBigDecimalOrNull()
                    ?.takeIf { it.signum() > 0 }
                    ?.let { currency.code to it }
            }
            return Rates(rates.toMap(), fetchedAt)
        }
    }
}
