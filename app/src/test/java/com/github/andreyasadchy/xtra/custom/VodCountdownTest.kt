package com.github.andreyasadchy.xtra.custom

import org.junit.Assert.assertEquals
import org.junit.Test

class VodCountdownTest {

    private val total = 3 * 3_600_000L // a 3-hour VOD
    private val chapters = listOf(5_400_000L, 3_600_000L, 0L) // categories from 0, 1h and 1h30, any order

    @Test
    fun countsDownTheCurrentCategory() {
        assertEquals(3_600_000L - 600_000L, VodCountdown.msLeft(600_000L, total, chapters)) // 10 min in: 50 min to the next one
        assertEquals(1_800_000L, VodCountdown.msLeft(3_600_000L, total, chapters)) // right at a category's start
    }

    @Test
    fun lastCategoryOrNoneCountsDownTheVideo() {
        assertEquals(total - 6_000_000L, VodCountdown.msLeft(6_000_000L, total, chapters))
        assertEquals(total - 60_000L, VodCountdown.msLeft(60_000L, total, emptyList()))
        assertEquals(0L, VodCountdown.msLeft(total + 5_000L, total, chapters)) // past the end
    }

    @Test
    fun widestKeepsTheFormat() {
        assertEquals("−8:88:88 / 8:88:88", VodCountdown.widest("−1:23:45 / 1:23:45", '8'))
    }
}
