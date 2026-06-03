package com.hasbyte.hasbynet

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.tabs.TabLayoutMediator
import com.hasbyte.hasbynet.data.adapter.ArticleAdapter
import com.hasbyte.hasbynet.data.adapter.CategoryAdapter
import com.hasbyte.hasbynet.data.adapter.HeroSliderAdapter
import com.hasbyte.hasbynet.data.model.ArticleViewModel
import com.hasbyte.hasbynet.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {
    private val articleAdapter = ArticleAdapter(mutableListOf())
    private lateinit var categoryAdapter: CategoryAdapter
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


        val listCategories = listOf("Business", "Entertainment", "General", "Health", "Science", "Sports", "Technology")
        // daftarkan adapter

        categoryAdapter = CategoryAdapter(listCategories) { categoryClicked ->
            loadCategoryData(categoryClicked.lowercase()) //fetch article sesuai category yang di klik
            val newPos = listCategories.indexOf(categoryClicked)
            articleViewModel.updateSelectedPosition(newPos)
        }
        binding.rvCategories.adapter = categoryAdapter
        binding.rvNews.adapter = articleAdapter
        binding.vpHero.adapter = heroSliderAdapter

        TabLayoutMediator(binding.tlHeroIndicator, binding.vpHero) { _, _ ->
        }.attach()

        loadCategoryData(
            articleViewModel.articleCategory.value ?: categoryInit
        ) // cek di viewModel kalau tidak ada load categori awal
    }

    private fun loadCategoryData(category: String) {
        articleViewModel.fetchNews(category)
    }

    private fun setupViewModelObserver() {
        articleViewModel.selectedPosistion.observe(this) { position ->
            categoryAdapter.setSelectedPosition(position)
        }
        articleViewModel.articleData.observe(this) { listArticles ->
            if (listArticles.isNullOrEmpty()) {
                return@observe
            }
            //ambil category dari VModel
            val currentCategory = articleViewModel.articleCategory.value ?: categoryInit

            if (currentCategory == categoryInit) {
                val heroData = listArticles.take(5)

                //simpan ke VM
                articleViewModel.heroArticles = heroData

                articleAdapter.updateData(listArticles.drop(5))
                heroSliderAdapter.updateData(heroData)

            } else {
                articleAdapter.updateData(listArticles)

                articleViewModel.heroArticles?.let {
                    heroSliderAdapter.updateData(it)
                }
            }

        }
    }

}