package com.example.whattowatch.adapters

import org.junit.Assert.assertEquals
import org.junit.Test

class SpotlightTest {
    @Test fun wrapsAtBothEnds() {
        assertEquals(listOf(5, 1, 2, 3, 4, 5, 1), (0..6).map { slideNumber(it, 5) })
        assertEquals(listOf(2, 1, 2, 1), (0..3).map { slideNumber(it, 2) })
    }

    @Test fun noDuplicatePagesForSingleOrEmptyResults() {
        assertEquals(1, slideNumber(0, 1))
        assertEquals(0, slideNumber(0, 0))
    }
}
