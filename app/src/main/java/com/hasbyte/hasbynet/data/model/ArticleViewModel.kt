package com.hasbyte.hasbynet.data.model

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hasbyte.hasbynet.network.NewsApiClient
import com.hasbyte.hasbynet.network.NewsInterface
import kotlinx.coroutines.launch
import kotlin.collections.set

class ArticleViewModel : ViewModel() {
    private val _articleData = MutableLiveData<List<ArticleModel>>()
    val articleData: LiveData<List<ArticleModel>> = _articleData
    private val _articleCategory = MutableLiveData<String>()
    val articleCategory: LiveData<String> = _articleCategory

    var heroArticles: List<ArticleModel>? = null

    private val _selectedPosistion = MutableLiveData<Int>(0)
    val selectedPosistion: LiveData<Int> = _selectedPosistion

    //simpan di memori
    var fetchedArticleList = mutableMapOf<String, List<ArticleModel>>()
//    var isHeroFetched = false


    fun fetchNews(category: String) {
        _articleCategory.value = category

        //cek sudah ada data di cached belum
        if (fetchedArticleList.containsKey(category)) {
            _articleData.value = fetchedArticleList[category]
            return
        }
        viewModelScope.launch {
            try {
                val response = NewsApiClient.instance.getTopHeadlines(
                    country = "us",
                    category = category,
                    key = NewsInterface.API_KEY
                )
                response.articles?.let {
                    fetchedArticleList[category] = it
                    _articleData.value = it
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }

        }

    }

    fun updateSelectedPosition(position: Int) {
        _selectedPosistion.value = position
    }

//    fun setArticleCategory(category : String) {
//        _articleCategory.value = category
//    }

}