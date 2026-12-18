package com.example.whattowatch.ui

import com.example.whattowatch.response.MovieTrailerResults

private val youtubeId = Regex("[A-Za-z0-9_-]{11}")

internal fun List<MovieTrailerResults>.rankedTrailers(includeCredits: Boolean = false) =
    filter {
        it.trailerSite.equals("YouTube", true) &&
            (it.trailerType.equals("Trailer", true) || it.trailerType.equals("Teaser", true) ||
                (includeCredits && it.trailerType.equals("Opening Credits", true))) &&
            youtubeId.matches(it.trailerKey.orEmpty())
    }.sortedWith(
        compareByDescending<MovieTrailerResults> { it.trailerType.equals("Trailer", true) }
            .thenByDescending { it.trailerType.equals("Teaser", true) }
            .thenByDescending { it.official }
    ).distinctBy { it.trailerKey }
