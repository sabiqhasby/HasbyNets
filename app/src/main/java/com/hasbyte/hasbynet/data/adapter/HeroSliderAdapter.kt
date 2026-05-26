package com.hasbyte.hasbynet.data.adapter

import android.net.Uri
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.browser.customtabs.CustomTabsIntent
import androidx.recyclerview.widget.RecyclerView
import coil3.load
import com.hasbyte.hasbynet.data.model.ArticleModel
import com.hasbyte.hasbynet.databinding.ItemHeroSliderBinding

class HeroSliderAdapter(private var articles: List<ArticleModel>) :
    RecyclerView.Adapter<HeroSliderAdapter.SliderViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SliderViewHolder {
        val binding = ItemHeroSliderBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return SliderViewHolder(binding)

    }

    override fun onBindViewHolder(holder: SliderViewHolder, position: Int) {
        holder.bind(articles[position])
    }

    override fun getItemCount(): Int = articles.size

    fun updateData(newArticles: List<ArticleModel>) {
        articles = newArticles
        notifyDataSetChanged()
    }

    class SliderViewHolder(val binding: ItemHeroSliderBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(article: ArticleModel) {
            binding.tvSliderTitle.text = article.title
            val authorName = article.author?.takeIf { it.isNotBlank() } ?: "Unknown"
            binding.tvSliderAuthor.text = "by $authorName"
            binding.ivSliderImage.load(article.urlToImage)

            binding.tvSliderTitle.setOnClickListener {
                val urlTarget = article.url

                if (urlTarget.isNotBlank()) {
                    val context = binding.root.context

                    // Menggunakan Browser untuk membuka URL
                    val openViewUrl = CustomTabsIntent.Builder()
                        .setShowTitle(true)
                        .setShareState(CustomTabsIntent.SHARE_STATE_ON)
                        .setUrlBarHidingEnabled(true)
                        .build()

                    openViewUrl.launchUrl(context, Uri.parse(urlTarget))
                }
            }
        }
    }
}