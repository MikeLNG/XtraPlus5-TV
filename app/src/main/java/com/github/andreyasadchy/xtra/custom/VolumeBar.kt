package com.github.andreyasadchy.xtra.custom

import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.view.isVisible
import com.github.andreyasadchy.xtra.R
import com.github.andreyasadchy.xtra.ui.tv.TvAccent

/**
 * XtraPlus5-TV custom (Xtra5s's volume bar): a stream's volume in the middle of its video, while it changes, with
 * "← →" when the remote is the one changing it. Hidden again a moment after the last change.
 */
object VolumeBar {

    private const val TAG = "xp5_volume_bar"
    private const val TRACK_DP = 150
    private val handler = Handler(Looper.getMainLooper())

    fun show(container: FrameLayout, volume: Int, hint: String? = null, hideAfterMs: Long = 2500L) {
        val dp = container.resources.displayMetrics.density
        val bar = container.findViewWithTag<LinearLayout>(TAG) ?: LinearLayout(container.context).apply {
            tag = TAG
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            val pad = (10 * dp).toInt()
            setPadding(pad, pad, (14 * dp).toInt(), pad)
            background = GradientDrawable().apply { setColor(0xCC000000.toInt()); cornerRadius = 24 * dp }
            elevation = 8 * dp
            addView(ImageView(context).apply { imageTintList = ColorStateList.valueOf(Color.WHITE) }, LinearLayout.LayoutParams((24 * dp).toInt(), (24 * dp).toInt()))
            val track = FrameLayout(context).apply { background = GradientDrawable().apply { setColor(0x4DFFFFFF); cornerRadius = 3 * dp } }
            track.addView(View(context), FrameLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT))
            addView(track, LinearLayout.LayoutParams((TRACK_DP * dp).toInt(), (6 * dp).toInt()).apply {
                marginStart = (10 * dp).toInt()
                marginEnd = (10 * dp).toInt()
            })
            addView(TextView(context).apply {
                setTextColor(Color.WHITE)
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f)
                minEms = 2
                gravity = Gravity.END
            })
            addView(TextView(context).apply {
                setTextColor(0xC8FFFFFF.toInt())
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
                setPadding((10 * dp).toInt(), 0, 0, 0)
            })
            container.addView(this, FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER))
        }
        handler.removeCallbacksAndMessages(bar)
        bar.animate().cancel()
        (bar.getChildAt(0) as ImageView).setImageResource(if (volume <= 0) R.drawable.baseline_volume_off_black_24 else R.drawable.tv_ic_volume)
        val fill = (bar.getChildAt(1) as FrameLayout).getChildAt(0)
        fill.background = GradientDrawable().apply { setColor(TvAccent.color or 0xFF000000.toInt()); cornerRadius = 3 * dp }
        fill.layoutParams = fill.layoutParams.apply { width = (TRACK_DP * dp).toInt() * volume.coerceIn(0, 100) / 100 }
        (bar.getChildAt(2) as TextView).text = "$volume%"
        (bar.getChildAt(3) as TextView).apply {
            text = hint.orEmpty()
            isVisible = !hint.isNullOrEmpty()
        }
        bar.alpha = 1f
        bar.isVisible = true
        bar.bringToFront()
        if (hideAfterMs > 0) hide(container, hideAfterMs)
    }

    fun hide(container: FrameLayout, afterMs: Long = 800L) {
        val bar = container.findViewWithTag<LinearLayout>(TAG) ?: return
        handler.removeCallbacksAndMessages(bar)
        handler.postAtTime({
            bar.animate().alpha(0f).setDuration(250).withEndAction { bar.isVisible = false }.start()
        }, bar, SystemClock.uptimeMillis() + afterMs)
    }

    fun isShown(container: FrameLayout): Boolean = container.findViewWithTag<LinearLayout>(TAG)?.let { it.isVisible && it.alpha > 0f } == true
}
