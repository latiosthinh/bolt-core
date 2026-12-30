package com.bolt.core

import com.bolt.core.model.WatchProgress
import com.bolt.core.net.HlsPlaylistRewriter
import com.bolt.core.platform.BoltLaunchUrl
import com.bolt.core.platform.FormFactor
import com.bolt.core.text.VietnameseText
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class BoltCoreTest {
    @Test
    fun formFactorResolvesTvTabletAndPhone() {
        assertEquals(FormFactor.TV, FormFactor.resolve(isTv = true, smallestWidthDp = 360))
        assertEquals(FormFactor.TABLET, FormFactor.resolve(isTv = false, smallestWidthDp = 768))
        assertEquals(FormFactor.PHONE, FormFactor.resolve(isTv = false, smallestWidthDp = 390))
    }

    @Test
    fun launchUrlEncodesApiAndPlatform() {
        val url = BoltLaunchUrl.build(
            "file:///android_asset/index.html",
            "http://127.0.0.1:7001",
            FormFactor.PHONE
        )
        assertEquals(
            "file:///android_asset/index.html?api=http%3A%2F%2F127.0.0.1%3A7001&platform=phone",
            url
        )
    }

    @Test
    fun vietnameseTextFoldsAndDedupes() {
        assertEquals("tien nghich", VietnameseText.fold("Tiên   Nghịch"))
        assertEquals("dau pha thuong khung", VietnameseText.fold("Đấu Phá Thương Khung"))
        assertEquals("phai song|1994", VietnameseText.dedupeKey("Phải Sống (1994)", 1994))
        assertEquals("phai song|1994", VietnameseText.dedupeKey("Phải Sống", 1994))
    }

    @Test
    fun watchProgressThresholdsMatchUi() {
        val resume = WatchProgress("m1", positionSec = 600, durationSec = 3600, updatedAtMs = 1L)
        assertTrue(resume.shouldResume)
        assertFalse(resume.isCompleted)

        val finished = WatchProgress("m2", positionSec = 3550, durationSec = 3600, updatedAtMs = 2L)
        assertTrue(finished.isCompleted)
        assertFalse(finished.shouldResume)

        val barelyStarted = WatchProgress("m3", positionSec = 10, durationSec = 3600, updatedAtMs = 3L)
        assertFalse(barelyStarted.shouldResume)
    }

    @Test
    fun hlsPlaylistRewriterResolvesRelativeAndKeyUris() {
        val m3u8 = """
            #EXTM3U
            #EXT-X-KEY:METHOD=AES-128,URI="key.bin"
            #EXTINF:6.0,
            seg-001.ts
            /abs/sub.m3u8
        """.trimIndent()

        val rewritten = HlsPlaylistRewriter.rewritePlaylist(
            m3u8,
            "https://cdn.example.com/hls/master.m3u8"
        ) { url, isManifest ->
            if (isManifest) "/hls/manifest.m3u8?url=$url" else "/hls/seg?url=$url"
        }

        assertTrue(rewritten.contains("""URI="/hls/seg?url=https://cdn.example.com/hls/key.bin""""))
        assertTrue(rewritten.contains("/hls/seg?url=https://cdn.example.com/hls/seg-001.ts"))
        assertTrue(rewritten.contains("/hls/manifest.m3u8?url=https://cdn.example.com/abs/sub.m3u8"))
    }
}
