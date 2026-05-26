package com.hasbyte.hasbynet.network
import com.hasbyte.hasbynet.data.model.ArticleModel

data class NewsResponse(
    val status: String,
    val totalResults: Int,
    val articles: List<ArticleModel>
)

