package com.github.libretube.ui.adapters

import android.view.ViewGroup
import android.widget.Button
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.RecyclerView
import com.github.libretube.R
import com.github.libretube.api.MediaServiceRepository
import com.github.libretube.api.TrendingCategory
import com.github.libretube.api.obj.StreamItem
import kotlinx.coroutines.*

fun TrendingCategory.moreQuery(region: String): String {
    val topic = when (this) {
        TrendingCategory.MUSIC -> "nhạc Việt MV mới"
        TrendingCategory.REALITY -> "show thực tế Việt Nam tập mới"
        TrendingCategory.NEWS -> "tin tức Việt Nam hôm nay"
        else -> "Việt Nam $name"
    }
    return if (region.equals("VN", true)) topic else "$region $name videos"
}

// Related streams and kiosk feeds expose a single batch. Continue with topic search on demand.
class MoreVideos(private val cards: VideoCardsAdapter) : RecyclerView.Adapter<MoreVideos.Holder>() {
    class Holder(val button: Button) : RecyclerView.ViewHolder(button)
    private var initial = emptyList<StreamItem>()
    private var query = ""
    private var next: String? = null
    private var owner: LifecycleOwner? = null
    private var job: Job? = null
    private var label = R.string.more_videos
    private var visible = false
    private var videos = emptyList<StreamItem>()

    fun reset(lifecycle: LifecycleOwner, items: List<StreamItem>, topic: String) {
        if (owner === lifecycle && query == topic && initial == items) return
        job?.cancel()
        owner = lifecycle
        query = topic
        initial = items
        videos = items
        next = null
        label = R.string.more_videos
        visible = topic.isNotBlank() && items.isNotEmpty()
        cards.submitList(items)
        notifyDataSetChanged()
    }

    override fun getItemCount() = if (visible) 1 else 0
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        Holder(Button(parent.context).apply {
            layoutParams = RecyclerView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        })

    override fun onBindViewHolder(holder: Holder, position: Int) {
        holder.button.setText(label)
        holder.button.isEnabled = label != R.string.loading_videos
        holder.button.setOnClickListener {
            if (job?.isActive == true) return@setOnClickListener
            job = owner?.lifecycleScope?.launch {
                label = R.string.loading_videos
                notifyItemChanged(0)
                val topic = query
                try {
                    // The first search page can overlap the entire initial feed.
                    for (attempt in 1..3) {
                        val cursor = next
                        val page = withContext(Dispatchers.IO) {
                            val api = MediaServiceRepository.instance
                            if (cursor == null) api.getSearchResults(topic, "videos")
                            else api.getSearchResultsNextPage(topic, "videos", cursor)
                        }
                        next = page.nextpage?.takeIf { it.isNotBlank() && it != cursor }
                        visible = next != null
                        val seen = videos.mapTo(mutableSetOf()) { it.url }
                        val extra = page.items.filter {
                            it.type == StreamItem.TYPE_STREAM && it.isShort != true && seen.add(it.url)
                        }.map { it.toStreamItem() }
                        if (extra.isNotEmpty()) {
                            videos = videos + extra
                            cards.submitList(videos)
                            break
                        }
                        if (!visible) break
                    }
                    label = R.string.more_videos
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (_: Exception) {
                    label = R.string.retry
                }
                notifyDataSetChanged()
            }
        }
    }
}
