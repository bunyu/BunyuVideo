package com.github.libretube.ui.models

import com.github.libretube.api.obj.StreamItem
import com.github.libretube.api.obj.WatchHistoryEntry
import com.github.libretube.api.obj.WatchHistoryEntryMetadata
import org.junit.Assert.assertEquals
import org.junit.Test

class HomeCardsTest {
    private fun entry(id: String, position: Long? = 1000, done: Boolean = false) =
        WatchHistoryEntry(WatchHistoryEntryMetadata(id, 0L, done, position), StreamItem(url = id))

    @Test fun recentDistinctUnfinishedVideosOnly() {
        val history = listOf(entry("done", done = true), entry("new", null), entry("a"),
            entry("a"), entry("zero", 0), entry("b"), entry("c"))
        assertEquals(listOf("a", "b"), resumeCards(history).map { it.url })
        assertEquals(0, resumeCards(history.take(2)).size)
        assertEquals(1, resumeCards(history.take(3)).size)
    }
}
