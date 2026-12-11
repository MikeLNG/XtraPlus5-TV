package com.github.andreyasadchy.xtra.custom

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MutedSkipTest {

    @Test
    fun piecesJoinIntoOnePart() {
        // Twitch splits muted parts into pieces: touching or near ones (< 2 s apart) become one
        val parts = MutedSkip.merge(listOf(180_000L to 360_000L, 0L to 180_000L, 361_000L to 400_000L, 600_000L to 620_000L, 5L to 5L))
        assertEquals(listOf(0L to 400_000L, 600_000L to 620_000L), parts)
    }

    @Test
    fun skipLandsWhereTheSoundComesBack() {
        val parts = listOf(0L to 400_000L, 600_000L to 620_000L)
        assertEquals(0L to 400_000L, MutedSkip.partAt(parts, 200_000))
        assertNull(MutedSkip.partAt(parts, 500_000))
        assertNull(MutedSkip.partAt(parts, 399_700)) // its last half second: no button
        assertEquals(600_000L to 620_000L, MutedSkip.partAt(parts, 600_000))
    }

    @Test
    fun labels() {
        assertEquals("45s", MutedSkip.label(45))
        assertEquals("1s", MutedSkip.label(0))
        assertEquals("2m", MutedSkip.label(120))
        assertEquals("2m 10s", MutedSkip.label(130))
        assertEquals("1h 5m", MutedSkip.label(3_900))
    }
}
