package com.github.andreyasadchy.xtra.custom

import android.graphics.drawable.GradientDrawable
import android.view.View
import android.widget.ImageView
import androidx.constraintlayout.widget.ConstraintLayout
import com.github.andreyasadchy.xtra.R

/**
 * XtraPlus5-TV custom (from Xtra5s): a favourite channel's profile picture gets a gold ring around
 * the outside and a gold star centred at the bottom, hanging slightly below. Used on the TV cards of
 * Following > Channels, channel search results and the live stream cards (replacing XtraPlus's small
 * accent-coloured star / "★" before the name). The favourites are XtraPlus's own (TvFavorites).
 */
object FavoriteBadge {

    const val GOLD = 0xFFFFC107.toInt()
    private const val RING_DP = 3
    private const val STAR_DP = 20

    /** Shows or hides the ring and star on [avatar], whose parent must be a ConstraintLayout. */
    fun show(avatar: ImageView, favorite: Boolean) {
        val layout = avatar.parent as? ConstraintLayout ?: return
        val density = layout.resources.displayMetrics.density
        val ringWidth = (RING_DP * density).toInt()
        val ring = layout.findViewById(R.id.xp5_favorite_ring) ?: View(layout.context).also { ring ->
            ring.id = R.id.xp5_favorite_ring
            ring.isClickable = false
            ring.isFocusable = false
            ring.background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setStroke(ringWidth, GOLD)
            }
            // a true border: around the outside of the picture, which stays fully visible
            layout.addView(ring, ConstraintLayout.LayoutParams(0, 0).apply {
                startToStart = avatar.id
                endToEnd = avatar.id
                topToTop = avatar.id
                bottomToBottom = avatar.id
            })
        }
        val star = layout.findViewById(R.id.xp5_favorite_star) ?: ImageView(layout.context).also { star ->
            star.id = R.id.xp5_favorite_star
            star.setImageResource(R.drawable.xp5_star)
            star.isClickable = false
            star.isFocusable = false
            star.importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            val size = (STAR_DP * density).toInt()
            layout.addView(star, ConstraintLayout.LayoutParams(size, size).apply {
                startToStart = avatar.id
                endToEnd = avatar.id
                bottomToBottom = avatar.id
            })
            star.translationY = (7 + RING_DP) * density // hangs slightly below the ring
        }
        val visible = favorite && avatar.visibility == View.VISIBLE
        ring.visibility = if (visible) View.VISIBLE else View.GONE
        star.visibility = if (visible) View.VISIBLE else View.GONE
        if (!visible) return
        val width = avatar.layoutParams.width.takeIf { it > 0 } ?: avatar.width
        val height = avatar.layoutParams.height.takeIf { it > 0 } ?: avatar.height.takeIf { it > 0 } ?: width
        if (width > 0) {
            val lp = ring.layoutParams
            if (lp.width != width + 2 * ringWidth || lp.height != height + 2 * ringWidth) {
                ring.layoutParams = lp.apply {
                    this.width = width + 2 * ringWidth
                    this.height = height + 2 * ringWidth
                }
            }
        }
        // the ring above the picture, the star above the ring
        if (layout.indexOfChild(ring) < layout.indexOfChild(avatar)) ring.bringToFront()
        if (layout.indexOfChild(star) != layout.childCount - 1) star.bringToFront()
    }
}
