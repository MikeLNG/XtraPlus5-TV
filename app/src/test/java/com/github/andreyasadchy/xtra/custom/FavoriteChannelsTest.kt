package com.github.andreyasadchy.xtra.custom

import com.github.andreyasadchy.xtra.model.ui.User
import org.junit.Assert.assertEquals
import org.junit.Test

class FavoriteChannelsTest {

    @Test
    fun favouritesFirstKeepTheChosenSortInBothGroups() {
        val sorted = listOf("a", "b", "c", "d", "e").map { User(login = it) } // already in the chosen sort
        val favourites = setOf("d", "b")
        val grouped = FavoriteChannels.group(sorted) { it.login in favourites }
        assertEquals(listOf("b", "d", "a", "c", "e"), grouped.map { it.login })
    }
}
