package com.github.andreyasadchy.xtra.custom

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class RepliesTest {

    @Test
    fun `the replier's mention is left out of the quoted line`() {
        assertEquals("hey how are you", Replies.withoutReplierMention("@Mike hey how are you", "mike", "Mike"))
        assertEquals("hey how are you", Replies.withoutReplierMention("hey @MIKE how are you", "mike", "Mike"))
        assertEquals("thanks,", Replies.withoutReplierMention("thanks, @mike", "mike", null))
    }

    @Test
    fun `whole names only, others are kept`() {
        assertEquals("@mikey hi", Replies.withoutReplierMention("@mikey hi", "mike", "Mike"))
        assertEquals("@bob hi", Replies.withoutReplierMention("@bob hi @mike", "mike", null))
        assertEquals("email@mike.com", Replies.withoutReplierMention("email@mike.com", "mike", null))
    }

    @Test
    fun `nothing left is no line`() {
        assertNull(Replies.withoutReplierMention("@mike", "mike", "Mike"))
        assertNull(Replies.withoutReplierMention(null, "mike", "Mike"))
        assertEquals("@mike hi", Replies.withoutReplierMention("@mike hi", null, null))
    }
}
