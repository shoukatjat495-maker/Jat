package com.example.data

data class YouTubeVideo(
    val id: String,
    val title: String,
    val publishedIso: String,
    val formattedDate: String,
    val thumbnailUrl: String,
    val watchUrl: String,
    val viewCount: Long?,
    val isShort: Boolean
)

data class ChannelSnapshot(
    val channelId: String? = null,
    val displayTitle: String? = null,
    val subscriberCountText: String? = null,
    val videos: List<YouTubeVideo> = emptyList(),
    val lastUpdatedLabel: String? = null
) {
    val latestVideos: List<YouTubeVideo>
        get() = videos.sortedByDescending { it.publishedIso }

    val popularVideos: List<YouTubeVideo>
        get() = videos.sortedWith(
            compareByDescending<YouTubeVideo> { it.viewCount ?: -1L }
                .thenByDescending { it.publishedIso }
        )
}

sealed interface VideosUiState {
    data object Loading : VideosUiState
    data class Success(val snapshot: ChannelSnapshot) : VideosUiState
    data class Error(val message: String, val cachedSnapshot: ChannelSnapshot? = null) : VideosUiState
}
