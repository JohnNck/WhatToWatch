package com.example.whattowatch.ui.activity

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.whattowatch.R
import com.example.whattowatch.adapters.SeriesAdapter
import com.example.whattowatch.databinding.FragmentMoviesBinding
import com.example.whattowatch.response.SeriesResults
import com.example.whattowatch.util.Credentials
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class TvSeriesFragment : CatalogFragment() {
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val api = Credentials.API_KEY
        val vm = myViewModel
        with(FragmentMoviesBinding.bind(view)) {
            catalogTitle.setText(R.string.tv_heading)
            currentLabel.setText(R.string.airing_today)
            popularLabel.setText(R.string.popular_tv)
            upcomingHeader.visibility = View.GONE
            upComingMovies.visibility = View.GONE
            shelf(nowPlayingMoviesView, previousPageNowPlayingMovies, nextPageNowPlayingMovies,
                totalPagesNowPlayingMovies, vm.nowPlayingSeriesTotalPages) { vm.fetchNowPlayingSeries(api, it) }
            shelf(bestMoviesView, previousPageBestMovies, nextPageBestMovies,
                totalPagesBestMovies, vm.topRatedSeriesTotalPages) { vm.fetchTopRatedSeries(api, it) }
            vm.topRatedSeries.observe(viewLifecycleOwner) {
                bestMoviesView.adapter = SeriesAdapter(it, ::navigateToSeriesDetails)
            }
            shelf(popularMoviesView, previousPagePopularMovies, nextPagePopularMovies,
                totalPagesPopularMovies, vm.popularSeriesTotalPages) { vm.fetchPopularSeries(api, it) }
            vm.popularSeries.observe(viewLifecycleOwner) {
                popularMoviesView.adapter = SeriesAdapter(it, ::navigateToSeriesDetails)
            }
            bindDiscovery(this, vm.nowPlayingSeries, vm.seriesDiscoverResults,
                vm.discoverSeriesTotalPages, vm.seriesGenres,
                { page, id -> vm.discoverSeriesByGenres(api, page, listOf(id)) },
                { SeriesAdapter(it, ::navigateToSeriesDetails) }, ::navigateToSeriesDetails)
            vm.fetchSeriesGenres(api)
        }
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
