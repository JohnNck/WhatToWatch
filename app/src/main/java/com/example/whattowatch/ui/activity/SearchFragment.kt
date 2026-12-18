package com.example.whattowatch.ui.activity

import com.example.whattowatch.adapters.SearchMovieAdapter
import com.example.whattowatch.adapters.GenreAdapter
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.core.view.isVisible
import com.example.whattowatch.databinding.SearchActivityBinding
import androidx.appcompat.widget.SearchView
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.whattowatch.ui.MyViewModel
import com.example.whattowatch.R
import com.example.whattowatch.adapters.SearchSeriesAdapter
import com.example.whattowatch.response.MovieResults
import com.example.whattowatch.response.SeriesResults
import com.example.whattowatch.util.Credentials
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class SearchFragment : Fragment(R.layout.search_activity) {

    private val myViewModel: MyViewModel by viewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val api = Credentials.API_KEY
        val vm = myViewModel
        val ui = SearchActivityBinding.bind(view)
        var moviePage = 1
        var seriesPage = 1
        var searching = false
        val movies = SearchMovieAdapter(::navigateToMovieDetails)
        val shows = SearchSeriesAdapter(::navigateToSeriesDetails)
        val movieFilters = GenreAdapter(emptyList()) {
            moviePage = 1
            val adapter = ui.moviesGenresView.adapter as GenreAdapter
            vm.discoverMoviesByGenres(api, moviePage, adapter.getSelectedGenres().map { it.id })
        }
        val showFilters = GenreAdapter(emptyList()) {
            seriesPage = 1
            val adapter = ui.seriesGenresView.adapter as GenreAdapter
            vm.discoverSeriesByGenres(api, seriesPage, adapter.getSelectedGenres().map { it.id })
        }
        fun RecyclerView.row(items: RecyclerView.Adapter<*>) {
            layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
            adapter = items
        }
        fun displayMovies(items: List<MovieResults>) {
            movies.updateSearchResults(items)
            ui.moviesEmpty.isVisible = items.isEmpty()
            ui.moviesSearchView.scrollToPosition(0)
        }
        fun displaySeries(items: List<SeriesResults>) {
            shows.updateSeriesResults(items)
            ui.seriesEmpty.isVisible = items.isEmpty()
            ui.seriesSearchView.scrollToPosition(0)
        }
        with(ui) {
            moviesSearchView.row(movies)
            seriesSearchView.row(shows)
            moviesGenresView.row(movieFilters)
            seriesGenresView.row(showFilters)
            vm.movieGenres.observe(viewLifecycleOwner) { movieFilters.updateGenres(it) }
            vm.seriesGenres.observe(viewLifecycleOwner) { showFilters.updateGenres(it) }
            vm.movieSearchResults.observe(viewLifecycleOwner) { if (searching) displayMovies(it.orEmpty()) }
            vm.seriesSearchResults.observe(viewLifecycleOwner) { if (searching) displaySeries(it.orEmpty()) }
            vm.movieDiscoverResults.observe(viewLifecycleOwner) { if (!searching) displayMovies(it) }
            vm.seriesDiscoverResults.observe(viewLifecycleOwner) { if (!searching) displaySeries(it) }

            fun pager(previous: View, next: View, label: TextView, total: androidx.lifecycle.LiveData<Int>,
                      current: () -> Int, load: (Int) -> Unit) {
                fun change(delta: Int) {
                    previous.isEnabled = false
                    next.isEnabled = false
                    load(current() + delta)
                }
                previous.isEnabled = false
                next.isEnabled = false
                previous.setOnClickListener { change(-1) }
                next.setOnClickListener { change(1) }
                total.observe(viewLifecycleOwner) {
                    val limit = it.coerceIn(1, 500)
                    label.text = "${current()}/$limit"
                    previous.isEnabled = current() > 1
                    next.isEnabled = current() < limit
                }
            }
            pager(previousPageDiscoverMovies, nextPageDiscoverMovies, totalPagesDiscoverMovies,
                vm.discoverMoviesTotalPages, { moviePage }) { page ->
                moviePage = page
                vm.discoverMoviesByGenres(api, page, movieFilters.getSelectedGenres().map { it.id })
            }
            pager(previousPageDiscoverSeries, nextPageDiscoverSeries, totalPagesDiscoverSeries,
                vm.discoverSeriesTotalPages, { seriesPage }) { page ->
                seriesPage = page
                vm.discoverSeriesByGenres(api, page, showFilters.getSelectedGenres().map { it.id })
            }
            val browseControls = listOf(moviesGenresView, seriesGenresView, previousPageDiscoverMovies,
                nextPageDiscoverMovies, totalPagesDiscoverMovies, previousPageDiscoverSeries,
                nextPageDiscoverSeries, totalPagesDiscoverSeries)
            searchBar.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
                override fun onQueryTextSubmit(query: String?): Boolean {
                    searchBar.clearFocus()
                    return true
                }

                override fun onQueryTextChange(newText: String?): Boolean {
                    val query = newText.orEmpty().trim()
                    searching = query.isNotEmpty()
                    browseControls.forEach { it.isVisible = !searching }
                    if (searching) {
                        vm.searchMovies(api, query)
                        vm.searchSeries(api, query)
                    } else {
                        displayMovies(vm.movieDiscoverResults.value.orEmpty())
                        displaySeries(vm.seriesDiscoverResults.value.orEmpty())
                    }
                    return true
                }
            })
            searchBar.clearFocus()
        }
        vm.fetchMovieGenres(api)
        vm.fetchSeriesGenres(api)
        vm.discoverMoviesByGenres(api, 1, emptyList())
        vm.discoverSeriesByGenres(api, 1, emptyList())
    }

    private fun navigateToMovieDetails(movie: MovieResults) {
        val intent = Intent(requireContext(), MovieDetailsActivity::class.java).apply {
            putExtra("id", movie.movieId)
            putExtra("title", movie.title)
            putExtra("overview", movie.overView)
            putExtra("backdrop_path", movie.backdropPath)
            putExtra("release_date", movie.releaseDate)
            putExtra("poster_path", movie.posterPath)
            putExtra("vote_average", movie.voteAverage)
        }
        startActivity(intent)
    }

    private fun navigateToSeriesDetails(series: SeriesResults) {
        val intent = Intent(requireContext(), SeriesDetailsActivity::class.java).apply {
            putExtra("id", series.seriesId)
            putExtra("name", series.name)
            putExtra("overview", series.overView)
            putExtra("backdrop_path", series.backdropPath)
            putExtra("release_date", series.releaseDate)
            putExtra("poster_path", series.posterPath)
            putExtra("vote_average", series.voteAverage)
        }
        startActivity(intent)
    }
}
