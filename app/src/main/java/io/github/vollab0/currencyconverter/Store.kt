package io.github.vollab0.currencyconverter

import android.content.Context
import org.json.JSONObject

/** Everything the app remembers: chosen currencies, last amount, last rates. */
class Store(context: Context) {

    private val prefs = context.applicationContext.getSharedPreferences("converter", Context.MODE_PRIVATE)

    /** Codes of the displayed currencies, in order. Never empty. See [updateSelection]. */
    var selected: List<String>
        get() = prefs.getString("selected", null)
            ?.split(',')
            ?.filter { Currencies.find(it) != null }
            ?.takeIf { it.isNotEmpty() }
            ?: Currencies.defaults
        private set(value) = prefs.edit().putString("selected", value.joinToString(",")).apply()

    /** Currency in which the amount is entered. */
    var active: String
        get() = prefs.getString("active", null).takeIf { it in selected } ?: selected.first()
        set(value) = prefs.edit().putString("active", value).apply()

    /** Entered amount, in the [Calculator.expression] format. */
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
     * Changes the displayed currencies. If the input currency is removed, the amount is
     * converted into the first remaining one.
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

    /** False when the last update failed. */
    var lastRefreshSucceeded: Boolean
        get() = prefs.getBoolean("refreshOk", true)
        set(value) = prefs.edit().putBoolean("refreshOk", value).apply()

    /** Whether the rates are recent enough for the green dot. */
    fun ratesAreFresh(now: Long = System.currentTimeMillis()): Boolean {
        val fetchedAt = rates?.fetchedAt ?: return false
        return lastRefreshSucceeded && now - fetchedAt < FRESH_FOR_MS
    }

    private companion object {
        const val FRESH_FOR_MS = 2 * 60 * 60 * 1000L
    }
}
