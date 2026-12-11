package com.github.andreyasadchy.xtra.custom

import android.view.View
import com.github.andreyasadchy.xtra.R

/**
 * XtraPlus5-TV custom: the player's controls while seeking from the video (Left / Right with the
 * controls hidden): only the timeline, its times and the seek thumbnail / pill. The header, the
 * button rows, the clock and the tooltip are made invisible (not gone: the timeline stays exactly
 * where it is), and come back when the controls hide or the full controls are asked for.
 *
 * PlayerFragment owns one; [enter] can be called again at any time to re-hide what something else
 * showed in the meantime.
 */
class SeekOnlyHud(private val controls: View) {

    private val hidden = LinkedHashSet<View>()

    var active = false
        private set

    private fun targets(): List<View> = listOfNotNull<View>(
        controls.findViewById(R.id.topLeftLayout),
        controls.findViewById(R.id.tvTopRightAnchor),
        controls.findViewById(R.id.tvClock),
        controls.findViewById(R.id.tvTooltip),
        // the buttons of the row under the timeline (its times, at the end of the row, stay)
        controls.findViewById(R.id.bottomLeftLayout),
        controls.findViewById<View>(R.id.bottomRightLayout)?.parent as? View,
    )

    fun enter() {
        active = true
        targets().forEach { view ->
            if (view.visibility == View.VISIBLE) {
                view.visibility = View.INVISIBLE
                hidden.add(view)
            }
        }
    }

    fun exit() {
        active = false
        hidden.forEach { if (it.visibility == View.INVISIBLE) it.visibility = View.VISIBLE }
        hidden.clear()
    }
}
