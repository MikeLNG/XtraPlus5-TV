package com.github.andreyasadchy.xtra.custom

import android.content.Context
import androidx.core.content.edit
import com.github.andreyasadchy.xtra.util.chat.ChatBlocklist
import com.github.andreyasadchy.xtra.util.chat.TvChatNotices
import com.github.andreyasadchy.xtra.util.prefs
import org.json.JSONArray
import org.json.JSONObject

/**
 * XtraPlus5-TV custom (Xtra5s's highlight groups): named groups of highlighted users, each with its own colour.
 *  - Who is highlighted is still XtraPlus's own list (ChatBlocklist), so everything it does with highlighted users keeps
 *    working. A group only gives its members their colour; highlighted users in no group use the "Highlighted users"
 *    colour (XtraPlus's gold unless changed).
 *  - The default group: where someone you highlight goes (Recent in chat, Highlight a username...). None = no group.
 *  - Someone is only ever in one group.
 *
 * Kept in its own package so upstream XtraPlus updates merge without conflicts.
 * Upstream hooks: ChatBlocklist.highlight / highlightMany / unhighlight, ChatAdapterUtils (via SpecialColors).
 */
object HighlightGroups {

    const val PREF_GROUPS = "xp5_highlight_groups"
    const val PREF_UNGROUPED_COLOR = "xp5_highlight_color"
    const val PREF_DEFAULT_GROUP = "xp5_default_group"

    class Group(val name: String, val color: Int, val members: List<String>)

    private var cachedRaw: String? = "__uninitialized__"
    private var cachedGroups: List<Group> = emptyList()
    private var cachedByLogin: Map<String, Group> = emptyMap()

    @Synchronized
    fun groups(context: Context): List<Group> {
        val raw = context.prefs().getString(PREF_GROUPS, null)
        if (raw != cachedRaw) {
            cachedGroups = parse(raw)
            cachedByLogin = buildMap { cachedGroups.forEach { g -> g.members.forEach { putIfAbsent(it, g) } } }
            cachedRaw = raw
        }
        return cachedGroups
    }

    fun groupOf(context: Context, login: String?): Group? {
        val norm = login?.trim()?.lowercase()?.takeIf { it.isNotEmpty() } ?: return null
        groups(context)
        return cachedByLogin[norm]
    }

    fun ungroupedColor(context: Context): Int =
        context.prefs().getString(PREF_UNGROUPED_COLOR, null)?.let { parseColor(it) } ?: TvChatNotices.USER_HIGHLIGHT_COLOR

    fun setUngroupedColor(context: Context, color: Int?) {
        context.prefs().edit { if (color == null) remove(PREF_UNGROUPED_COLOR) else putString(PREF_UNGROUPED_COLOR, toHex(color)) }
        ChatBlocklist.notifyPrefsChanged()
    }

    /** The highlight colour of a chatter, null if they aren't highlighted. */
    fun colorFor(context: Context, login: String?): Int? {
        if (!ChatBlocklist.isHighlighted(context, login)) return null
        return groupOf(context, login)?.color ?: ungroupedColor(context)
    }

    /** The group new highlights go to, null for none. */
    fun defaultGroup(context: Context): String? {
        val name = context.prefs().getString(PREF_DEFAULT_GROUP, null) ?: return null
        return groups(context).firstOrNull { it.name == name }?.name
    }

    fun setDefaultGroup(context: Context, name: String?) {
        context.prefs().edit { if (name == null) remove(PREF_DEFAULT_GROUP) else putString(PREF_DEFAULT_GROUP, name) }
    }

    /** Puts a user in a group (null: in no group), out of any other. */
    @Synchronized
    fun moveTo(context: Context, login: String, groupName: String?) {
        val norm = login.trim().lowercase().takeIf { it.isNotEmpty() } ?: return
        val updated = groups(context).map { g ->
            val members = g.members.filterNot { it == norm }.let { if (g.name == groupName) it + norm else it }
            Group(g.name, g.color, members)
        }
        write(context, updated)
    }

    @Synchronized
    fun addGroup(context: Context, name: String, color: Int): Boolean {
        val clean = name.trim().takeIf { it.isNotEmpty() } ?: return false
        if (groups(context).any { it.name.equals(clean, ignoreCase = true) }) return false
        write(context, groups(context) + Group(clean, color, emptyList()))
        return true
    }

    @Synchronized
    fun rename(context: Context, oldName: String, newName: String): Boolean {
        val clean = newName.trim().takeIf { it.isNotEmpty() } ?: return false
        if (groups(context).any { it.name.equals(clean, ignoreCase = true) && it.name != oldName }) return false
        val wasDefault = defaultGroup(context) == oldName
        write(context, groups(context).map { if (it.name == oldName) Group(clean, it.color, it.members) else it })
        if (wasDefault) setDefaultGroup(context, clean)
        return true
    }

    @Synchronized
    fun setColor(context: Context, name: String, color: Int) {
        write(context, groups(context).map { if (it.name == name) Group(it.name, color, it.members) else it })
    }

    /** Removes a group; its members stay highlighted, in no group. */
    @Synchronized
    fun delete(context: Context, name: String) {
        if (defaultGroup(context) == name) setDefaultGroup(context, null)
        write(context, groups(context).filterNot { it.name == name })
    }

    /** ChatBlocklist hook: someone was just highlighted. */
    fun onHighlighted(context: Context, login: String) {
        val target = defaultGroup(context) ?: return
        if (groupOf(context, login) == null) moveTo(context, login, target)
    }

    /** ChatBlocklist hook: someone's highlight was removed. */
    fun onUnhighlighted(context: Context, login: String) {
        if (groupOf(context, login) != null) moveTo(context, login, null)
    }

    private fun write(context: Context, groups: List<Group>) {
        val array = JSONArray()
        groups.forEach { g ->
            array.put(JSONObject().apply {
                put("name", g.name)
                put("color", toHex(g.color))
                put("members", JSONArray(g.members.distinct()))
            })
        }
        context.prefs().edit { if (groups.isEmpty()) remove(PREF_GROUPS) else putString(PREF_GROUPS, array.toString()) }
        ChatBlocklist.notifyPrefsChanged()
    }

    internal fun parse(raw: String?): List<Group> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            (0 until array.length()).mapNotNull { i ->
                val obj = array.optJSONObject(i) ?: return@mapNotNull null
                val name = obj.optString("name").trim().takeIf { it.isNotEmpty() } ?: return@mapNotNull null
                val color = parseColor(obj.optString("color")) ?: TvChatNotices.USER_HIGHLIGHT_COLOR
                val membersArr = obj.optJSONArray("members")
                val members = if (membersArr == null) emptyList() else (0 until membersArr.length()).mapNotNull { j ->
                    membersArr.optString(j).trim().lowercase().takeIf { it.isNotEmpty() }
                }.distinct()
                Group(name, color, members)
            }.distinctBy { it.name.lowercase() }
        }.getOrDefault(emptyList())
    }

    fun toHex(color: Int): String = String.format(java.util.Locale.ROOT, "#%08X", color)

    /** "#RRGGBB" (opaque) or "#AARRGGBB", "#" optional. */
    fun parseColor(text: String?): Int? {
        val hex = text?.trim()?.removePrefix("#") ?: return null
        val value = hex.toLongOrNull(16) ?: return null
        return when (hex.length) {
            6 -> (0xFF000000L or value).toInt()
            8 -> value.toInt()
            else -> null
        }
    }
}
