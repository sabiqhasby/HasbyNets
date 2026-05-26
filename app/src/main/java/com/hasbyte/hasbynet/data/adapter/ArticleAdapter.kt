package com.hasbyte.hasbynet.data.adapter

import android.net.Uri
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.browser.customtabs.CustomTabsIntent
import androidx.recyclerview.widget.RecyclerView
import com.hasbyte.hasbynet.data.model.ArticleModel
import com.hasbyte.hasbynet.databinding.ItemListArticleBinding
import com.hasbyte.hasbynet.utils.FormatDateID
import coil3.load


class ArticleAdapter(private var articles: List<ArticleModel>) :
    RecyclerView.Adapter<ArticleAdapter.ArticleViewHolder>() {
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ArticleViewHolder {
        val binding = ItemListArticleBinding.inflate(
            LayoutInflater.from(parent.context),
            parent, false)
        return ArticleViewHolder(binding)
    }

    override fun onBindViewHolder(
        holder: ArticleViewHolder,
        position: Int
    ) {
        holder.bind(articles[position])
    }

    override fun getItemCount() = articles.size

    fun updateData(newArticles: List<ArticleModel>) {
        articles = newArticles
        notifyDataSetChanged() // Atau gunakan DiffUtil agar lebih efisien
    }
    class ArticleViewHolder(val binding: ItemListArticleBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(article: ArticleModel) {
            binding.tvTitle.text = article.title
            binding.tvDescription.text = article.description
            binding.tvAuthor.text = article.author?.takeIf {it.isNotBlank()} ?: "Unknown"
            binding.tvDate.text = FormatDateID(article.publishedAt)
            binding.ivImage.load(article.urlToImage)

            itemView.setOnClickListener {
                val urlTarget = article.url

                if (urlTarget.isNotBlank()) {
                    val context = binding.root.context

                    // Inisialisasi Custom Tabs Intent (Chrome mini internal)
                    val openViewUrl = CustomTabsIntent.Builder()
                        .setShowTitle(true)
                        .setShareState(CustomTabsIntent.SHARE_STATE_ON)
                        .setUrlBarHidingEnabled(true)
                        .build()

                    // Buka URL
                    openViewUrl.launchUrl(context, Uri.parse(urlTarget))
                }
            }
        }
    }
}

