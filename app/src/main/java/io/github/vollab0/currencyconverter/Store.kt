package io.github.vollab0.currencyconverter

import android.content.Context
import org.json.JSONObject

/** Tout ce que l'application retient : monnaies choisies, dernier montant, derniers taux. */
class Store(context: Context) {

    private val prefs = context.applicationContext.getSharedPreferences("converter", Context.MODE_PRIVATE)

    /** Codes des monnaies affichées, dans l'ordre. Jamais vide. Voir [updateSelection]. */
    var selected: List<String>
        get() = prefs.getString("selected", null)
            ?.split(',')
            ?.filter { Currencies.find(it) != null }
            ?.takeIf { it.isNotEmpty() }
            ?: Currencies.defaults
        private set(value) = prefs.edit().putString("selected", value.joinToString(",")).apply()

    /** Monnaie dans laquelle le montant est saisi. */
    var active: String
        get() = prefs.getString("active", null).takeIf { it in selected } ?: selected.first()
        set(value) = prefs.edit().putString("active", value).apply()

    /** Montant saisi, au format de [Calculator.expression]. */
    var expression: String
        get() = prefs.getString("expression", null) ?: "100"
        set(value) = prefs.edit().putString("expression", value).apply()

    var rates: Rates?
        get() = prefs.getString("rates", null)?.let { json ->
            runCatching { Rates.fromJson(JSONObject(json), prefs.getLong("fetchedAt", 0)) }.getOrNull()
        }
        set(value) {
            val edit = prefs.edit()
            if (value == null) edit.remove("rates").remove("fetchedAt")
            else edit.putString("rates", value.toJson()).putLong("fetchedAt", value.fetchedAt)
            edit.apply()
        }

    /**
     * Change les monnaies affichées. Si la monnaie de saisie est retirée, le montant est
     * converti dans la première monnaie restante.
     */
    fun updateSelection(codes: List<String>) {
        require(codes.isNotEmpty())
        val previous = active
        if (previous !in codes) {
            val next = codes.first()
            Calculator(expression).value()
                ?.let { rates?.convert(it, previous, next) }
                ?.let { expression = Calculator.toPlain(it, Currencies.decimalsOf(next)) }
            active = next
        }
        selected = codes
    }

    /** Faux quand la dernière mise à jour a échoué. */
    var lastRefreshSucceeded: Boolean
        get() = prefs.getBoolean("refreshOk", true)
        set(value) = prefs.edit().putBoolean("refreshOk", value).apply()

    /** Taux assez récents pour être signalés en vert. */
    fun ratesAreFresh(now: Long = System.currentTimeMillis()): Boolean {
        val fetchedAt = rates?.fetchedAt ?: return false
        return lastRefreshSucceeded && now - fetchedAt < FRESH_FOR_MS
    }

    private companion object {
        const val FRESH_FOR_MS = 2 * 60 * 60 * 1000L
    }
}
