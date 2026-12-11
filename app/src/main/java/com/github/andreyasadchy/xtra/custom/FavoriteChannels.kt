package com.github.andreyasadchy.xtra.custom

import android.content.Context
import android.view.ViewGroup
import android.widget.LinearLayout
import androidx.core.content.edit
import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.github.andreyasadchy.xtra.model.ui.User
import com.github.andreyasadchy.xtra.repository.datasource.FollowedChannelsDataSource
import com.github.andreyasadchy.xtra.ui.tv.TvFavorites
import com.github.andreyasadchy.xtra.util.prefs
import com.google.android.material.materialswitch.MaterialSwitch

/**
 * XtraPlus5-TV custom (from Xtra5s): "Favourites first" on Following > Channels.
 *  - A switch in the Channels sort panel, saved, on by default; the list loads again when it changes.
 *  - When on, every followed channel is loaded at once (the list normally loads 100 at a time, so a
 *    favourite further down couldn't move up), the favourites (XtraPlus's starred channels) are grouped
 *    at the top, and both groups use the sort and order picked in the panel.
 *  - When off, the list is exactly as in XtraPlus.
 * Hooks: FollowedChannelsViewModel (the data source goes through [wrap]), FollowedChannelsSortDialog (the switch).
 * Starring a channel already reloads the list (FollowedChannelsFragment), which regroups it.
 */
object FavoriteChannels {

    const val PREF = "xp5_channels_favorites_first"
    private const val MAX_PAGES = 50 // 100 channels each

    fun enabled(context: Context) = context.prefs().getBoolean(PREF, true)

    /** [sort] / [order] as the data source takes them ("last_broadcast", "created_at", "login" / "desc", "asc"). */
    fun wrap(context: Context, source: PagingSource<Int, User>, sort: String, order: String): PagingSource<Int, User> =
        if (enabled(context)) FavoritesFirst(source, sort, order) else source

    /** The favourites first, each group keeping the order of [sorted]. */
    internal fun group(sorted: List<User>, isFavorite: (User) -> Boolean): List<User> = sorted.sortedBy { if (isFavorite(it)) 0 else 1 }

    private class FavoritesFirst(
        private val inner: PagingSource<Int, User>,
        private val sort: String,
        private val order: String,
    ) : PagingSource<Int, User>() {

        init {
            inner.registerInvalidatedCallback { invalidate() }
        }

        override fun getRefreshKey(state: PagingState<Int, User>): Int? = null

        override suspend fun load(params: LoadParams<Int>): LoadResult<Int, User> {
            if (params.key != null) return LoadResult.Page(emptyList(), null, null)
            val all = ArrayList<User>()
            var key: Int? = null
            var pages = 0
            while (true) {
                val result = if (pages == 0) {
                    inner.load(LoadParams.Refresh(null, params.loadSize, false))
                } else {
                    inner.load(LoadParams.Append(key!!, params.loadSize, false))
                }
                val page = result as? LoadResult.Page<Int, User>
                if (page == null) {
                    if (all.isEmpty()) return result
                    break // keep what loaded
                }
                all.addAll(page.data)
                pages++
                key = page.nextKey ?: break
                if (pages >= MAX_PAGES) break
            }
            val unique = all.distinctBy { it.id ?: it.login ?: it.hashCode().toString() }
            val sorted = FollowedChannelsDataSource.sortBase(unique, sort, order)
            return LoadResult.Page(group(sorted) { TvFavorites.isFavorite(it.login) }, null, null)
        }
    }

    /** The switch, added to the sort panel's [column] at [index]; [onChanged] reloads the list. */
    fun addSwitch(column: LinearLayout, index: Int, onChanged: () -> Unit) {
        val context = column.context
        val switch = MaterialSwitch(context).apply {
            text = "Favourites first"
            isChecked = enabled(context)
            isFocusable = true
            setOnCheckedChangeListener { _, checked ->
                context.prefs().edit { putBoolean(PREF, checked) }
                onChanged()
            }
        }
        val dp = context.resources.displayMetrics.density
        column.addView(switch, index, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
            topMargin = (8 * dp).toInt()
            marginStart = (5 * dp).toInt()
        })
    }
}
