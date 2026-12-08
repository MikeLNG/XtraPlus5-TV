package com.github.andreyasadchy.xtra.custom

import android.content.Context
import android.graphics.Color
import android.text.SpannableString
import android.text.Spanned
import android.util.TypedValue
import com.github.andreyasadchy.xtra.R
import com.github.andreyasadchy.xtra.ui.view.CenteredImageSpan
import com.github.andreyasadchy.xtra.util.C
import com.github.andreyasadchy.xtra.util.prefs

/**
 * XtraPlus5-TV custom (from Xtra5s): the grey "replying to" line above a reply.
 *  - Starts with a small reply arrow instead of "Replying to".
 *  - Leaves out "@name" mentions of the person replying (they are the one writing the reply, so it only takes room).
 *
 * Kept in its own package so upstream XtraPlus updates merge without conflicts.
 * Upstream hook: ChatAdapterUtils.prepareChatMessage (REPLY_MESSAGE).
 */
object Replies {

    /**
     * The grey quoted message of a reply, without "@name" mentions of the person replying. Whole names only, any
     * letter case. Null if nothing is left.
     */
    fun withoutReplierMention(message: String?, replierLogin: String?, replierName: String?): String? {
        if (message == null) return null
        val names = listOfNotNull(replierLogin, replierName).filter { it.isNotBlank() }.distinctBy { it.lowercase() }
        if (names.isEmpty()) return message
        val pattern = Regex("(^|\\s)@(" + names.joinToString("|") { Regex.escape(it) } + ")(?=$|[\\s,.:;!?])", RegexOption.IGNORE_CASE)
        if (!pattern.containsMatchIn(message)) return message
        val trimmed = pattern.replace(message, "$1").replace(Regex(" {2,}"), " ").trim()
        return trimmed.ifEmpty { null }
    }

    /** "Replying to name: " with a small reply arrow in place of "Replying to". */
    fun prefix(context: Context, replyMessage: String, userName: String?): CharSequence {
        val full = replyMessage.format(userName, "")
        val before = replyMessage.substringBefore("%1\$s")
        if (before.isEmpty() || !full.startsWith(before)) return full
        val text = "￼ " + full.removePrefix(before)
        val icon = context.getDrawable(R.drawable.xtra5_reply_right)?.mutate() ?: return full
        icon.setTint(Color.parseColor("#999999"))
        val prefs = context.prefs()
        val sp = (prefs.getString(C.CHAT_TEXT_SIZE, "14")?.toFloatOrNull() ?: 14f) * (prefs.getInt(C.CHAT_SIZE_MODIFIER, 100) / 100f)
        val size = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, sp, context.resources.displayMetrics).toInt()
        icon.setBounds(0, 0, size, size)
        return SpannableString(text).apply { setSpan(CenteredImageSpan(icon), 0, 1, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE) }
    }
}
