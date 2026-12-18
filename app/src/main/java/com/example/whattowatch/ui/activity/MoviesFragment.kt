package com.example.whattowatch.ui.activity

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.whattowatch.R
import com.example.whattowatch.adapters.MovieAdapter
import com.example.whattowatch.databinding.FragmentMoviesBinding
import com.example.whattowatch.response.MovieResults
import com.example.whattowatch.util.Credentials
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MoviesFragment : CatalogFragment() {
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val api = Credentials.API_KEY
        val vm = myViewModel
        with(FragmentMoviesBinding.bind(view)) {
            upComingMovies.layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
            vm.upcomingMovies.observe(viewLifecycleOwner) {
                upComingMovies.adapter = MovieAdapter(it, ::navigateToDetails)
            }
            vm.fetchUpcomingMovies(api, 1)
            shelf(nowPlayingMoviesView, previousPageNowPlayingMovies, nextPageNowPlayingMovies,
                totalPagesNowPlayingMovies, vm.nowPlayingMoviesTotalPages) { vm.fetchNowPlayingMovies(api, it) }
            shelf(bestMoviesView, previousPageBestMovies, nextPageBestMovies,
                totalPagesBestMovies, vm.bestMoviesTotalPages) { vm.fetchBestMovies(api, it) }
            vm.bestMoviesResults.observe(viewLifecycleOwner) {
                bestMoviesView.adapter = MovieAdapter(it, ::navigateToDetails)
            }
            shelf(popularMoviesView, previousPagePopularMovies, nextPagePopularMovies,
                totalPagesPopularMovies, vm.popularMoviesTotalPages) { vm.fetchPopularMovies(api, it) }
            vm.popularResults.observe(viewLifecycleOwner) {
                popularMoviesView.adapter = MovieAdapter(it, ::navigateToDetails)
            }
            bindDiscovery(this, vm.nowPlayingMoviesResults, vm.movieDiscoverResults,
                vm.discoverMoviesTotalPages, vm.movieGenres,
                { page, id -> vm.discoverMoviesByGenres(api, page, listOf(id)) },
                { MovieAdapter(it, ::navigateToDetails) }, ::navigateToDetails)
            vm.fetchMovieGenres(api)
        }
    }

    private fun navigateToDetails(movie: MovieResults) {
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
}
