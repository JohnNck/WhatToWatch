package com.example.whattowatch.ui

import com.example.whattowatch.response.MovieTrailerResults
import org.junit.Assert.assertEquals
import org.junit.Test

class TrailerSelectionTest {
    @Test fun ranksTrailersBeforeTeasersAndKeepsBestDuplicate() {
        val teaser = MovieTrailerResults("12345678901", "", "YouTube", "Teaser", true)
        val trailer = teaser.copy(trailerKey = "12345678902", trailerType = "Trailer", official = false)
        val official = trailer.copy(trailerKey = "123456789_-", official = true)
        assertEquals(
            listOf(official, trailer, teaser),
            listOf(teaser, trailer, official.copy(official = false), official).rankedTrailers()
        )
    }

    @Test fun skipsInvalidIdsOtherSitesAndClips() {
        val video = MovieTrailerResults("abcdefghijk", "", "YouTube", "Teaser")
        assertEquals(listOf(video), listOf(
            video.copy(trailerKey = "bad"),
            video.copy(trailerSite = "Vimeo"),
            video.copy(trailerType = "Clip"),
            video
        ).rankedTrailers())
    }
}
