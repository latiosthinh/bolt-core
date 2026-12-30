package com.bolt.core.net

/**
 * Pure-Kotlin HLS playlist URL resolver shared by Android and iOS/iPadOS proxy layers.
 */
object HlsPlaylistRewriter {
    fun resolveUrl(baseUrl: String, relativeOrAbsolute: String): String {
        val ref = relativeOrAbsolute.trim()
        if (ref.startsWith("http://", ignoreCase = true) || ref.startsWith("https://", ignoreCase = true)) {
            return ref
        }
        val schemeEnd = baseUrl.indexOf("://")
        if (schemeEnd < 0) return ref
        val hostStart = schemeEnd + 3
        val pathStart = baseUrl.indexOf('/', hostStart)
        val origin = if (pathStart >= 0) baseUrl.substring(0, pathStart) else baseUrl
        if (ref.startsWith("//")) {
            return baseUrl.substring(0, schemeEnd + 1) + ref
        }
        if (ref.startsWith("/")) {
            return origin + ref
        }
        val cleanBase = baseUrl.substringBefore('?').substringBefore('#')
        val lastSlash = cleanBase.lastIndexOf('/')
        val dir = if (lastSlash >= hostStart) cleanBase.substring(0, lastSlash + 1) else "$origin/"
        return dir + ref
    }

    /** Rewrites non-comment media/variant lines in an m3u8 playlist through [proxyTransform]. */
    fun rewritePlaylist(
        playlist: String,
        playlistUrl: String,
        proxyTransform: (resolvedUrl: String, isManifest: Boolean) -> String
    ): String = playlist.lineSequence().joinToString("\n") { line ->
        val trimmed = line.trim()
        when {
            trimmed.isEmpty() -> line
            trimmed.startsWith("#") -> rewriteUriAttributes(line, playlistUrl, proxyTransform)
            else -> {
                val resolved = resolveUrl(playlistUrl, trimmed)
                val isManifest = resolved.substringBefore('?').endsWith(".m3u8", ignoreCase = true)
                proxyTransform(resolved, isManifest)
            }
        }
    }

    private val URI_ATTR = Regex("""URI="([^"]+)"""")

    private fun rewriteUriAttributes(
        line: String,
        playlistUrl: String,
        proxyTransform: (String, Boolean) -> String
    ): String = URI_ATTR.replace(line) { m ->
        val resolved = resolveUrl(playlistUrl, m.groupValues[1])
        val isManifest = resolved.substringBefore('?').endsWith(".m3u8", ignoreCase = true)
        """URI="${proxyTransform(resolved, isManifest)}""""
    }
}
