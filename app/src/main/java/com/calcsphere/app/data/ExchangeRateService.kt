package com.calcsphere.app.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.math.BigDecimal
import java.net.HttpURLConnection
import java.net.URL

data class ExchangeRates(
    val base: String,
    val date: String,
    val rates: Map<String, BigDecimal>
)

object ExchangeRateService {
    suspend fun latest(base: String): ExchangeRates = withContext(Dispatchers.IO) {
        val connection = URL("https://api.frankfurter.dev/v1/latest?from=$base").openConnection() as HttpURLConnection
        connection.connectTimeout = 10_000
        connection.readTimeout = 10_000
        connection.setRequestProperty("Accept", "application/json")
        connection.use {
            if (responseCode != HttpURLConnection.HTTP_OK) {
                error("No se pudieron obtener las tasas (HTTP $responseCode)")
            }
            val body = inputStream.bufferedReader().use { it.readText() }
            val json = JSONObject(body)
            val ratesJson = json.getJSONObject("rates")
            val rates = buildMap {
                ratesJson.keys().forEach { currency ->
                    put(currency, ratesJson.getDouble(currency).toBigDecimal())
                }
                put(base, BigDecimal.ONE)
            }
            ExchangeRates(
                base = json.getString("base"),
                date = json.getString("date"),
                rates = rates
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
