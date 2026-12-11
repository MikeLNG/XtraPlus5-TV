package com.github.andreyasadchy.xtra.custom

import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Handler
import android.os.Looper
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.TextView
import com.github.andreyasadchy.xtra.util.prefs

/**
 * XtraPlus5-TV custom (from Xtra5s): the "Muted · Skip" button for VODs.
 *
 * While a VOD plays inside a part that is still muted (the red parts of the seek bar; the green ones,
 * whose sound XtraPlus recovered, don't count), a button shows at the bottom right of the video:
 * "🔇 Muted · Skip 2m 10s ⏭". A short OK (or a click) jumps to where the sound comes back; holding OK
 * still opens the volume bar. Settings > XtraTV > Player > "Skip button for muted parts" (on by default).
 *
 * One per player view: [PlayerFragment] passes what it knows as functions and asks [showing] / [skip].
 */
class MutedSkip(
    private val container: FrameLayout,
    /** VOD, full-size player, nothing in the way (the controls closed). */
    private val active: () -> Boolean,
    /** The still-muted parts, milliseconds. */
    private val ranges: () -> List<Pair<Long, Long>>,
    private val position: () -> Long?,
    private val duration: () -> Long?,
    private val seek: (Long) -> Unit,
) {
    private val handler = Handler(Looper.getMainLooper())
    private var button: TextView? = null
    private var part: Pair<Long, Long>? = null

    /** True while the button shows: a short OK skips. */
    val showing: Boolean get() = part != null && button?.visibility == View.VISIBLE

    private val tick = object : Runnable {
        override fun run() {
            if (!container.isAttachedToWindow) return
            update()
            handler.postDelayed(this, TICK_MS)
        }
    }

    init {
        container.addOnAttachStateChangeListener(object : View.OnAttachStateChangeListener {
            override fun onViewAttachedToWindow(v: View) { handler.removeCallbacks(tick); handler.post(tick) }
            override fun onViewDetachedFromWindow(v: View) = handler.removeCallbacks(tick)
        })
        if (container.isAttachedToWindow) handler.post(tick)
    }

    /** Skips the muted part the button shows; false when there's none. */
    fun skip(): Boolean {
        val current = part ?: return false
        if (!showing) return false
        val end = duration()?.takeIf { it > 0 }?.let { current.second.coerceAtMost(it) } ?: current.second
        seek(end)
        part = null
        button?.visibility = View.GONE
        return true
    }

    private fun update() {
        val position = position()
        val found = if (position != null && container.context.prefs().getBoolean(PREF, true) && active()) {
            partAt(merge(ranges()), position)
        } else null
        if (found == null || position == null) {
            part = null
            button?.visibility = View.GONE
            return
        }
        part = found
        val view = button ?: create().also { button = it }
        val text = "🔇 Muted · Skip " + label((found.second - position + 999) / 1000) + "  ⏭"
        if (view.text.toString() != text) view.text = text
        if (view.visibility != View.VISIBLE) {
            view.visibility = View.VISIBLE
            view.bringToFront()
        }
    }

    private fun create(): TextView {
        val context = container.context
        val dp = context.resources.displayMetrics.density
        return TextView(context).apply {
            setTextColor(Color.WHITE)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f)
            val pad = (12 * dp).toInt()
            setPadding((16 * dp).toInt(), pad, (16 * dp).toInt(), pad)
            elevation = 8 * dp
            background = GradientDrawable().apply {
                setColor(0xD9000000.toInt())
                cornerRadius = 22 * dp
                setStroke((2 * dp).toInt(), GOLD) // gold: OK skips
            }
            isClickable = true
            isFocusable = false // the remote's OK skips without moving the focus here
            setOnClickListener { skip() }
            visibility = View.GONE
            container.addView(this, FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM or Gravity.END
            ).apply {
                rightMargin = (24 * dp).toInt()
                bottomMargin = (40 * dp).toInt()
            })
        }
    }

    companion object {
        const val PREF = "xp5_muted_skip_button"
        /** The player's remote action for a short OK while the button shows. */
        const val ACTION = "xp5_skip_muted"
        private const val TICK_MS = 500L
        private const val GOLD = 0xFFFFC107.toInt()

        /** Joins parts (ms) that touch, overlap or are less than 2 s apart (Twitch splits them into pieces). */
        internal fun merge(ranges: List<Pair<Long, Long>>): List<Pair<Long, Long>> {
            val out = ArrayList<Pair<Long, Long>>()
            ranges.filter { it.second > it.first }.sortedBy { it.first }.forEach { (s, e) ->
                val last = out.lastOrNull()
                if (last != null && s <= last.second + 2_000) out[out.size - 1] = last.first to maxOf(last.second, e)
                else out.add(s to e)
            }
            return out
        }

        /** The muted part [positionMs] is in, if any; its end is where the sound comes back. */
        internal fun partAt(ranges: List<Pair<Long, Long>>, positionMs: Long): Pair<Long, Long>? =
            ranges.firstOrNull { (s, e) -> positionMs >= s && positionMs < e - 500 } // not in its last half second

        /** "45s", "2m", "2m 10s", "1h 5m". */
        internal fun label(seconds: Long): String {
            val s = maxOf(seconds, 1)
            val h = s / 3600
            val m = s % 3600 / 60
            val rest = s % 60
            return when {
                h > 0 && m > 0 -> "${h}h ${m}m"
                h > 0 -> "${h}h"
                m == 0L -> "${rest}s"
                rest == 0L -> "${m}m"
                else -> "${m}m ${rest}s"
            }
        }
    }
}
