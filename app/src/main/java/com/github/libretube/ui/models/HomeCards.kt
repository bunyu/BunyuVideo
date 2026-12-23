package com.github.libretube.ui.models

import com.github.libretube.api.obj.StreamItem
import com.github.libretube.api.obj.WatchHistoryEntry

internal fun resumeCards(history: List<WatchHistoryEntry>): List<StreamItem> =
    history.asSequence()
        .filter { !it.metadata.finished && (it.metadata.positionMillis ?: 0L) > 0L }
        .distinctBy { it.metadata.videoId }
        .take(2)
        .map { it.video }
        .toList()
