package com.github.andreyasadchy.xtra.ui.tv

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TvPreviewSourceTest {

    @Test
    fun picksHighestVariantAtOrBelow360pAndSkipsAudioOnly() {
        val manifest = """
            #EXTM3U
            #EXT-X-TWITCH-INFO:NODE="video-edge"
            #EXT-X-MEDIA:TYPE=VIDEO,GROUP-ID="chunked",NAME="1080p60",AUTOSELECT=YES,DEFAULT=YES
            #EXT-X-STREAM-INF:BANDWIDTH=6500000,RESOLUTION=1920x1080,CODECS="avc1.64002a,mp4a.40.2",VIDEO="chunked"
            https://cdn.example/1080p60.m3u8
            #EXT-X-STREAM-INF:BANDWIDTH=1500000,RESOLUTION=852x480,CODECS="avc1.4D401F,mp4a.40.2",VIDEO="480p30"
            https://cdn.example/480p30.m3u8
            #EXT-X-STREAM-INF:BANDWIDTH=630000,RESOLUTION=640x360,CODECS="avc1.4D401F,mp4a.40.2",VIDEO="360p30"
            https://cdn.example/360p30.m3u8
            #EXT-X-STREAM-INF:BANDWIDTH=230000,RESOLUTION=284x160,CODECS="avc1.4D401F,mp4a.40.2",VIDEO="160p30"
            https://cdn.example/160p30.m3u8
            #EXT-X-STREAM-INF:BANDWIDTH=128000,CODECS="mp4a.40.2",VIDEO="audio_only"
            https://cdn.example/audio_only.m3u8
        """.trimIndent()

        assertEquals("https://cdn.example/360p30.m3u8", pickPreviewMediaVariantUrl(manifest))
    }

    @Test
    fun fallsBackToLowestVideoVariantWhenStreamHasNoTranscodes() {
        val manifest = """
            #EXTM3U
            #EXT-X-STREAM-INF:BANDWIDTH=6000000,RESOLUTION=1920x1080,CODECS="avc1.64002a,mp4a.40.2",VIDEO="chunked"
            https://cdn.example/1080p60.m3u8
            #EXT-X-STREAM-INF:BANDWIDTH=3000000,RESOLUTION=1280x720,CODECS="avc1.4D401F,mp4a.40.2",VIDEO="720p60"
            https://cdn.example/720p60.m3u8
            #EXT-X-STREAM-INF:BANDWIDTH=128000,CODECS="mp4a.40.2",VIDEO="audio_only"
            https://cdn.example/audio_only.m3u8
        """.trimIndent()

        assertEquals("https://cdn.example/720p60.m3u8", pickPreviewMediaVariantUrl(manifest))
    }

    @Test
    fun returnsNullWhenSeparateExternalAudioTrackIsDeclared() {
        val manifest = """
            #EXTM3U
            #EXT-X-MEDIA:TYPE=AUDIO,GROUP-ID="audio",NAME="Audio",URI="https://cdn.example/audio.m3u8"
            #EXT-X-STREAM-INF:BANDWIDTH=630000,RESOLUTION=640x360,AUDIO="audio"
            https://cdn.example/360p30_video_only.m3u8
        """.trimIndent()

        assertNull(pickPreviewMediaVariantUrl(manifest))
    }
}
