package com.github.andreyasadchy.xtra.custom

import android.os.Handler
import android.os.Looper
import android.view.HapticFeedbackConstants
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
import kotlin.math.abs

/**
 * XtraPlus5-TV custom (Xtra5s / DankChat5-DS's hold-and-slide volume), for the touchpad of a TV keyboard or a mouse:
 * press and hold the click on a video, then slide left / right to change its volume; half the video's width is 0 to
 * 100 %. A quick click is left to [onClick].
 *
 * [onTouch] is called first for every touch of the view. It returns true when the touch is the volume slide.
 */
class HoldSlideVolume(
    private val view: View,
    private val canStart: () -> Boolean,
    private val startVolume: () -> Int,
    private val onVolume: (volume: Int) -> Unit,
    private val onEnd: (volume: Int) -> Unit,
    /** Cancels the view's own handling of the touch when the hold starts (a tap, a drag...). */
    private val cancelOwn: ((MotionEvent) -> Unit)? = null,
    private val onClick: (() -> Unit)? = null,
) {
    private val handler = Handler(Looper.getMainLooper())
    private var pending: Runnable? = null
    private var adjusting = false
    private var passing = false
    private var clickable = false
    private var downX = 0f
    private var downY = 0f
    private var start = 100
    private var volume = 100

    fun onTouch(event: MotionEvent): Boolean {
        if (passing) return false
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                cancelPending()
                adjusting = false
                clickable = true
                if (!canStart()) return false
                downX = event.rawX
                downY = event.rawY
                val down = MotionEvent.obtain(event)
                pending = Runnable {
                    pending = null
                    begin(down)
                    down.recycle()
                }.also { handler.postDelayed(it, ViewConfiguration.getLongPressTimeout().toLong()) }
                return false
            }
            MotionEvent.ACTION_MOVE -> {
                if (adjusting) {
                    val change = ((event.rawX - downX) / (view.width / 2f).coerceAtLeast(1f) * 100).toInt()
                    val next = (start + change).coerceIn(0, 100)
                    if (next != volume) {
                        volume = next
                        onVolume(volume)
                    }
                    return true
                }
                // moving before the hold: a drag, not a hold
                val slop = ViewConfiguration.get(view.context).scaledTouchSlop
                if (abs(event.rawX - downX) > slop || abs(event.rawY - downY) > slop) {
                    cancelPending()
                    clickable = false
                }
                return false
            }
            MotionEvent.ACTION_UP -> {
                val wasPending = pending != null
                cancelPending()
                if (adjusting) {
                    adjusting = false
                    onEnd(volume)
                    return true
                }
                if (wasPending && clickable) onClick?.invoke()
                return false
            }
            MotionEvent.ACTION_CANCEL -> {
                cancelPending()
                if (adjusting) {
                    adjusting = false
                    onEnd(volume)
                    return true
                }
                return false
            }
            MotionEvent.ACTION_POINTER_DOWN, MotionEvent.ACTION_POINTER_UP -> {
                if (!adjusting) cancelPending()
                return adjusting
            }
        }
        return adjusting
    }

    private fun cancelPending() {
        pending?.let { handler.removeCallbacks(it) }
        pending = null
    }

    private fun begin(down: MotionEvent) {
        if (!view.isAttachedToWindow || !canStart()) return
        cancelOwn?.let { cancel ->
            passing = true
            try {
                MotionEvent.obtain(down).apply { action = MotionEvent.ACTION_CANCEL }.let {
                    cancel(it)
                    it.recycle()
                }
            } finally {
                passing = false
            }
        }
        view.isPressed = false
        adjusting = true
        start = startVolume().coerceIn(0, 100)
        volume = start
        view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
        onVolume(volume)
    }
}
