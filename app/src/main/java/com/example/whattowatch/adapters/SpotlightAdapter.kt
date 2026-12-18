package com.example.whattowatch.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.whattowatch.databinding.SpotlightPageBinding
import com.example.whattowatch.response.CatalogItem

internal class SpotlightAdapter<T : CatalogItem>(
    private val slides: List<T>,
    private val open: (T) -> Unit
) : RecyclerView.Adapter<SpotlightAdapter.Holder>() {
    class Holder(val page: SpotlightPageBinding) : RecyclerView.ViewHolder(page.root)

    // Duplicate the last and first slides at opposite ends for continuous swiping.
    override fun getItemCount() = if (slides.size > 1) slides.size + 2 else slides.size

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        Holder(SpotlightPageBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: Holder, position: Int) = with(holder.page) {
        val item = slides[slideNumber(position, slides.size) - 1]
        Glide.with(featureImage)
            .load("https://image.tmdb.org/t/p/w1280${item.backdropPath}")
            .into(featureImage)
        featureTitle.text = item.displayTitle
        featureMeta.text = item.displayMeta()
        root.setOnClickListener { open(item) }
        featureDetails.setOnClickListener { open(item) }
    }
}

internal fun slideNumber(position: Int, count: Int) = when {
    count <= 1 -> count
    position == 0 -> count
    position > count -> 1
    else -> position
}
