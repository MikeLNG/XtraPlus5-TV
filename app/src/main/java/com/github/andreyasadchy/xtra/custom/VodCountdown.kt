package com.github.andreyasadchy.xtra.custom

import android.text.format.DateUtils
import android.view.Gravity
import android.widget.TextView
import com.github.andreyasadchy.xtra.R

/**
 * XtraPlus5-TV custom (from Xtra5s): the end time of a VOD's timeline counts down.
 *  - "−12:34 / 3:21:05": the time left in the current category (chapter), then the whole length.
 *    In the last category, or without categories, the time left in the video.
 *  - While scrubbing it follows the spot being moved to.
 *  - The start and end times keep a fixed width (the longest text this video can show), so the seek
 *    bar between them doesn't change width, and jerk sideways, as the digits change.
 * VODs, downloads and clips (ExoPlayer); live streams, live rewind and Adblock (VOD) are left alone.
 * Hooks: PlayerFragment.xp5VodEndText / xp5ClearVodWidths.
 */
object VodCountdown {

    /** "−time left in this category / total length". [chapterStarts] in ms, any order. */
    fun text(positionMs: Long, totalMs: Long, chapterStarts: List<Long>): String =
        "−" + DateUtils.formatElapsedTime(msLeft(positionMs, totalMs, chapterStarts) / 1000) + " / " + DateUtils.formatElapsedTime(totalMs / 1000)

    /** Time left (ms) in the category [positionMs] is in: until the next one starts, or the end of the video. */
    internal fun msLeft(positionMs: Long, totalMs: Long, chapterStarts: List<Long>): Long {
        val now = positionMs.coerceIn(0L, totalMs)
        val chapterEnd = chapterStarts.filter { it in 1 until totalMs }.sorted().firstOrNull { it > now } ?: totalMs
        return chapterEnd - now
    }

    /** "1:23:45" with every digit swapped for the widest one: the most room that format takes. */
    internal fun widest(text: String, widestDigit: Char): String = text.map { if (it.isDigit()) widestDigit else it }.joinToString("")

    /** Fixes both labels' widths for a video of [totalMs] (once per length). */
    fun fixWidths(position: TextView, duration: TextView, totalMs: Long) {
        val total = totalMs / 1000 * 1000
        if (duration.getTag(R.id.xp5_vod_countdown) == total) return
        duration.setTag(R.id.xp5_vod_countdown, total)
        val totalText = DateUtils.formatElapsedTime(totalMs / 1000)
        fun fix(label: TextView, sample: String) {
            val paint = label.paint
            val digit = ('0'..'9').maxByOrNull { paint.measureText(it.toString()) } ?: '0'
            val width = paint.measureText(widest(sample, digit)).toInt() + label.paddingLeft + label.paddingRight + 2
            if (label.minWidth != width) label.minWidth = width
        }
        fix(position, totalText)
        fix(duration, "−$totalText / $totalText") // the countdown can be as long as the video
        position.gravity = Gravity.START or Gravity.CENTER_VERTICAL
        duration.gravity = Gravity.END or Gravity.CENTER_VERTICAL
    }

    /** Back to XtraPlus's own widths (a live stream after a VOD). */
    fun clearWidths(position: TextView, duration: TextView) {
        if (duration.getTag(R.id.xp5_vod_countdown) == null) return
        duration.setTag(R.id.xp5_vod_countdown, null)
        position.minWidth = 0
        duration.minWidth = 0
    }
}
