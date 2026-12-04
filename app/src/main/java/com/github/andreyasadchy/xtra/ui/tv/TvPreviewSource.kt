package com.github.andreyasadchy.xtra.ui.tv

import android.content.Context
import android.os.SystemClock
import androidx.annotation.OptIn
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.hls.HlsMediaSource
import com.github.andreyasadchy.xtra.XtraApp
import com.github.andreyasadchy.xtra.player.lowlatency.OkHttpDataSource
import com.github.andreyasadchy.xtra.util.C
import com.github.andreyasadchy.xtra.util.TwitchApiHelper
import com.github.andreyasadchy.xtra.util.prefs
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.Request
import java.util.concurrent.ConcurrentHashMap

/**
 * Picks the best preview video media-playlist URL directly from an HLS multivariant playlist (preferring the
 * highest video rendition <= 360p, else the lowest video rendition), skipping audio-only entries.
 * Returns null if the playlist declares separate external audio tracks (`#EXT-X-MEDIA:TYPE=AUDIO` with `URI=`)
 * so ExoPlayer keeps full multivariant audio+video handling.
 */
internal fun pickPreviewMediaVariantUrl(multivariant: String): String? {
    val lines = multivariant.lineSequence().map { it.trim() }.toList()
    val hasSeparateAudioTrack = lines.any { line ->
        line.startsWith("#EXT-X-MEDIA:", ignoreCase = true) &&
            line.contains("TYPE=AUDIO", ignoreCase = true) &&
            line.contains("URI=", ignoreCase = true)
    }
    if (hasSeparateAudioTrack) return null

    data class Variant(val url: String, val height: Int, val bandwidth: Int)
    val variants = mutableListOf<Variant>()
    val resRegex = Regex("""RESOLUTION=\d+x(\d+)""", RegexOption.IGNORE_CASE)
    val bwRegex = Regex("""BANDWIDTH=(\d+)""", RegexOption.IGNORE_CASE)

    var i = 0
    while (i < lines.size) {
        val line = lines[i]
        if (line.startsWith("#EXT-X-STREAM-INF:", ignoreCase = true)) {
            val isAudioOnly = line.contains("VIDEO=\"audio_only\"", ignoreCase = true) ||
                line.contains("NAME=\"audio_only\"", ignoreCase = true)
            var nextUrl: String? = null
            var j = i + 1
            while (j < lines.size) {
                val cand = lines[j]
                if (cand.startsWith("#EXT-X-STREAM-INF:", ignoreCase = true)) break
                if (cand.startsWith("http://", ignoreCase = true) || cand.startsWith("https://", ignoreCase = true)) {
                    nextUrl = cand
                    break
                }
                j++
            }
            if (!isAudioOnly && nextUrl != null) {
                val height = resRegex.find(line)?.groupValues?.get(1)?.toIntOrNull() ?: 0
                val bandwidth = bwRegex.find(line)?.groupValues?.get(1)?.toIntOrNull() ?: 0
                if (height > 0) {
                    variants.add(Variant(nextUrl, height, bandwidth))
                }
            }
            i = j
        } else {
            i++
        }
    }
    if (variants.isEmpty()) return null

    val under360 = variants.filter { it.height <= 360 }
    return if (under360.isNotEmpty()) {
        under360.maxWith(compareBy<Variant> { it.height }.thenBy { it.bandwidth }).url
    } else {
        variants.minWith(compareBy<Variant> { it.height }.thenBy { it.bandwidth }).url
    }
}

/**
 * Playlist of the live previews: like the VAFT userscript, the player types that get fewer ads are tried first
 * and the first one without an ad playing is used.
 */
object TvPreviewSource {

    // autoplay first: the player type of the previews on the website, it starts fast in low quality
    private val PLAYER_TYPES = listOf(
        "android" to "autoplay",
        "web" to "picture-by-picture",
        "web" to "embed",
        "web" to "thunderdome",
        "web" to "popout",
        "web" to "site",
    )

    private const val PREVIEW_CACHE_TTL_MS = 5 * 60_000L
    private const val PREVIEW_CACHE_MAX_ENTRIES = 64
    private const val PREVIEW_PREFETCH_LIMIT = 2

    private data class CachedPreview(
        val url: String,
        val expiresAtMs: Long,
    )

    private val previewCache = ConcurrentHashMap<String, CachedPreview>()
    private val inFlightRequests = ConcurrentHashMap<String, CompletableDeferred<String?>>()
    private val prefetchScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    @Volatile
    private var prefetchJob: Job? = null

    data class BackupPlaylist(
        val url: String,
        val adFree: Boolean,
    )

    /** A list that plays previews: they are all released when a player opens or another screen previews. */
    interface Previewer {
        fun stopPreview()
        fun releasePreview() = stopPreview()
    }

    private val previewers = java.util.Collections.newSetFromMap(java.util.WeakHashMap<Previewer, Boolean>())

    fun register(previewer: Previewer) {
        previewers.add(previewer)
    }

    /** Releases preview ExoPlayers held by other browsing screens so at most one preview player stays in RAM. */
    fun releaseOthers(active: Previewer) {
        previewers.toList().forEach {
            if (it !== active) {
                it.releasePreview()
            }
        }
    }

    /** Stops active preview playback across browsing screens without releasing warm players. */
    fun stopAll() {
        cancelPrefetch()
        previewers.toList().forEach { it.stopPreview() }
    }

    /** Releases all preview ExoPlayers immediately (e.g. when entering a real player or backgrounding the app). */
    fun releaseAll() {
        cancelPrefetch()
        previewers.toList().forEach { it.releasePreview() }
    }

    fun cancelPrefetch() {
        prefetchJob?.cancel()
        prefetchJob = null
    }

    fun invalidate(channelLogin: String) {
        val prefix = "${channelLogin.lowercase()}|"
        previewCache.keys.forEach { key ->
            if (key.startsWith(prefix)) {
                previewCache.remove(key)
            }
        }
    }

    fun clearCache() {
        cancelPrefetch()
        previewCache.clear()
    }

    /**
     * Text-only background prefetch of ad-free preview playlist URLs for adjacent cards (no video bytes,
     * no ExoPlayer, no hardware decoder). Deduplicated against active [getPlaylistUrl] calls.
     */
    fun prefetch(context: Context, logins: List<String>) {
        val appCtx = context.applicationContext
        if (suspended || !appCtx.prefs().getBoolean(C.UI_TV_PREVIEW, true)) return
        val targets = logins.asSequence()
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinctBy { it.lowercase() }
            .take(PREVIEW_PREFETCH_LIMIT)
            .toList()
        if (targets.isEmpty()) return
        val modeKey = cacheModeKey(appCtx)
        val now = SystemClock.elapsedRealtime()
        val uncached = targets.filter { login ->
            val key = "${login.lowercase()}|$modeKey"
            val cached = previewCache[key]
            (cached == null || cached.expiresAtMs <= now) && !inFlightRequests.containsKey(key)
        }
        if (uncached.isEmpty()) return
        prefetchJob?.cancel()
        prefetchJob = prefetchScope.launch {
            for (login in uncached) {
                if (suspended) break
                runCatching { getPlaylistUrl(appCtx, login) }
            }
        }
    }

    /** True while a player or the multi-stream is on screen: the lists behind it play no preview. */
    var suspended = false
        set(value) {
            field = value
            if (value) {
                releaseAll()
            }
        }

    /** Told when a preview with sound starts and stops, the stream kept in the background is silenced meanwhile. */
    var onPreviewSound: ((Boolean) -> Unit)? = null

    fun notifyPreviewSound(context: Context, playing: Boolean) {
        if (hasSound(context)) {
            onPreviewSound?.invoke(playing)
        }
    }

    /** Default delay between the focus on a card and the start of its preview (and card expansion). */
    const val START_DELAY = 250L

    fun startDelayMs(context: Context): Long =
        (context.prefs().getString(C.TV_PREVIEW_DELAY, "250")?.toLongOrNull() ?: START_DELAY)
            .coerceIn(250L, 10_000L)

    /**
     * Player of the previews: 360p with a 250 ms startup buffer, chunkless HLS preparation, and warm
     * OkHttp connection reuse for near-instant first frame rendering.
     */
    @OptIn(UnstableApi::class)
    fun createPlayer(context: Context): ExoPlayer {
        val wantSound = hasSound(context)
        val app = context.applicationContext as XtraApp
        val renderersFactory = androidx.media3.exoplayer.DefaultRenderersFactory(context).setEnableDecoderFallback(true)
        val loadControl = DefaultLoadControl.Builder()
            .setBufferDurationsMs(
                /* minBufferMs = */ 2_000,
                /* maxBufferMs = */ 6_000,
                /* bufferForPlaybackMs = */ 250,
                /* bufferForPlaybackAfterRebufferMs = */ 600,
            )
            .build()
        val dataSourceFactory = OkHttpDataSource.Factory(app.xtraModule.okHttpClient.value, null, null, null, null) { false }
        val mediaSourceFactory = HlsMediaSource.Factory(dataSourceFactory)
            .setAllowChunklessPreparation(true)
        return ExoPlayer.Builder(context, renderersFactory)
            .setLoadControl(loadControl)
            .setMediaSourceFactory(mediaSourceFactory)
            .setVideoChangeFrameRateStrategy(androidx.media3.common.C.VIDEO_CHANGE_FRAME_RATE_STRATEGY_OFF)
            .build().also {
                it.volume = if (wantSound) 1f else 0f
                it.repeatMode = Player.REPEAT_MODE_OFF
                it.trackSelectionParameters = it.trackSelectionParameters.buildUpon()
                    .setMaxVideoSize(640, 360)
                    .setTrackTypeDisabled(androidx.media3.common.C.TRACK_TYPE_AUDIO, !wantSound)
                    .build()
            }
    }

    fun hasSound(context: Context) = context.prefs().getBoolean(C.UI_TV_PREVIEW_SOUND, false)

    private fun cacheModeKey(context: Context): String {
        val prefs = context.prefs()
        val useCustomProxy = prefs.getBoolean(C.PLAYER_USE_CUSTOM_PROXY, false)
        val customProxyMode = prefs.getString(C.PLAYER_CUSTOM_PROXY_MODE, "0") ?: "0"
        val useStreamProxy = prefs.getBoolean(C.PLAYER_USE_STREAM_PROXY, false)
        val adblock = TvExperimentalAdblock.isSwapAdblockEnabled(context)
        return "$useCustomProxy:$customProxyMode:$useStreamProxy:$adblock"
    }

    private fun putCache(cacheKey: String, url: String) {
        val now = SystemClock.elapsedRealtime()
        if (previewCache.size >= PREVIEW_CACHE_MAX_ENTRIES) {
            previewCache.entries.removeIf { it.value.expiresAtMs <= now }
            if (previewCache.size >= PREVIEW_CACHE_MAX_ENTRIES) {
                previewCache.entries.minByOrNull { it.value.expiresAtMs }?.key?.let { previewCache.remove(it) }
            }
        }
        previewCache[cacheKey] = CachedPreview(url = url, expiresAtMs = now + PREVIEW_CACHE_TTL_MS)
    }

    private suspend fun resolveSwapTypes(context: Context, includeSiteTail: Boolean): List<Pair<String, String>> {
        val xtraModule = (context.applicationContext as XtraApp).xtraModule
        val configured = runCatching {
            xtraModule.playerRepository.getVideoSwapItems(context)
                .filter { it.enabled && !it.platform.isNullOrBlank() && !it.playerType.isNullOrBlank() }
                .sortedBy { it.position }
                .map { it.platform!! to it.playerType!! }
        }.getOrDefault(emptyList())
        val base = (configured + com.github.andreyasadchy.xtra.repository.PlayerRepository.DEFAULT_VIDEO_SWAP).distinct()
        return if (includeSiteTail) (base + ("web" to "site")).distinct() else base
    }

    private suspend fun fetchStreamCandidateUrl(
        context: Context,
        channelLogin: String,
        platform: String,
        playerType: String,
        supportedCodecs: String?,
        includeAccountToken: Boolean,
    ): String? {
        val xtraModule = (context.applicationContext as XtraApp).xtraModule
        val prefs = context.prefs()
        return try {
            xtraModule.playerRepository.loadStreamPlaylistUrl(
                context = context,
                networkLibrary = prefs.getString(C.NETWORK_LIBRARY, C.OKHTTP),
                gqlHeaders = if (platform == "web") {
                    TwitchApiHelper.getGQLWebHeaders(context, includeAccountToken)
                } else {
                    TwitchApiHelper.getGQLHeaders(context, includeAccountToken)
                },
                channelLogin = channelLogin,
                platform = platform,
                playerType = playerType,
                supportedCodecs = supportedCodecs,
                proxyPlaybackAccessToken = false,
                proxyHost = null,
                proxyPort = null,
                proxyUser = null,
                proxyPassword = null,
                proxyTimeout = null,
                enableIntegrity = false,
            )
        } catch (e: Exception) {
            null
        }
    }

    private enum class ProbeResult {
        AD_FREE,
        HAS_ADS,
        UNREACHABLE,
    }

    private data class ProbeOutcome(
        val result: ProbeResult,
        val directMediaUrl: String? = null,
    )

    private suspend fun probePlaylist(client: okhttp3.OkHttpClient, multivariantUrl: String): ProbeOutcome = withContext(Dispatchers.IO) {
        try {
            val multivariant = client.newCall(Request.Builder().url(multivariantUrl).build()).execute().use { resp ->
                if (!resp.isSuccessful) return@withContext ProbeOutcome(ProbeResult.UNREACHABLE)
                resp.body.string()
            }
            val directMediaUrl = pickPreviewMediaVariantUrl(multivariant)
            val probeUrl = directMediaUrl
                ?: multivariant.lineSequence().lastOrNull { it.startsWith("http") }
                ?: return@withContext ProbeOutcome(ProbeResult.UNREACHABLE)
            val media = client.newCall(Request.Builder().url(probeUrl).build()).execute().use { resp ->
                if (!resp.isSuccessful) return@withContext ProbeOutcome(ProbeResult.UNREACHABLE)
                resp.body.string()
            }
            val hasAd = media.contains("stitched-ad", true) ||
                media.contains("X-TV-TWITCH-AD", true) ||
                media.contains("twitch-stitched-ad", true) ||
                media.contains("COMMERCIAL-BREAK", true) ||
                media.contains("/stitched/", true)
            if (hasAd) {
                ProbeOutcome(ProbeResult.HAS_ADS)
            } else {
                ProbeOutcome(ProbeResult.AD_FREE, directMediaUrl ?: multivariantUrl)
            }
        } catch (_: Exception) {
            ProbeOutcome(ProbeResult.UNREACHABLE)
        }
    }

    suspend fun getPlaylistUrl(context: Context, channelLogin: String): String? {
        val appCtx = context.applicationContext
        val cacheKey = "${channelLogin.lowercase()}|${cacheModeKey(appCtx)}"
        val now = SystemClock.elapsedRealtime()
        previewCache[cacheKey]?.takeIf { it.expiresAtMs > now }?.let { return it.url }

        inFlightRequests[cacheKey]?.let { existing ->
            return existing.await()
        }
        val deferred = CompletableDeferred<String?>()
        val prev = inFlightRequests.putIfAbsent(cacheKey, deferred)
        if (prev != null) {
            return prev.await()
        }
        return try {
            val (resolvedUrl, cacheable) = resolvePlaylistUrlUncached(appCtx, channelLogin)
            if (resolvedUrl != null && cacheable) {
                putCache(cacheKey, resolvedUrl)
            }
            deferred.complete(resolvedUrl)
            resolvedUrl
        } catch (t: Throwable) {
            deferred.complete(null)
            throw t
        } finally {
            inFlightRequests.remove(cacheKey, deferred)
        }
    }

    private suspend fun resolvePlaylistUrlUncached(context: Context, channelLogin: String): Pair<String?, Boolean> {
        val app = context.applicationContext as XtraApp
        val xtraModule = app.xtraModule
        val prefs = context.prefs()
        val client = xtraModule.okHttpClient.value
        val useCustomProxy = prefs.getBoolean(C.PLAYER_USE_CUSTOM_PROXY, false)
        val customProxyAdsOnly = useCustomProxy && prefs.getString(C.PLAYER_CUSTOM_PROXY_MODE, "0") == "1"
        val useStreamProxy = prefs.getBoolean(C.PLAYER_USE_STREAM_PROXY, false)
        val adblock = TvExperimentalAdblock.isSwapAdblockEnabled(context)

        var fallback: String? = null

        if (useCustomProxy) {
            val customProxies = runCatching {
                xtraModule.playerRepository.getCustomProxies()
                    .filter { it.enabled && !it.url.isNullOrBlank() }
                    .sortedBy { it.position }
            }.getOrDefault(emptyList())
            for (proxy in customProxies) {
                val url = com.github.andreyasadchy.xtra.ui.player.ExoPlayerService.buildCustomProxyUrl(context, proxy, channelLogin)
                    ?: continue
                val host = runCatching {
                    val raw = proxy.url ?: ""
                    (android.net.Uri.parse(raw).takeIf { it.host != null } ?: android.net.Uri.parse("https://$raw")).host?.removePrefix("www.")
                }.getOrNull()
                if (host != null && TvProxyStatus.isFailed(host)) continue
                val outcome = probePlaylist(client, url)
                when (outcome.result) {
                    ProbeResult.AD_FREE -> return (outcome.directMediaUrl ?: url) to true
                    ProbeResult.HAS_ADS -> {
                        if (fallback == null) fallback = url
                        if (!customProxyAdsOnly && !adblock) return url to false
                    }
                    ProbeResult.UNREACHABLE -> {
                        if (host != null) TvProxyStatus.markFailed(host)
                    }
                }
            }
        }

        if (useStreamProxy) {
            val streamProxies = runCatching {
                xtraModule.playerRepository.getStreamProxies()
                    .filter {
                        it.enabled && !it.host.isNullOrBlank() && it.port != null &&
                            (it.proxyPlaybackAccessToken || it.proxyMultivariantPlaylist || it.proxyMediaPlaylist)
                    }
                    .sortedBy { it.position }
            }.getOrDefault(emptyList())
            for (proxy in streamProxies) {
                val url = runCatching {
                    com.github.andreyasadchy.xtra.ui.player.ExoPlayerService.loadStreamPlaylistUrl(
                        context = app,
                        xtraModule = xtraModule,
                        channelLogin = channelLogin,
                        streamProxy = proxy,
                        allowSwapPlus = false,
                    )
                }.getOrNull() ?: continue
                if (!adblock) return url to true
                if (fallback == null) fallback = url
                val outcome = probePlaylist(client, url)
                if (outcome.result == ProbeResult.AD_FREE) {
                    return (outcome.directMediaUrl ?: url) to true
                }
            }
        }

        if (!adblock && !customProxyAdsOnly) {
            if (fallback != null) return fallback to false
            val platform = prefs.getString(C.TOKEN_PLATFORM, "web") ?: "web"
            val playerType = prefs.getString(C.TOKEN_PLAYER_TYPE, "site") ?: "site"
            val includeToken = prefs.getBoolean(C.TOKEN_INCLUDE_TOKEN_STREAM, true)
            val url = fetchStreamCandidateUrl(context, channelLogin, platform, playerType, "h264", includeToken)
            return url to (url != null)
        }
        val types = resolveSwapTypes(context, includeSiteTail = true)
        // Fetch Video Swap candidates anonymously so Twitch does not stitch account-targeted ads onto every backup
        for ((platform, playerType) in types) {
            val url = fetchStreamCandidateUrl(
                context = context,
                channelLogin = channelLogin,
                platform = platform,
                playerType = playerType,
                supportedCodecs = "h264",
                includeAccountToken = false,
            ) ?: continue
            if (fallback == null) {
                fallback = url
            }
            val outcome = probePlaylist(client, url)
            if (outcome.result == ProbeResult.AD_FREE) {
                return (outcome.directMediaUrl ?: url) to true
            }
        }
        // Subscriber-only / restricted broadcast fallback if anonymous requests returned nothing
        if (fallback == null && prefs.getBoolean(C.TOKEN_INCLUDE_TOKEN_STREAM, true)) {
            for ((platform, playerType) in types) {
                val url = fetchStreamCandidateUrl(
                    context = context,
                    channelLogin = channelLogin,
                    platform = platform,
                    playerType = playerType,
                    supportedCodecs = "h264",
                    includeAccountToken = true,
                ) ?: continue
                if (fallback == null) {
                    fallback = url
                }
                val outcome = probePlaylist(client, url)
                if (outcome.result == ProbeResult.AD_FREE) {
                    return (outcome.directMediaUrl ?: url) to true
                }
            }
        }
        // Do not cache fallback URLs that had ads so the next preview tries fresh ad-free candidates
        return fallback to false
    }

    /**
     * Multi-stream: playlist of the backup player types while an ad plays on the normal one, autoplay first like the
     * video swap of the player (their qualities are limited, it is only for the time of the ad).
     * Requested anonymously (`includeAccountToken = false`) so Twitch does not stitch account-targeted ads onto backups.
     */
    suspend fun findBackupPlaylist(context: Context, channelLogin: String): BackupPlaylist? {
        val xtraModule = (context.applicationContext as XtraApp).xtraModule
        val prefs = context.prefs()
        val codecs = prefs.getString(C.TOKEN_SUPPORTED_CODECS, "av1,h265,h264")
        val types = resolveSwapTypes(context, includeSiteTail = false)
        var fallback: String? = null
        for ((platform, playerType) in types) {
            val url = fetchStreamCandidateUrl(
                context = context,
                channelLogin = channelLogin,
                platform = platform,
                playerType = playerType,
                supportedCodecs = codecs,
                includeAccountToken = false,
            ) ?: continue
            if (fallback == null) {
                fallback = url
            }
            if (!hasAds(xtraModule.okHttpClient.value, url)) {
                return BackupPlaylist(url = url, adFree = true)
            }
        }
        if (fallback == null && prefs.getBoolean(C.TOKEN_INCLUDE_TOKEN_STREAM, true)) {
            for ((platform, playerType) in types) {
                val url = fetchStreamCandidateUrl(
                    context = context,
                    channelLogin = channelLogin,
                    platform = platform,
                    playerType = playerType,
                    supportedCodecs = codecs,
                    includeAccountToken = true,
                ) ?: continue
                if (fallback == null) {
                    fallback = url
                }
                if (!hasAds(xtraModule.okHttpClient.value, url)) {
                    return BackupPlaylist(url = url, adFree = true)
                }
            }
        }
        return fallback?.let { BackupPlaylist(url = it, adFree = false) }
    }

    suspend fun getBackupPlaylistUrl(context: Context, channelLogin: String): String? {
        return findBackupPlaylist(context, channelLogin)?.url
    }

    /** True when the stream of this playlist plays an ad now. */
    suspend fun playlistHasAds(context: Context, multivariantUrl: String): Boolean {
        return hasAds((context.applicationContext as XtraApp).xtraModule.okHttpClient.value, multivariantUrl)
    }

    /** Looks at the media playlist of the lowest quality for the marks of an ad (VAFT does the same). */
    private suspend fun hasAds(client: okhttp3.OkHttpClient, multivariantUrl: String): Boolean = withContext(Dispatchers.IO) {
        try {
            val multivariant = client.newCall(Request.Builder().url(multivariantUrl).build()).execute().use { it.body.string() }
            val mediaUrl = multivariant.lineSequence().lastOrNull { it.startsWith("http") } ?: return@withContext false
            val media = client.newCall(Request.Builder().url(mediaUrl).build()).execute().use { it.body.string() }
            media.contains("stitched-ad", true) ||
                media.contains("X-TV-TWITCH-AD", true) ||
                media.contains("twitch-stitched-ad", true) ||
                media.contains("COMMERCIAL-BREAK", true) ||
                media.contains("/stitched/", true)
        } catch (e: Exception) {
            false
        }
    }

    /** Zero-network check of the currently loaded HLS manifest tags already in RAM inside ExoPlayer. */
    fun manifestHasAds(player: Player): Boolean {
        val playlist = (player.currentManifest as? androidx.media3.exoplayer.hls.HlsManifest)?.mediaPlaylist ?: return false
        return playlist.tags.any {
            it.contains("stitched-ad", true) ||
                it.contains("X-TV-TWITCH-AD", true) ||
                it.contains("twitch-stitched-ad", true) ||
                it.contains("COMMERCIAL-BREAK", true)
        }
    }

    /**
     * Lightweight mid-preview ad guard: inspects the already-parsed HLS manifest tags on [Player.Listener.onTimelineChanged]
     * (zero extra network polling) and hot-swaps the same preview [ExoPlayer] to an ad-free backup playlist if Twitch
     * injects an ad after ~15–30 s. Cooldown + cap prevent any loop or overhead.
     */
    fun createPreviewAdGuard(
        context: Context,
        scope: kotlinx.coroutines.CoroutineScope,
        player: ExoPlayer,
        channelLogin: String,
        wantSound: () -> Boolean,
        isStillActive: () -> Boolean,
    ): Pair<Player.Listener, () -> Unit>? {
        val appCtx = context.applicationContext
        if (!TvExperimentalAdblock.isSwapAdblockEnabled(appCtx) && !TvExperimentalAdblock.isAnyProxyEnabled(appCtx)) {
            return null
        }
        var swapJob: kotlinx.coroutines.Job? = null
        var lastSwapAttemptMs = 0L
        var swapAttempts = 0
        var adMuted = false

        val listener = object : Player.Listener {
            override fun onPlayerError(error: androidx.media3.common.PlaybackException) {
                invalidate(channelLogin)
            }

            override fun onTimelineChanged(timeline: androidx.media3.common.Timeline, reason: Int) {
                if (!isStillActive()) return
                val hasAdNow = manifestHasAds(player)
                if (!hasAdNow) {
                    if (adMuted) {
                        adMuted = false
                        player.volume = if (wantSound()) 1f else 0f
                    }
                    return
                }
                invalidate(channelLogin)
                if (!adMuted) {
                    adMuted = true
                    player.volume = 0f
                }
                val now = android.os.SystemClock.elapsedRealtime()
                if (swapJob?.isActive == true || swapAttempts >= 3 || now - lastSwapAttemptMs < 18_000L) {
                    return
                }
                lastSwapAttemptMs = now
                swapAttempts++
                swapJob = scope.launch {
                    val backup = findBackupPlaylist(appCtx, channelLogin)
                    if (backup != null && backup.adFree) {
                        withContext(Dispatchers.Main) {
                            if (!isStillActive()) return@withContext
                            adMuted = false
                            player.volume = if (wantSound()) 1f else 0f
                            player.setMediaItem(
                                androidx.media3.common.MediaItem.Builder()
                                    .setUri(backup.url)
                                    .setMimeType(androidx.media3.common.MimeTypes.APPLICATION_M3U8)
                                    .build()
                            )
                            player.prepare()
                            player.playWhenReady = true
                        }
                    }
                }
            }
        }
        val cancel: () -> Unit = {
            swapJob?.cancel()
            swapJob = null
        }
        return listener to cancel
    }
}
