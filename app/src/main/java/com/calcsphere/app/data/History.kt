package com.calcsphere.app.data

object HistoryCodec {
    private const val ROW = "␞"
    private const val FIELD = "␟"
    private const val LEGACY_FIELDS = 5
    private const val FIELDS = 7

    fun encode(items: List<HistoryItem>): String = items.joinToString(ROW) { item ->
        listOf(
            item.id.toString(),
            item.tool.name,
            escape(item.expression),
            escape(item.result),
            item.createdAt.toString(),
            escape(item.title),
            item.pinned.toString()
        ).joinToString(FIELD)
    }

    fun decode(encoded: String): List<HistoryItem> {
        if (encoded.isBlank()) return emptyList()
        return encoded.split(ROW).mapNotNull { row ->
            val parts = row.split(FIELD)
            // Las versiones anteriores a los títulos y fijados guardaban solo cinco campos.
            if (parts.size != LEGACY_FIELDS && parts.size != FIELDS) return@mapNotNull null
            runCatching {
                HistoryItem(
                    id = parts[0].toLong(),
                    tool = ToolId.fromStorage(parts[1]),
                    expression = unescape(parts[2]),
                    result = unescape(parts[3]),
                    createdAt = parts[4].toLong(),
                    title = parts.getOrNull(5)?.let(::unescape).orEmpty(),
                    pinned = parts.getOrNull(6).toBoolean()
                )
            }.getOrNull()
        }
    }

    private fun escape(text: String) = text.replace(ROW, "\\x1e").replace(FIELD, "\\x1f")

    private fun unescape(text: String) = text.replace("\\x1e", ROW).replace("\\x1f", FIELD)
}

object HistoryRules {
    const val MAX_UNPINNED = 100

    fun add(
        items: List<HistoryItem>,
        tool: ToolId,
        expression: String,
        result: String,
        now: Long = System.currentTimeMillis()
    ): List<HistoryItem> {
        // El id es la clave de la lista en pantalla: no puede repetirse dentro del mismo milisegundo.
        val id = maxOf(now, (items.maxOfOrNull { it.id } ?: 0L) + 1)
        return arrange(items + HistoryItem(id, tool, expression, result, now))
    }

    fun togglePinned(items: List<HistoryItem>, id: Long): List<HistoryItem> =
        arrange(items.map { if (it.id == id) it.copy(pinned = !it.pinned) else it })

    fun rename(items: List<HistoryItem>, id: Long, title: String): List<HistoryItem> =
        items.map { if (it.id == id) it.copy(title = title.trim()) else it }

    fun clear(items: List<HistoryItem>, includePinned: Boolean): List<HistoryItem> =
        if (includePinned) emptyList() else items.filter { it.pinned }

    private fun arrange(items: List<HistoryItem>): List<HistoryItem> {
        val (pinned, others) = items.sortedByDescending { it.id }.partition { it.pinned }
        return pinned + others.take(MAX_UNPINNED)
    }
}
