package com.hasbyte.hasbynet

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import coil3.load
import com.google.android.material.tabs.TabLayoutMediator
import com.hasbyte.hasbynet.data.adapter.ArticleAdapter
import com.hasbyte.hasbynet.data.adapter.CategoryAdapter
import com.hasbyte.hasbynet.data.adapter.HeroSliderAdapter
import com.hasbyte.hasbynet.data.model.ArticleModel
import com.hasbyte.hasbynet.databinding.ActivityMainBinding
import com.hasbyte.hasbynet.network.NewsApiClient
import com.hasbyte.hasbynet.network.NewsInterface
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {
    private val articleAdapter = ArticleAdapter(mutableListOf())
    private val heroSliderAdapter =  HeroSliderAdapter(mutableListOf())
    private var fetchedArticleList = mutableMapOf<String, List<ArticleModel>>()
    private var isHeroFetched = false
    private var heroCategory: String? = null

    private lateinit var binding: ActivityMainBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)


        val listCategory = listOf("Business", "Entertainment", "General", "Health", "Science", "Sports", "Technology")
        loadCategoryData("business") // load categori lalu fetch

        // daftarkan adapter
        binding.rvCategories.adapter = CategoryAdapter(listCategory) { categoryClicked ->
            loadCategoryData(categoryClicked.lowercase()) //fetch article sesuai category yang di klik
        }
        binding.rvNews.adapter = articleAdapter
        binding.vpHero.adapter = heroSliderAdapter
    }

    private fun loadCategoryData(category: String) {
        if (fetchedArticleList.containsKey(category)) {      //Cek ada tidak category nya
            val cachedArticles = fetchedArticleList[category] ?: emptyList()
            val displayList = if (category == heroCategory) {
                cachedArticles.drop(5)
            } else {
                cachedArticles
            }

            articleAdapter.updateData(displayList)

        } else {
            // jika belum ada, fetch
            fetchNews(category)
        }
    }

    private fun fetchNews(category: String) {
        lifecycleScope.launch {
            try {
                val response = NewsApiClient.instance.getTopHeadlines(
                    country = "us",
                    category = category,
                    key = NewsInterface.API_KEY
                )
                val listArticles = response.articles
                if (listArticles.isNotEmpty()) {
                    fetchedArticleList[category] = listArticles
                    var displayList = listArticles

                    if (!isHeroFetched) {
                        heroCategory = category
                        val heroArticles = listArticles.take(5) //Ambil 5 article untuk di jadikan Hero
                        heroSliderAdapter.updateData(heroArticles)
                        // Aktifkan TabsLayout
                        TabLayoutMediator(binding.tlHeroIndicator, binding.vpHero) { _, _ ->
                        }.attach()
                        isHeroFetched = true

                        displayList = listArticles.drop(5)
                    }
                    articleAdapter.updateData(displayList)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

}