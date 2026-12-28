package com.calcsphere.app.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.math.BigDecimal
import java.math.MathContext
import java.net.HttpURLConnection
import java.net.URL

data class CurrencyRate(val value: BigDecimal, val date: String)

/** Tasas respecto a una única base; cualquier par se obtiene cruzándolas. */
data class ExchangeRates(val rates: Map<String, CurrencyRate>) {
    fun between(source: String, target: String): CurrencyRate? {
        val from = rates[source] ?: return null
        val to = rates[target] ?: return null
        if (from.value.signum() <= 0 || to.value.signum() <= 0) return null
        return CurrencyRate(
            value = to.value.divide(from.value, MathContext(8)),
            date = minOf(from.date, to.date)
        )
    }
}

object ExchangeRateService {
    private const val BASE = "USD"

    suspend fun latest(): ExchangeRates = withContext(Dispatchers.IO) {
        val connection = URL("https://api.frankfurter.dev/v2/rates?base=$BASE").openConnection() as HttpURLConnection
        connection.connectTimeout = 10_000
        connection.readTimeout = 10_000
        connection.setRequestProperty("Accept", "application/json")
        connection.use {
            if (responseCode != HttpURLConnection.HTTP_OK) {
                error("No se pudieron obtener las tasas (HTTP $responseCode)")
            }
            val body = inputStream.bufferedReader().use { it.readText() }
            val json = JSONArray(body)
            ExchangeRates(
                buildMap {
                    for (index in 0 until json.length()) {
                        val row = json.getJSONObject(index)
                        put(
                            row.getString("quote"),
                            CurrencyRate(row.getDouble("rate").toBigDecimal(), row.getString("date"))
                        )
                    }
                }
            )
        }
    }

    private inline fun <T> HttpURLConnection.use(block: HttpURLConnection.() -> T): T =
        try {
            block()
        } finally {
            disconnect()
        }
}
