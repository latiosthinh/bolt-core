package com.bolt.core.model

/**
 * Canonical cross-platform domain models shared by CineBolt and AniBolt across Android, iOS, and iPadOS.
 */
enum class MediaType(val wireValue: String) {
    MOVIE("movie"),
    SERIES("series");

    companion object {
        fun fromWire(value: String?): MediaType =
            if (value.equals("series", ignoreCase = true)) SERIES else MOVIE
    }
}

data class MediaSummary(
    val id: String,
    val type: MediaType,
    val title: String,
    val originalTitle: String = "",
    val year: Int? = null,
    val posterUrl: String? = null,
    val backdropUrl: String? = null,
    val genres: List<String> = emptyList(),
    val releaseInfo: String = ""
)

data class EpisodeRef(
    val id: String,
    val title: String,
    val season: Int = 1,
    val episode: Int = 1
)

data class WatchProgress(
    val mediaId: String,
    val episodeId: String? = null,
    val positionSec: Int,
    val durationSec: Int,
    val updatedAtMs: Long
) {
    val ratio: Double
        get() = if (durationSec > 0) (positionSec.toDouble() / durationSec).coerceIn(0.0, 1.0) else 0.0

    val isCompleted: Boolean
        get() = durationSec > 0 && (positionSec > durationSec - 90 || ratio > 0.95)

    val shouldResume: Boolean
        get() = !isCompleted && positionSec >= 30
}

data class PageInfo(
    val page: Int,
    val totalPages: Int?,
    val totalItems: Int?,
    val pageSize: Int
)
