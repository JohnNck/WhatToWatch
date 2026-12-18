package com.example.whattowatch.ui.activity

import android.content.res.ColorStateList
import android.graphics.Color
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.repeatOnLifecycle
import com.example.whattowatch.databinding.FragmentMoviesBinding
import com.example.whattowatch.response.Genres
import com.google.android.material.chip.Chip
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import android.view.View
import android.widget.TextView
import androidx.viewpager2.widget.ViewPager2
import com.example.whattowatch.adapters.SpotlightAdapter
import com.example.whattowatch.adapters.slideNumber
import kotlinx.coroutines.Job
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.whattowatch.ui.MyViewModel
import com.example.whattowatch.R

import androidx.lifecycle.LiveData
import com.example.whattowatch.response.CatalogItem

abstract class CatalogFragment : Fragment(R.layout.fragment_movies) {
    protected val myViewModel: MyViewModel by viewModels()

    protected fun shelf(
        list: RecyclerView, previous: View, next: View, count: TextView,
        total: LiveData<Int>, fetch: (Int) -> Unit
    ) {
        list.layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
        var page = 1
        fun load(number: Int) {
            page = number
            previous.isEnabled = false
            next.isEnabled = false
            fetch(page)
        }
        total.observe(viewLifecycleOwner) {
            val limit = it.coerceIn(1, 500)
            count.text = "$page/$limit"
            previous.isEnabled = page > 1
            next.isEnabled = page < limit
        }
        previous.setOnClickListener { load(page - 1) }
        next.setOnClickListener { load(page + 1) }
        load(1)
    }

    private var selectedGenre: Genres? = null
    private var genrePage = 1
    private var paused = false

    protected fun <T : CatalogItem> bindDiscovery(
        ui: FragmentMoviesBinding,
        current: LiveData<List<T>>,
        results: LiveData<List<T>>,
        pages: LiveData<Int>,
        filters: LiveData<List<Genres>>,
        discover: (Int, Int) -> Unit,
        adapter: (List<T>) -> RecyclerView.Adapter<*>,
        navigateToDetails: (T) -> Unit
    ) = with(ui) {
        var movies = emptyList<T>()
        var count = 0
        var timer: Job? = null

        fun updateCounter(position: Int) {
            rotation.isVisible = count > 1
            rotation.text = "${slideNumber(position, count)} / $count     " + if (paused) "▶" else "Ⅱ"
            rotation.contentDescription = getString(if (paused) R.string.resume_feature else R.string.pause_feature)
        }

        fun restartTimer() {
            timer?.cancel()
            if (paused || count < 2) return
            timer = viewLifecycleOwner.lifecycleScope.launch {
                viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.RESUMED) {
                    do {
                        delay(7000)
                    } while (root.scrollY >= spotlight.bottom)
                    if (featurePager.scrollState == ViewPager2.SCROLL_STATE_IDLE) {
                        featurePager.setCurrentItem(featurePager.currentItem + 1, true)
                    }
                }
            }
        }

        featurePager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) = updateCounter(position)

            override fun onPageScrollStateChanged(state: Int) {
                if (state != ViewPager2.SCROLL_STATE_IDLE) {
                    timer?.cancel()
                    return
                }
                // Move from the duplicate edge to its identical real page without animation.
                if (count > 1) {
                    val position = featurePager.currentItem
                    val realPage = slideNumber(position, count)
                    if (position != realPage) featurePager.setCurrentItem(realPage, false)
                }
                restartTimer()
            }
        })

        fun feature(list: List<T>) {
            val slides = list.filter { !it.backdropPath.isNullOrBlank() }.take(5)
            count = slides.size
            spotlight.isVisible = count > 0
            featurePager.adapter = SpotlightAdapter(slides, navigateToDetails)
            featurePager.isUserInputEnabled = count > 1
            featurePager.setCurrentItem(if (count > 1) 1 else 0, false)
            updateCounter(featurePager.currentItem)
            restartTimer()
        }

        rotation.setOnClickListener {
            paused = !paused
            updateCounter(featurePager.currentItem)
            restartTimer()
        }
        current.observe(viewLifecycleOwner) {
            movies = it
            if (selectedGenre == null) feature(it)
            nowPlayingMoviesView.adapter = adapter(it)
        }
        genreMovies.layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
        fun loadGenre() {
            val genre = selectedGenre
            homeShelves.isVisible = genre == null
            genreShelf.isVisible = genre != null
            if (genre == null) {
                feature(movies)
                return
            }
            genreTitle.setText(R.string.loading_genre)
            genreMovies.adapter = null
            nextPageGenre.isEnabled = false
            previousPageGenre.isEnabled = false
            totalPagesGenre.text = ""
            discover(genrePage, genre.id)
        }
        previousPageGenre.setOnClickListener { genrePage--; loadGenre() }
        nextPageGenre.setOnClickListener { genrePage++; loadGenre() }
        results.observe(viewLifecycleOwner) { list ->
            val genre = selectedGenre ?: return@observe
            genreTitle.text = if (list.isEmpty()) getString(R.string.no_movies) else genre.name
            genreMovies.adapter = adapter(list)
            feature(list)
        }
        pages.observe(viewLifecycleOwner) {
            val pages = it.coerceIn(1, 500)
            totalPagesGenre.text = "$genrePage/$pages"
            previousPageGenre.isEnabled = genrePage > 1
            nextPageGenre.isEnabled = genrePage < pages
        }
        val checked = arrayOf(intArrayOf(android.R.attr.state_checked), intArrayOf())
        val dark = Color.parseColor("#20222B")
        filters.observe(viewLifecycleOwner) { options ->
            genres.removeAllViews()
            (listOf<Genres?>(null) + options).forEach { genre ->
                val chip = Chip(requireContext()).apply {
                    id = View.generateViewId()
                    text = genre?.name ?: getString(R.string.all_genres)
                    isCheckable = true
                    isCheckedIconVisible = false
                    chipStrokeWidth = 0f
                    chipBackgroundColor = ColorStateList(checked, intArrayOf(Color.parseColor("#FFD05A"), dark))
                    setTextColor(ColorStateList(checked, intArrayOf(dark, Color.WHITE)))
                    setOnClickListener {
                        if (selectedGenre != genre) genrePage = 1
                        selectedGenre = genre
                        loadGenre()
                    }
                }
                genres.addView(chip)
                chip.isChecked = genre == selectedGenre
            }
        }
        if (selectedGenre != null) loadGenre()

    }
}
