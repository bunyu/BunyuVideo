package com.github.libretube.util

internal data class PreviewIndex(val page: Int, val x: Int, val y: Int)

internal fun previewIndex(position: Long, interval: Long, columns: Int, rows: Int): PreviewIndex? {
    if (position < 0 || interval <= 0 || columns <= 0 || rows <= 0) return null
    val frame = position / interval
    val row = frame / columns
    val page = row / rows
    if (page > Int.MAX_VALUE) return null
    return PreviewIndex(page.toInt(), (frame % columns).toInt(), (row % rows).toInt())
}
