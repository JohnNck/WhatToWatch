package com.example.whattowatch.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.whattowatch.R
import com.example.whattowatch.response.MovieResults
import com.example.whattowatch.response.CatalogItem

class MovieAdapter(
    private var movieList: List<MovieResults>,
    private val onItemClick: (MovieResults) -> Unit
) : RecyclerView.Adapter<MovieAdapter.MovieViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MovieViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.movie_poster_card, parent, false)
        return MovieViewHolder(view)
    }

    override fun onBindViewHolder(holder: MovieViewHolder, position: Int) {
        val movie = movieList[position]
        holder.movieTitle.text = movie.title
        holder.meta.text = movie.displayMeta()
        val posterUrl = "https://image.tmdb.org/t/p/w500${movie.posterPath}"
        Glide.with(holder.itemView.context)
            .load(posterUrl)

            .error(R.drawable.error_image)
            .into(holder.moviePoster)
        holder.itemView.setOnClickListener {
            onItemClick(movie)
        }
    }

    override fun getItemCount(): Int = movieList.size
    class MovieViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val meta: TextView = itemView.findViewById(R.id.posterMeta)
        val movieTitle: TextView = itemView.findViewById(R.id.movieTitle)
        val moviePoster: ImageView = itemView.findViewById(R.id.moviePoster)
    }

    fun updateMovies(newMovies: List<MovieResults>) {
        movieList = newMovies
        notifyDataSetChanged()
    }
}

internal fun CatalogItem.displayMeta(): String = listOfNotNull(
    if (voteAverage > 0) "★ %.1f".format(voteAverage) else null,
    releaseDate.orEmpty().take(4).takeIf { it.length == 4 }
).joinToString("   ·   ")
