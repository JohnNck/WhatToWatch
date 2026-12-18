package com.example.whattowatch.ui.activity

import android.os.Bundle
import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.widget.Button
import android.widget.Toast
import androidx.core.view.isVisible
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.example.whattowatch.ui.MyViewModel
import com.example.whattowatch.R
import com.example.whattowatch.util.Credentials
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MovieDetailsActivity : CatalogDetailsActivity()

abstract class CatalogDetailsActivity : AppCompatActivity() {
    protected open val series = false
    private val myViewModel: MyViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_movie_details)

        val movieTrailer: WebView = findViewById(R.id.movieTrailer)
        val movieTitle: TextView = findViewById(R.id.movieNameText)
        val movieTrailerName : TextView = findViewById(R.id.movieTrailerName)
        val movieOverview: TextView = findViewById(R.id.movieSummary)
        val moviePoster: ImageView = findViewById(R.id.posterMovie)
        val movieScore: TextView = findViewById(R.id.score)
        val apiKey = Credentials.API_KEY

        val title = intent.getStringExtra(if (series) "name" else "title")
        val overview = intent.getStringExtra("overview")
        val poster = intent.getStringExtra("poster_path")
        val score = intent.getFloatExtra("vote_average", 0.0f)
        val movieId = intent.getIntExtra("id", -1)

        movieTitle.text = title
        movieOverview.text = overview
        movieScore.text = listOfNotNull(
            if (score > 0) "★ %.1f / 10".format(score) else null,
            intent.getStringExtra("release_date")?.take(4)?.takeIf { it.length == 4 }
        ).joinToString("   ·   ")


        val backdrop = intent.getStringExtra("backdrop_path")
        val fullPosterUrl = if (backdrop.isNullOrBlank()) "https://image.tmdb.org/t/p/w500$poster"
            else "https://image.tmdb.org/t/p/w1280$backdrop"
        Glide.with(this)
            .load(fullPosterUrl)
            .error(R.drawable.image_not_supported)
            .into(moviePoster)

        val backArrow: ImageView = findViewById(R.id.backArrow)

        backArrow.setOnClickListener {
            finish()
        }
        val open = findViewById<Button>(R.id.openTrailer)
        val next = findViewById<Button>(R.id.nextTrailer)
        movieTrailer.settings.javaScriptEnabled = true
        movieTrailer.settings.domStorageEnabled = true
        movieTrailer.webViewClient = WebViewClient()

        myViewModel.trailers.observe(this) { videos ->
            movieTrailer.isVisible = !videos.isNullOrEmpty()
            next.isVisible = videos.orEmpty().size > 1
            open.isVisible = videos?.isEmpty() != true
            if (videos == null) {
                movieTrailerName.setText(R.string.trailer_error)
                open.setText(R.string.retry_trailer)
                open.setOnClickListener {
                    open.isVisible = false
                    movieTrailerName.setText(R.string.loading_trailers)
                    myViewModel.fetchTrailers(movieId, apiKey, series)
                }
            } else if (videos.isEmpty()) {
                movieTrailerName.setText(R.string.no_trailer)
            } else {
                open.setText(R.string.watch_youtube)
                fun showVideo(index: Int) {
                    val video = videos[index]
                    movieTrailerName.text = video.trailerName.orEmpty().ifBlank { video.trailerType }
                    val key = video.trailerKey
                    movieTrailer.loadUrl(
                        "https://www.youtube.com/embed/$key?playsinline=1",
                        mapOf("Referer" to "https://$packageName/")
                    )
                    open.setOnClickListener {
                        val uri = Uri.parse("https://www.youtube.com/watch?v=$key")
                        try {
                            startActivity(Intent(Intent.ACTION_VIEW, uri))
                        } catch (_: ActivityNotFoundException) {
                            Toast.makeText(this, R.string.no_browser, Toast.LENGTH_SHORT).show()
                        }
                    }
                    next.setOnClickListener { showVideo((index + 1) % videos.size) }
                }
                showVideo(0)
            }
        }
        if (myViewModel.trailers.value == null) {
            myViewModel.fetchTrailers(movieId, apiKey, series)
        }
    }

    override fun onPause() {
        findViewById<WebView>(R.id.movieTrailer).onPause()
        super.onPause()
    }

    override fun onResume() {
        super.onResume()
        findViewById<WebView>(R.id.movieTrailer).onResume()
    }
}
