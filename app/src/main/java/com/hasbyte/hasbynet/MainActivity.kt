package com.hasbyte.hasbynet

import android.R.attr.category
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import coil3.load
import com.google.android.material.tabs.TabLayoutMediator
import com.hasbyte.hasbynet.data.adapter.ArticleAdapter
import com.hasbyte.hasbynet.data.adapter.CategoryAdapter
import com.hasbyte.hasbynet.data.adapter.HeroSliderAdapter
import com.hasbyte.hasbynet.data.model.ArticleModel
import com.hasbyte.hasbynet.data.model.ArticleViewModel
import com.hasbyte.hasbynet.databinding.ActivityMainBinding
import com.hasbyte.hasbynet.network.NewsApiClient
import com.hasbyte.hasbynet.network.NewsInterface
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {
    private val articleAdapter = ArticleAdapter(mutableListOf())
    private val heroSliderAdapter = HeroSliderAdapter(mutableListOf())
    private val articleViewModel: ArticleViewModel by viewModels()
    private val categoryInit: String = "business"

    private lateinit var binding: ActivityMainBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupViewModelObserver()


        val listCategory = listOf("Business", "Entertainment", "General", "Health", "Science", "Sports", "Technology")
        // daftarkan adapter
        binding.rvCategories.adapter = CategoryAdapter(listCategory) { categoryClicked ->
            loadCategoryData(categoryClicked.lowercase()) //fetch article sesuai category yang di klik
        }
        binding.rvNews.adapter = articleAdapter
        binding.vpHero.adapter = heroSliderAdapter

        loadCategoryData(
            articleViewModel.articleCategory.value ?: categoryInit
        ) // cek di viewModel kalau tidak ada load categori awal
    }

    private fun loadCategoryData(category: String) {
        articleViewModel.fetchNews(category)
    }

    private fun setupViewModelObserver() {
        articleViewModel.articleData.observe(this) { listArticles ->
            if (listArticles.isNullOrEmpty()) {
                return@observe
            }
            //ambil category dari VModel
            val currentCategory = articleViewModel.articleCategory.value ?: categoryInit

            if (!articleViewModel.isHeroFetched && currentCategory == categoryInit) {
                val heroArticles = listArticles.take(5)
                heroSliderAdapter.updateData(heroArticles)

                TabLayoutMediator(binding.tlHeroIndicator, binding.vpHero) { _, _ ->
                }.attach()

                articleViewModel.isHeroFetched = true

                val displayList = listArticles.drop(5)
                articleAdapter.updateData(displayList)
            } else {
                if (currentCategory == categoryInit) {
                    //jika di rotate,
                    articleAdapter.updateData(listArticles.drop(5))
                    //isi lagi hero slider
                    heroSliderAdapter.updateData(listArticles.take(5))
                } else {
                    //tampilkan seluruh article
                    articleAdapter.updateData(listArticles)
                }
            }

        }
    }

}