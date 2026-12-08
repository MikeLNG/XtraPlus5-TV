package com.github.andreyasadchy.xtra.custom

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.github.andreyasadchy.xtra.R
import com.github.andreyasadchy.xtra.ui.tv.ButtonRow
import com.github.andreyasadchy.xtra.ui.tv.ChatComposer
import com.github.andreyasadchy.xtra.ui.tv.ColorDot
import com.github.andreyasadchy.xtra.ui.tv.FocusRow
import com.github.andreyasadchy.xtra.ui.tv.SelectorRow
import com.github.andreyasadchy.xtra.ui.tv.SidePanel
import com.github.andreyasadchy.xtra.ui.tv.TvColors
import com.github.andreyasadchy.xtra.ui.tv.TvDialogs
import com.github.andreyasadchy.xtra.ui.tv.TvToast
import com.github.andreyasadchy.xtra.util.chat.ChatBlocklist

/**
 * XtraPlus5-TV custom: the TV panels of the highlight groups and the special message colours (Settings > Chat >
 * Highlight colours), all with the D-pad. Xtra5s's colour wheel became a list of colours, plus a hex code of your own.
 */
object HighlightPanels {

    const val SETTINGS_KEY = "xp5_highlight_colors"

    val PALETTE: List<Pair<String, Int>> = listOf(
        "Red" to 0xFFF44336, "Pink" to 0xFFE91E63, "Purple" to 0xFF9C27B0, "Deep purple" to 0xFF673AB7,
        "Indigo" to 0xFF3F51B5, "Blue" to 0xFF2196F3, "Sky" to 0xFF03A9F4, "Cyan" to 0xFF00BCD4,
        "Teal" to 0xFF009688, "Green" to 0xFF4CAF50, "Lime" to 0xFF8BC34A, "Yellow" to 0xFFFFEB3B,
        "Amber" to 0xFFFFC107, "Gold" to 0xFFF5B638, "Orange" to 0xFFFF9800, "Deep orange" to 0xFFFF5722,
        "Brown" to 0xFF795548, "Grey" to 0xFF9E9E9E, "White" to 0xFFFFFFFF,
    ).map { it.first to it.second.toInt() }

    private val CHEER_STEPS = listOf(1, 100, 200, 500, 1000, 2500, 5000, 10000)

    private fun opaque(color: Int) = color or 0xFF000000.toInt()

    /** Summary under the settings entry. */
    fun summary(context: Context): String {
        val groups = HighlightGroups.groups(context).size
        return if (groups == 1) "1 group" else "$groups groups"
    }

    // ---- Colour choice ----

    /**
     * A colour from the list or a hex code. [extras]: choices above the colours (e.g. Default, Off), with the colour
     * shown beside them; [onExtra] gets their index.
     */
    fun pickColor(
        context: Context,
        title: String,
        current: Int?,
        extras: List<Pair<String, Int?>> = emptyList(),
        selectedExtra: Int = -1,
        onExtra: (Int) -> Unit = {},
        onColor: (Int) -> Unit,
    ) {
        val options = extras.map { it.first } + PALETTE.map { it.first } + "Hex code of your own…"
        val colors: List<Int?> = extras.map { it.second?.let(::opaque) } + PALETTE.map { it.second } + listOf(current?.let(::opaque))
        val paletteIndex = current?.let { c -> PALETTE.indexOfFirst { it.second == opaque(c) } } ?: -1
        val selected = when {
            selectedExtra >= 0 -> selectedExtra
            paletteIndex >= 0 -> extras.size + paletteIndex
            current != null -> options.size - 1
            else -> 0
        }
        TvDialogs.showChoices(context, title, options, selected, colors = colors) { which ->
            when {
                which < extras.size -> onExtra(which)
                which < extras.size + PALETTE.size -> onColor(PALETTE[which - extras.size].second)
                else -> TvDialogs.show(context) { dismiss ->
                    ChatComposer(
                        title = title,
                        hint = "#RRGGBB",
                        sendLabel = "OK",
                        initialText = current?.let { HighlightGroups.toHex(opaque(it)).replaceRange(1, 3, "") }.orEmpty(),
                    ) { text ->
                        val color = HighlightGroups.parseColor(text)
                        if (color == null) {
                            TvToast.makeText(context, "Type a colour like #2196F3", Toast.LENGTH_SHORT).show()
                        } else {
                            dismiss()
                            onColor(opaque(color))
                        }
                    }
                }
            }
        }
    }

    private fun typeText(context: Context, title: String, hint: String, initial: String = "", onText: (String) -> Unit) {
        TvDialogs.show(context) { dismiss ->
            ChatComposer(title = title, hint = hint, sendLabel = "OK", initialText = initial) { text ->
                dismiss()
                onText(text)
            }
        }
    }

    private fun toast(context: Context, text: String) = TvToast.makeText(context, text, Toast.LENGTH_SHORT).show()

    // ---- Main panel ----

    fun show(context: Context): android.app.Dialog =
        TvDialogs.show(context) { _ ->
            val ver by ChatBlocklist.version.collectAsState()
            val groups = remember(ver) { HighlightGroups.groups(context) }
            val highlighted = remember(ver) { ChatBlocklist.highlightedList(context) }
            val defaultGroup = remember(ver) { HighlightGroups.defaultGroup(context) }
            val first = remember { FocusRequester() }
            LaunchedEffect(Unit) { runCatching { first.requestFocus() } }
            SidePanel(title = "Highlight colours", subtitle = "Highlighted users by group, and special messages", width = 500.dp, scrollable = true) {
                Column {
                    Section("Highlighted users")
                    ColorRow("Users in no group", HighlightGroups.ungroupedColor(context), "", Modifier.focusRequester(first)) {
                        pickColor(
                            context, "Users in no group", HighlightGroups.ungroupedColor(context),
                            extras = listOf("Default (gold)" to com.github.andreyasadchy.xtra.util.chat.TvChatNotices.USER_HIGHLIGHT_COLOR),
                            onExtra = { HighlightGroups.setUngroupedColor(context, null) },
                        ) { HighlightGroups.setUngroupedColor(context, it) }
                    }
                    SelectorRow(
                        label = "New highlights go to",
                        options = listOf("No group") + groups.map { it.name },
                        selected = groups.indexOfFirst { it.name == defaultGroup } + 1,
                        compact = true,
                    ) { index ->
                        HighlightGroups.setDefaultGroup(context, groups.getOrNull(index - 1)?.name)
                        ChatBlocklist.notifyPrefsChanged()
                    }
                    groups.forEach { group ->
                        val count = group.members.count { ChatBlocklist.isHighlighted(context, it) }
                        ColorRow(group.name, group.color, if (count == 1) "1 user" else "$count users") { showGroup(context, group.name) }
                    }
                    ButtonRow(label = "New group", icon = R.drawable.tv_ic_add, compact = true) {
                        typeText(context, "New group", "Name, e.g. Mods or Friends") { name ->
                            val color = PALETTE.map { it.second }.firstOrNull { c -> groups.none { it.color == c } } ?: PALETTE.first().second
                            if (HighlightGroups.addGroup(context, name, color)) showGroup(context, name.trim())
                            else toast(context, "There's already a group called ${name.trim()}")
                        }
                    }
                    ButtonRow(label = "All highlighted users (${highlighted.size})", icon = R.drawable.tv_ic_star, compact = true) { showUsers(context) }

                    Section("Special messages")
                    SpecialColors.Kind.entries.forEach { kind ->
                        val off = SpecialColors.isOff(context, kind)
                        val custom = SpecialColors.customColor(context, kind)
                        val shown = if (off) null else custom ?: SpecialColors.defaultColor(context, kind) ?: com.github.andreyasadchy.xtra.ui.tv.TvAccent.color
                        ColorRow(kind.label, shown, if (off) "Off" else if (custom == null) "Default" else "") { pickSpecial(context, kind) }
                    }
                    val cheerMin = SpecialColors.cheerMinimum(context)
                    val steps = (CHEER_STEPS + cheerMin).distinct().sorted()
                    SelectorRow(
                        label = "Cheers from",
                        options = steps.map { if (it == 1) "any bits" else "$it bits" },
                        selected = steps.indexOf(cheerMin),
                        compact = true,
                    ) { SpecialColors.setCheerMinimum(context, steps[it]) }
                    val bots = SpecialColors.extraBots(context)
                    ButtonRow(label = if (bots.isEmpty()) "Your bot accounts (none)" else "Your bot accounts (${bots.size})", icon = R.drawable.tv_ic_person, compact = true) {
                        typeText(context, "Your bot accounts (known bots are already in)", "Usernames, separated by commas", bots.joinToString(", ")) {
                            SpecialColors.setExtraBots(context, it)
                        }
                    }
                }
            }
        }

    private fun pickSpecial(context: Context, kind: SpecialColors.Kind) {
        val default = SpecialColors.defaultColor(context, kind) ?: com.github.andreyasadchy.xtra.ui.tv.TvAccent.color
        val off = SpecialColors.isOff(context, kind)
        val custom = SpecialColors.customColor(context, kind)
        pickColor(
            context, kind.label, custom,
            extras = listOf((if (kind == SpecialColors.Kind.MENTION) "Default (accent colour)" else "Default") to default, "Off" to null),
            selectedExtra = if (off) 1 else if (custom == null) 0 else -1,
            onExtra = { if (it == 0) SpecialColors.setColor(context, kind, null) else SpecialColors.setOff(context, kind) },
        ) { color ->
            // mentions get XtraPlus's highlight style (tint and bar), the others a plain background half see-through
            SpecialColors.setColor(context, kind, if (kind == SpecialColors.Kind.MENTION) color else (color and 0x00FFFFFF) or (SpecialColors.FILL_ALPHA shl 24))
        }
    }

    // ---- A group ----

    private fun showGroup(context: Context, name: String) {
        TvDialogs.show(context) { dismiss ->
            val ver by ChatBlocklist.version.collectAsState()
            val group = remember(ver) { HighlightGroups.groups(context).firstOrNull { it.name == name } }
            val highlighted = remember(ver) { ChatBlocklist.highlightedList(context) }
            val first = remember { FocusRequester() }
            LaunchedEffect(Unit) { runCatching { first.requestFocus() } }
            if (group == null) {
                LaunchedEffect(Unit) { dismiss() }
            } else GroupPanel(context, group, highlighted, first, dismiss)
        }
    }

    @Composable
    private fun GroupPanel(context: Context, group: HighlightGroups.Group, highlighted: List<ChatBlocklist.BlockedUser>, first: FocusRequester, dismiss: () -> Unit) {
            val members = highlighted.filter { it.login in group.members }
            SidePanel(title = group.name, subtitle = if (members.size == 1) "1 user" else "${members.size} users", width = 460.dp, scrollable = true) {
                Column {
                    ColorRow("Colour", group.color, "", Modifier.focusRequester(first)) {
                        pickColor(context, group.name, group.color) { HighlightGroups.setColor(context, group.name, it) }
                    }
                    ButtonRow(label = "Add a username…", icon = R.drawable.tv_ic_add, compact = true) {
                        typeText(context, "Add to ${group.name}", context.getString(R.string.chat_highlight_username_hint)) { raw ->
                            ChatBlocklist.highlightMany(context, raw).forEach { HighlightGroups.moveTo(context, it.login, group.name) }
                        }
                    }
                    val others = highlighted.filter { it.login !in group.members }
                    if (others.isNotEmpty()) {
                        ButtonRow(label = "Add a highlighted user", icon = R.drawable.tv_ic_star, compact = true) {
                            TvDialogs.showChoices(context, "Add to ${group.name}", others.map { u ->
                                u.displayLabel + (HighlightGroups.groupOf(context, u.login)?.let { "  ·  ${it.name}" } ?: "")
                            }, 0) { HighlightGroups.moveTo(context, others[it].login, group.name) }
                        }
                    }
                    members.forEach { user ->
                        UserRow(user.displayLabel, group.color, "") { userChoices(context, user.login, user.displayLabel) }
                    }
                    ButtonRow(label = "Rename", icon = R.drawable.tv_ic_tune, compact = true) {
                        typeText(context, "Rename ${group.name}", "Name", group.name) { newName ->
                            if (!HighlightGroups.rename(context, group.name, newName)) toast(context, "There's already a group called ${newName.trim()}")
                            else dismiss()
                        }
                    }
                    ButtonRow(label = "Delete group (its users stay highlighted)", icon = R.drawable.tv_ic_delete, compact = true) {
                        HighlightGroups.delete(context, group.name)
                        dismiss()
                    }
                }
            }
    }

    // ---- Users ----

    private fun showUsers(context: Context) {
        TvDialogs.show(context) { _ ->
            val ver by ChatBlocklist.version.collectAsState()
            val highlighted = remember(ver) { ChatBlocklist.highlightedList(context) }
            val first = remember { FocusRequester() }
            LaunchedEffect(Unit) { runCatching { first.requestFocus() } }
            SidePanel(title = "Highlighted users", subtitle = "OK on someone: their group, or remove the highlight", width = 460.dp, scrollable = true) {
                Column {
                    ButtonRow(label = context.getString(R.string.chat_highlight_add), icon = R.drawable.tv_ic_add, compact = true, modifier = Modifier.focusRequester(first)) {
                        typeText(context, context.getString(R.string.chat_highlight_add), context.getString(R.string.chat_highlight_username_hint)) { raw ->
                            ChatBlocklist.highlightMany(context, raw)
                        }
                    }
                    highlighted.forEach { user ->
                        val group = HighlightGroups.groupOf(context, user.login)
                        UserRow(user.displayLabel, group?.color ?: HighlightGroups.ungroupedColor(context), group?.name ?: "No group") {
                            userChoices(context, user.login, user.displayLabel)
                        }
                    }
                }
            }
        }
    }

    /** Which group someone is in, or remove their highlight (also from Recent in chat). */
    fun userChoices(context: Context, login: String, label: String) {
        val groups = HighlightGroups.groups(context)
        val current = HighlightGroups.groupOf(context, login)?.name
        val options = groups.map { it.name } + "No group" + context.getString(R.string.chat_unhighlight_action)
        val colors: List<Int?> = groups.map { it.color } + HighlightGroups.ungroupedColor(context) + null
        val selected = groups.indexOfFirst { it.name == current }.takeIf { it >= 0 } ?: groups.size
        TvDialogs.showChoices(context, label, options, selected, colors = colors) { which ->
            when {
                which < groups.size -> HighlightGroups.moveTo(context, login, groups[which].name)
                which == groups.size -> HighlightGroups.moveTo(context, login, null)
                else -> {
                    ChatBlocklist.unhighlight(context, login)
                    toast(context, context.getString(R.string.chat_user_unhighlighted, label))
                }
            }
        }
    }

    // ---- Rows ----

    @Composable
    private fun Section(text: String) {
        Text(
            text = text,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = TvColors.secondaryText,
            modifier = Modifier.padding(start = 6.dp, top = 14.dp, bottom = 4.dp),
        )
    }

    @Composable
    private fun ColorRow(label: String, color: Int?, value: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
        FocusRow(modifier = modifier, compact = true, onClick = onClick) { focused ->
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                ColorDot(color?.let(::opaque), checked = true, focused = focused)
                Spacer(Modifier.width(14.dp))
                Text(
                    label,
                    fontSize = 15.sp,
                    color = if (focused) TvColors.onFocused else Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                if (value.isNotEmpty()) {
                    Text(value, fontSize = 13.sp, color = if (focused) TvColors.onFocused else TvColors.secondaryText)
                }
            }
        }
    }

    @Composable
    private fun UserRow(label: String, color: Int, value: String, onClick: () -> Unit) = ColorRow(label, color, value, onClick = onClick)
}
