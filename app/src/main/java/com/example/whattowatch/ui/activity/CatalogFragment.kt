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
import android.widget.ImageView
import com.bumptech.glide.Glide
import com.example.whattowatch.adapters.displayMeta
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
        var slides = emptyList<T>()
        var index = 0

        fun showSlide() {
            spotlight.isVisible = slides.isNotEmpty()
            if (slides.isEmpty()) return
            val movie = slides[index]
            Glide.with(featureImage)
                .load("https://image.tmdb.org/t/p/w1280${movie.backdropPath}")
                .transition(com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions.withCrossFade())
                .into(featureImage)
            featureTitle.text = movie.displayTitle
            featureMeta.text = movie.displayMeta()
            spotlight.setOnClickListener { navigateToDetails(movie) }
            featureDetails.setOnClickListener { navigateToDetails(movie) }
            rotation.isVisible = slides.size > 1
            rotation.text = "${index + 1} / ${slides.size}     " + if (paused) "▶" else "Ⅱ"
            rotation.contentDescription = getString(if (paused) R.string.resume_feature else R.string.pause_feature)
        }

        fun feature(list: List<T>) {
            slides = list.filter { !it.backdropPath.isNullOrBlank() }.take(5)
            index = 0
            showSlide()
        }
        rotation.setOnClickListener {
            paused = !paused
            showSlide()
        }
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.RESUMED) {
                while (true) {
                    delay(7000)
                    if (!paused && slides.size > 1 && root.scrollY < spotlight.bottom) {
                        index = (index + 1) % slides.size
                        showSlide()
                    }
                }
            }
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
