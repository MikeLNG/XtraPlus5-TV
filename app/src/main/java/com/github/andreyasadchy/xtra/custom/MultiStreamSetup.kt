package com.github.andreyasadchy.xtra.custom

import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.github.andreyasadchy.xtra.R
import com.github.andreyasadchy.xtra.model.ui.Stream
import com.github.andreyasadchy.xtra.ui.main.MainActivity
import com.github.andreyasadchy.xtra.ui.tv.ButtonRow
import com.github.andreyasadchy.xtra.ui.tv.SelectorRow
import com.github.andreyasadchy.xtra.ui.tv.SidePanel
import com.github.andreyasadchy.xtra.ui.tv.SliderRow
import com.github.andreyasadchy.xtra.ui.tv.TvColors
import com.github.andreyasadchy.xtra.ui.tv.TvDialogs
import com.github.andreyasadchy.xtra.ui.tv.TvMultiStreamGroups
import com.github.andreyasadchy.xtra.ui.tv.TvMultiStreamQuality
import com.github.andreyasadchy.xtra.ui.tv.TvToast
import com.github.andreyasadchy.xtra.util.C
import com.github.andreyasadchy.xtra.util.prefs

/**
 * XtraPlus5-TV custom (DankChat5-DS's Dual Stream setup): before a multi-stream starts, the quality and the volume of
 * each stream. Watch is first, so OK twice starts it as before.
 *  - Quality: Auto (XtraPlus's own choice by the size of the stream on screen) or a fixed one.
 *  - Sound: each stream at its own volume (Mix, as in Dual Stream) or only the selected one (XtraPlus's way).
 *  - A saved group remembers what you chose for it; a new multi-stream can be saved as a group from here.
 *
 * Upstream hooks: TvMultiStreamPicker (New), TvMultiStreamGroups.launchGroup, MultiStreamFragment.onViewCreated
 * ([take]).
 */
object MultiStreamSetup {

    /** One stream's choice: [cap] null for Auto (a TvMultiStreamQuality cap otherwise), volume 0-100. */
    class Choice(val cap: Int?, val volume: Int)

    class Setup(val mix: Boolean, val choices: Map<String, Choice>)

    /** The choices of the multi-stream being started, taken once by the multi-stream (only just after they're made). */
    @Volatile private var pending: Setup? = null
    @Volatile private var pendingAt = 0L

    private fun hand(setup: Setup?) {
        pending = setup
        pendingAt = android.os.SystemClock.elapsedRealtime()
    }

    fun take(): Setup? = pending.takeIf { android.os.SystemClock.elapsedRealtime() - pendingAt < 10_000L }.also { pending = null }

    /** A saved group started without its setup screen: with what was chosen for it last. */
    fun applySaved(group: TvMultiStreamGroups.Group) = hand(group.setup)

    fun show(activity: MainActivity, streams: List<Stream>, origin: Stream?, groupId: String? = null) {
        val saved = groupId?.let { id -> TvMultiStreamGroups.list(activity).firstOrNull { it.id == id } }
        val savedSetup = saved?.setup
        val prefs = activity.prefs()
        val keep = prefs.getBoolean(C.TV_MULTISTREAM_SOUND_KEEP, false)
        val logins = streams.map { it.channelLogin?.lowercase().orEmpty() }
        val caps: List<Int?> = listOf(null) + TvMultiStreamQuality.CAPS
        val capLabels = listOf("Auto") + TvMultiStreamQuality.CAPS.map { TvMultiStreamQuality.capLabel(activity, it) }
        TvDialogs.show(activity) { dismiss ->
            val mix = remember { mutableStateOf(savedSetup?.mix ?: true) }
            val capIndex = remember {
                mutableStateListOf<Int>().apply {
                    logins.forEach { login -> add(caps.indexOf(savedSetup?.choices?.get(login)?.cap).coerceAtLeast(0)) }
                }
            }
            val volume = remember {
                mutableStateListOf<Int>().apply {
                    logins.forEachIndexed { i, login ->
                        add(
                            savedSetup?.choices?.get(login)?.volume
                                ?: if (keep && prefs.contains(C.TV_MULTISTREAM_VOLUME_PREFIX + login)) prefs.getInt(C.TV_MULTISTREAM_VOLUME_PREFIX + login, 100)
                                else if (i == 0) 100 else 50
                        )
                    }
                }
            }
            val saveAsGroup = remember { mutableIntStateOf(0) }
            val first = remember { FocusRequester() }
            LaunchedEffect(Unit) { runCatching { first.requestFocus() } }
            fun setup() = Setup(mix.value, logins.indices.associate { i -> logins[i] to Choice(caps[capIndex[i]], volume[i]) })
            SidePanel(
                title = "Multi-stream",
                subtitle = streams.joinToString(" + ") { it.channelName ?: it.channelLogin.orEmpty() },
                width = 520.dp,
                scrollable = true,
            ) {
                Column {
                    ButtonRow(label = "Watch", icon = R.drawable.tv_ic_multistream, modifier = Modifier.focusRequester(first)) {
                        val chosen = setup()
                        when {
                            saved != null -> TvMultiStreamGroups.saveSetup(activity, saved.id, chosen)
                            saveAsGroup.intValue == 1 -> {
                                TvMultiStreamGroups.save(activity, streams)
                                TvMultiStreamGroups.saveSetup(activity, TvMultiStreamGroups.idOf(streams), chosen)
                                TvToast.makeText(activity, R.string.tv_multistream_group_saved, Toast.LENGTH_SHORT).show()
                            }
                        }
                        dismiss()
                        hand(chosen)
                        activity.startMultiStream(streams, origin)
                    }
                    if (saved == null && TvMultiStreamGroups.idOf(streams).isNotEmpty()) {
                        SelectorRow(
                            label = "Save as a group",
                            options = listOf("No", "Yes, with these settings"),
                            selected = saveAsGroup.intValue,
                            compact = true,
                        ) { saveAsGroup.intValue = it }
                    }
                    SelectorRow(
                        label = "Sound",
                        options = listOf("Each at its own volume", "Only the selected stream"),
                        selected = if (mix.value) 0 else 1,
                        compact = true,
                    ) { mix.value = it == 0 }
                    streams.forEachIndexed { i, stream ->
                        Text(
                            text = listOfNotNull(stream.channelName ?: stream.channelLogin, stream.gameName).joinToString("  ·  "),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TvColors.secondaryText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(start = 6.dp, top = 12.dp, bottom = 2.dp),
                        )
                        SelectorRow(
                            label = "Quality",
                            options = capLabels,
                            selected = capIndex[i],
                            compact = true,
                        ) { capIndex[i] = it }
                        if (mix.value) {
                            SliderRow(
                                label = "Volume",
                                value = volume[i],
                                range = 0..100,
                                step = 5,
                                valueText = { if (it == 0) "Muted" else "$it %" },
                                compact = true,
                            ) { volume[i] = it }
                        }
                    }
                    Text(
                        text = "Left / Right change a setting. Auto picks the quality by the size of the stream on screen.",
                        fontSize = 13.sp,
                        color = Color.White.copy(alpha = 0.6f),
                        modifier = Modifier.padding(start = 6.dp, top = 14.dp),
                    )
                }
            }
        }
    }
}
