package com.github.andreyasadchy.xtra.custom

import android.content.Context
import android.view.View
import androidx.core.content.ContextCompat
import androidx.core.content.edit
import com.github.andreyasadchy.xtra.R
import com.github.andreyasadchy.xtra.model.chat.CheerEmote
import com.github.andreyasadchy.xtra.model.chat.ChatMessage
import com.github.andreyasadchy.xtra.util.chat.ChatBlocklist
import com.github.andreyasadchy.xtra.util.chat.TvChatNotices
import com.github.andreyasadchy.xtra.util.prefs

/**
 * XtraPlus5-TV custom (Xtra5s's special messages): the background of a chat message.
 *  - Colours of your own for mentions / replies to you, first-time chatters, channel point rewards, subs and
 *    announcements, cheers (from a number of bits) and bots, each one can also be turned off. Defaults are XtraPlus's
 *    (cheers and bots are new, as in Xtra5s).
 *  - Highlighted users in the colour of their group (HighlightGroups).
 *  - Bots: XtraPlus's list of known bots and the bot badge, plus your own additions.
 *  - Which one wins, as in Xtra5s: first-time chatter, reward, cheer, sub / announcement, mention, highlighted user, bot.
 *
 * Upstream hook: ChatAdapterUtils.prepareChatMessage (the background of a normal message).
 */
object SpecialColors {

    enum class Kind(val key: String, val label: String) {
        MENTION("xp5_color_mention", "Mentions and replies to you"),
        FIRST("xp5_color_first", "First-time chatters"),
        REWARD("xp5_color_reward", "Channel point rewards"),
        NOTICE("xp5_color_notice", "Subs and announcements"),
        CHEER("xp5_color_cheer", "Cheers"),
        BOT("xp5_color_bot", "Bots"),
    }

    const val OFF = "off"
    const val PREF_CHEER_MIN = "xp5_cheer_min"
    const val PREF_EXTRA_BOTS = "xp5_extra_bots"

    /** Fill strength of a colour picked for a message (the defaults are about half see-through too). */
    const val FILL_ALPHA = 0x80
    private const val MENTION_FILL = 0x40
    private const val USER_FILL = 0x38

    /** The default colour, null for the mention's own XtraPlus style (the accent colour). */
    fun defaultColor(context: Context, kind: Kind): Int? = when (kind) {
        Kind.MENTION -> null
        Kind.FIRST -> ContextCompat.getColor(context, R.color.chatMessageFirst)
        Kind.REWARD -> ContextCompat.getColor(context, R.color.chatMessageReward)
        Kind.NOTICE -> ContextCompat.getColor(context, R.color.chatMessageNotice)
        Kind.CHEER -> 0x809146FF.toInt()
        Kind.BOT -> 0x80455A64.toInt()
    }

    fun isOff(context: Context, kind: Kind) = context.prefs().getString(kind.key, null) == OFF

    /** The colour chosen, null when it's the default (or off). */
    fun customColor(context: Context, kind: Kind): Int? =
        context.prefs().getString(kind.key, null)?.takeIf { it != OFF }?.let { HighlightGroups.parseColor(it) }

    /** null: back to the default. */
    fun setColor(context: Context, kind: Kind, color: Int?) {
        context.prefs().edit { if (color == null) remove(kind.key) else putString(kind.key, HighlightGroups.toHex(color)) }
        ChatBlocklist.notifyPrefsChanged()
    }

    fun setOff(context: Context, kind: Kind) {
        context.prefs().edit { putString(kind.key, OFF) }
        ChatBlocklist.notifyPrefsChanged()
    }

    fun cheerMinimum(context: Context) = context.prefs().getInt(PREF_CHEER_MIN, 1).coerceAtLeast(1)

    fun setCheerMinimum(context: Context, bits: Int) {
        context.prefs().edit { putInt(PREF_CHEER_MIN, bits.coerceIn(1, 1_000_000)) }
        ChatBlocklist.notifyPrefsChanged()
    }

    private var cachedBotsRaw: String? = "__uninitialized__"
    private var cachedBots: Set<String> = emptySet()

    /** Your own bot accounts (on top of XtraPlus's known bots). */
    @Synchronized
    fun extraBots(context: Context): Set<String> {
        val raw = context.prefs().getString(PREF_EXTRA_BOTS, null)
        if (raw != cachedBotsRaw) {
            cachedBots = parseNames(raw).toSet()
            cachedBotsRaw = raw
        }
        return cachedBots
    }

    fun setExtraBots(context: Context, text: String) {
        val names = parseNames(text)
        context.prefs().edit { if (names.isEmpty()) remove(PREF_EXTRA_BOTS) else putString(PREF_EXTRA_BOTS, names.joinToString(",")) }
        ChatBlocklist.notifyPrefsChanged()
    }

    internal fun parseNames(text: String?): List<String> =
        text.orEmpty().split(',', ' ', '\n', '\r', '\t', ';')
            .map { it.trim().removePrefix("@").lowercase() }
            .filter { it.isNotEmpty() && it.all { c -> c.isLetterOrDigit() || c == '_' } }
            .distinct()

    fun isBot(context: Context, message: ChatMessage): Boolean =
        ChatBlocklist.isBotMessage(message) || message.userLogin?.lowercase()?.let { it in extraBots(context) } == true

    /**
     * Bits in a message: Twitch's own count (live chat), else the cheer emotes in the text added up (VOD replays have
     * no count): any cheer emote of the channel, e.g. "Cheer100 Kappa500".
     */
    internal fun bitsIn(bits: Int?, message: String?, cheerNames: Collection<String>): Int {
        if (bits != null && bits > 0) return bits
        if (message.isNullOrEmpty() || cheerNames.isEmpty()) return 0
        val names = cheerNames.map { it.lowercase() }.toSet()
        var total = 0
        message.split(' ', '\n', '\t').forEach { word ->
            val digits = word.takeLastWhile { it.isDigit() }
            if (digits.isEmpty() || digits.length > 7 || digits.length == word.length) return@forEach
            if (word.dropLast(digits.length).lowercase() in names) total += digits.toInt()
        }
        return total
    }

    /** A plain background of this kind, null when it's off. */
    private fun plain(context: Context, kind: Kind): Int? =
        if (isOff(context, kind)) null else customColor(context, kind) ?: defaultColor(context, kind)

    /** The background of a normal message ([mentioned]: a mention of you or an answer to you, when XtraPlus highlights those). */
    fun apply(context: Context, itemView: View, chatMessage: ChatMessage, mentioned: Boolean, firstMsgVisibility: Int, cheerEmotes: List<CheerEmote>) {
        fun color(kind: Kind) = plain(context, kind)
        val first = if (chatMessage.isFirst && firstMsgVisibility < 2) color(Kind.FIRST) else null
        if (first != null) return itemView.setBackgroundColor(first)
        val reward = if (chatMessage.reward?.id != null && firstMsgVisibility < 2) color(Kind.REWARD) else null
        if (reward != null) return itemView.setBackgroundColor(reward)
        val cheer = color(Kind.CHEER)?.takeIf {
            bitsIn(chatMessage.bits, chatMessage.message, synchronized(cheerEmotes) { cheerEmotes.map { e -> e.name } }) >= cheerMinimum(context)
        }
        if (cheer != null) return itemView.setBackgroundColor(cheer)
        val notice = if (chatMessage.systemMsg != null || chatMessage.msgId != null) color(Kind.NOTICE) else null
        if (notice != null) return itemView.setBackgroundColor(notice)
        if (mentioned && !isOff(context, Kind.MENTION)) {
            val custom = customColor(context, Kind.MENTION)
            itemView.background = if (custom != null) TvChatNotices.coloredHighlight(context, custom, MENTION_FILL) else TvChatNotices.highlight(context)
            return
        }
        val user = HighlightGroups.colorFor(context, chatMessage.userLogin)
        if (user != null) {
            itemView.background = TvChatNotices.coloredHighlight(context, user, USER_FILL)
            return
        }
        val bot = if (isBot(context, chatMessage)) color(Kind.BOT) else null
        if (bot != null) return itemView.setBackgroundColor(bot)
        itemView.setBackgroundResource(0)
    }
}
