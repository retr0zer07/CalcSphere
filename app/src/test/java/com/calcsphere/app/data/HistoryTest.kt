package com.calcsphere.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class HistoryTest {
    private fun item(id: Long, pinned: Boolean = false) =
        HistoryItem(id, ToolId.CALCULATOR, "$id+1", "${id + 1}", id, pinned = pinned)

    @Test
    fun `reads history saved before titles and pins existed`() {
        val legacy = "7␟CALCULATOR␟1+2␟3␟99␞8␟CALCULATOR␟2×2␟4␟100"

        assertEquals(
            listOf(
                HistoryItem(7, ToolId.CALCULATOR, "1+2", "3", 99),
                HistoryItem(8, ToolId.CALCULATOR, "2×2", "4", 100)
            ),
            HistoryCodec.decode(legacy)
        )
    }

    @Test
    fun `round trips titles containing separators`() {
        val items = listOf(item(1, pinned = true).copy(title = "Luz ␟ agua ␞ gas"), item(2))

        assertEquals(items, HistoryCodec.decode(HistoryCodec.encode(items)))
    }

    @Test
    fun `pinned items stay first and survive the size limit`() {
        val full = listOf(item(1, pinned = true)) + (2L..101L).map { item(it) }

        val updated = HistoryRules.add(full, ToolId.CALCULATOR, "5+5", "10", now = 500)

        assertEquals(HistoryRules.MAX_UNPINNED + 1, updated.size)
        assertEquals(listOf(1L, 500L, 101L), updated.take(3).map { it.id })
        assertNull(updated.find { it.id == 2L })
    }

    @Test
    fun `ids stay unique within the same millisecond`() {
        val first = HistoryRules.add(emptyList(), ToolId.VAT, "a", "b", now = 10)
        val second = HistoryRules.add(first, ToolId.VAT, "a", "b", now = 10)

        assertEquals(2, second.map { it.id }.distinct().size)
    }

    @Test
    fun `clearing keeps pinned items unless requested`() {
        val items = HistoryRules.togglePinned(listOf(item(2), item(1)), 1)

        assertEquals(listOf(1L), HistoryRules.clear(items, includePinned = false).map { it.id })
        assertTrue(HistoryRules.clear(items, includePinned = true).isEmpty())
    }
}
