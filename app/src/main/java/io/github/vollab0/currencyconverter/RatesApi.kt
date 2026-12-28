package io.github.vollab0.currencyconverter

import android.content.Context
import android.util.Log
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.Executors

/** Récupère les taux sur l'API publique de Coinbase (gratuite, sans clé). */
object RatesApi {

    private const val ENDPOINT = "https://api.coinbase.com/v2/exchange-rates?currency=USD"
    private const val TIMEOUT_MS = 8_000
    private val executor = Executors.newSingleThreadExecutor()

    /** Met à jour les taux en arrière-plan puis appelle [onDone] depuis ce même thread. */
    fun refresh(context: Context, onDone: (success: Boolean) -> Unit) {
        val store = Store(context)
        executor.execute {
            val rates = runCatching { fetch() }
                .onFailure { Log.w("RatesApi", "Mise à jour des taux impossible", it) }
                .getOrNull()
            if (rates != null) store.rates = rates
            store.lastRefreshSucceeded = rates != null
            onDone(rates != null)
        }
    }

    private fun fetch(): Rates {
        val connection = URL(ENDPOINT).openConnection() as HttpURLConnection
        try {
            connection.connectTimeout = TIMEOUT_MS
            connection.readTimeout = TIMEOUT_MS
            connection.setRequestProperty("Accept", "application/json")
            check(connection.responseCode == 200) { "HTTP ${connection.responseCode}" }
            val body = connection.inputStream.bufferedReader().use { it.readText() }
            return parse(body, System.currentTimeMillis())
        } finally {
            connection.disconnect()
        }
    }

    internal fun parse(body: String, fetchedAt: Long): Rates {
        val data = JSONObject(body).getJSONObject("data")
        check(data.getString("currency") == "USD") { "Base inattendue" }
        val rates = Rates.fromJson(data.getJSONObject("rates"), fetchedAt)
        check("USD" in rates && "EUR" in rates) { "Réponse incomplète" }
        return rates
    }
}
