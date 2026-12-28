package io.github.vollab0.currencyconverter

import org.json.JSONObject
import java.math.BigDecimal
import java.math.MathContext

/** Taux de change : [perUsd] donne la valeur d'un dollar dans chaque monnaie. */
class Rates(private val perUsd: Map<String, BigDecimal>, val fetchedAt: Long) {

    operator fun contains(code: String) = code in perUsd

    /** Convertit [amount], ou renvoie `null` si l'un des deux taux manque. */
    fun convert(amount: BigDecimal, from: String, to: String): BigDecimal? {
        if (from == to) return amount
        val fromRate = perUsd[from] ?: return null
        val toRate = perUsd[to] ?: return null
        return amount.multiply(toRate).divide(fromRate, MathContext.DECIMAL64)
    }

    fun toJson(): String = JSONObject(perUsd.mapValues { it.value.toPlainString() }).toString()

    companion object {
        /** Lit un objet JSON `{"EUR": "0.93", …}` en gardant les monnaies du catalogue. */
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
