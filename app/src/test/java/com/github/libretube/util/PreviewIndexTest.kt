package com.github.libretube.util

import org.junit.Assert.*
import org.junit.Test

class PreviewIndexTest {
    @Test fun longTimeline() {
        assertEquals(PreviewIndex(432, 0, 0), previewIndex(21_600_000L, 2000, 5, 5))
        assertEquals(PreviewIndex(431, 4, 4), previewIndex(21_599_999L, 2000, 5, 5))
        assertNull(previewIndex(0, 0, 5, 5))
        assertNull(previewIndex(-1, 2000, 5, 5))
        assertNull(previewIndex(Long.MAX_VALUE, 1, 1, 1))
    }
}
