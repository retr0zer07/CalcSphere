package com.calcsphere.app.data

import android.content.Context
import java.math.BigDecimal

class AppPreferences(context: Context) {
    private val preferences = context.getSharedPreferences("calc_sphere", Context.MODE_PRIVATE)

    var startTool: ToolId
        get() = ToolId.fromStorage(preferences.getString("start_tool", ToolId.CALCULATOR.name).orEmpty())
        set(value) = preferences.edit().putString("start_tool", value.name).apply()

    var decimalPlaces: Int
        get() = preferences.getInt("decimal_places", 8)
        set(value) = preferences.edit().putInt("decimal_places", value.coerceIn(0, 12)).apply()

    var grouping: Boolean
        get() = preferences.getBoolean("grouping", true)
        set(value) = preferences.edit().putBoolean("grouping", value).apply()

    var scientific: Boolean
        get() = preferences.getBoolean("scientific", false)
        set(value) = preferences.edit().putBoolean("scientific", value).apply()

    var keepScreenOn: Boolean
        get() = preferences.getBoolean("keep_screen_on", false)
        set(value) = preferences.edit().putBoolean("keep_screen_on", value).apply()

    var darkTheme: Boolean
        get() = preferences.getBoolean("dark_theme", false)
        set(value) = preferences.edit().putBoolean("dark_theme", value).apply()

    var accentColor: Int
        get() = preferences.getInt("accent_color", 0)
        set(value) = preferences.edit().putInt("accent_color", value.coerceIn(0, 3)).apply()

    var exchangeRate: BigDecimal
        get() = preferences.getString("exchange_rate", "1")?.toBigDecimalOrNull() ?: BigDecimal.ONE
        set(value) = preferences.edit().putString("exchange_rate", value.toPlainString()).apply()

    var sourceCurrency: String
        get() = preferences.getString("source_currency", "USD").orEmpty()
        set(value) = preferences.edit().putString("source_currency", value).apply()

    var targetCurrency: String
        get() = preferences.getString("target_currency", "EUR").orEmpty()
        set(value) = preferences.edit().putString("target_currency", value).apply()

    fun history(tool: ToolId): List<HistoryItem> {
        val encoded = preferences.getString("history_${tool.name}", "").orEmpty()
        if (encoded.isBlank()) return emptyList()
        return encoded.split("␞").mapNotNull { row ->
            val parts = row.split("␟")
            if (parts.size != 5) return@mapNotNull null
            runCatching {
                HistoryItem(
                    id = parts[0].toLong(),
                    tool = ToolId.fromStorage(parts[1]),
                    expression = parts[2].replace("\\x1e", "␞").replace("\\x1f", "␟"),
                    result = parts[3].replace("\\x1e", "␞").replace("\\x1f", "␟"),
                    createdAt = parts[4].toLong()
                )
            }.getOrNull()
        }
    }

    fun saveHistory(tool: ToolId, items: List<HistoryItem>) {
        val encoded = items.take(100).joinToString("␞") { item ->
            listOf(
                item.id.toString(),
                item.tool.name,
                item.expression.replace("␞", "\\x1e").replace("␟", "\\x1f"),
                item.result.replace("␞", "\\x1e").replace("␟", "\\x1f"),
                item.createdAt.toString()
            ).joinToString("␟")
        }
        preferences.edit().putString("history_${tool.name}", encoded).apply()
    }
}
