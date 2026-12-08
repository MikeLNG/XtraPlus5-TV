package com.github.andreyasadchy.xtra.custom

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class HighlightColorsTest {

    @Test
    fun `hex codes, with or without alpha and hash`() {
        assertEquals(0xFF2196F3.toInt(), HighlightGroups.parseColor("#2196F3"))
        assertEquals(0xFF2196F3.toInt(), HighlightGroups.parseColor("2196f3"))
        assertEquals(0x802196F3.toInt(), HighlightGroups.parseColor("#802196F3"))
        assertNull(HighlightGroups.parseColor("#21F3"))
        assertNull(HighlightGroups.parseColor("blue"))
        assertNull(HighlightGroups.parseColor(null))
    }

    @Test
    fun `colours are stored with their alpha`() {
        assertEquals("#802196F3", HighlightGroups.toHex(0x802196F3.toInt()))
        assertEquals(0x802196F3.toInt(), HighlightGroups.parseColor(HighlightGroups.toHex(0x802196F3.toInt())))
    }

    @Test
    fun `bits - Twitch's count first, else cheer emotes in the text`() {
        assertEquals(500, SpecialColors.bitsIn(500, "Cheer1 hi", listOf("Cheer")))
        assertEquals(600, SpecialColors.bitsIn(null, "Cheer100 nice Kappa500", listOf("Cheer", "Kappa")))
        assertEquals(0, SpecialColors.bitsIn(0, "Cheer100", emptyList()))
        assertEquals(0, SpecialColors.bitsIn(null, "100 Cheers", listOf("Cheer")))
        assertEquals(100, SpecialColors.bitsIn(null, "cheer100", listOf("Cheer")))
    }

    @Test
    fun `bot names - any separator, no at, no duplicates`() {
        assertEquals(listOf("mybot", "otherbot", "third_bot"), SpecialColors.parseNames("@MyBot, otherbot;third_bot\nmybot"))
        assertEquals(emptyList<String>(), SpecialColors.parseNames("  , "))
        assertEquals(listOf("ok"), SpecialColors.parseNames("ok not-valid!"))
    }
}
