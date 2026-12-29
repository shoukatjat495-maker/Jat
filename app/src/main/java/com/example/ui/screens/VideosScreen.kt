package com.example.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ChannelSnapshot
import com.example.data.VideosUiState
import com.example.ui.components.LivePulseBadge
import com.example.ui.components.LoadingVideoSkeletonList
import com.example.ui.components.PrimaryCrimsonButton
import com.example.ui.components.VideoEmptyStateCard
import com.example.ui.components.VideoListRowCard
import com.example.util.IntentHelpers

private enum class VideoFilter(val label: String) {
    LATEST("Latest"),
    POPULAR("Popular"),
    SHORTS("Shorts"),
    FULL("Videos")
}

@Composable
fun VideosScreen(
    videosState: VideosUiState,
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var selectedFilter by rememberSaveable { mutableStateOf(VideoFilter.LATEST) }

    val snapshot: ChannelSnapshot? = when (videosState) {
        is VideosUiState.Success -> videosState.snapshot
        is VideosUiState.Error -> videosState.cachedSnapshot
        VideosUiState.Loading -> null
    }

    val filteredVideos = remember(snapshot, selectedFilter) {
        val list = snapshot?.videos.orEmpty()
        when (selectedFilter) {
            VideoFilter.LATEST -> list.sortedByDescending { it.publishedIso }
            VideoFilter.POPULAR -> list.sortedWith(
                compareByDescending<com.example.data.YouTubeVideo> { it.viewCount ?: -1L }
                    .thenByDescending { it.publishedIso }
            )
            VideoFilter.SHORTS -> list.filter { it.isShort }.sortedByDescending { it.publishedIso }
            VideoFilter.FULL -> list.filterNot { it.isShort }.sortedByDescending { it.publishedIso }
        }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = stringResource(R.string.screen_videos_gallery),
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        LivePulseBadge(
                            text = if (snapshot?.lastUpdatedLabel != null) {
                                "UPDATED ${snapshot.lastUpdatedLabel}"
                            } else {
                                stringResource(R.string.live_feed_badge)
                            }
                        )
                    }

                    IconButton(
                        onClick = onRefresh,
                        enabled = !isRefreshing,
                        modifier = Modifier.testTag("videos_refresh_button")
                    ) {
                        if (isRefreshing) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.primary
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Filled.Refresh,
                                contentDescription = stringResource(R.string.action_refresh),
                                tint = MaterialTheme.colorScheme.onBackground
                            )
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    VideoFilter.entries.forEach { filter ->
                        FilterChip(
                            selected = selectedFilter == filter,
                            onClick = { selectedFilter = filter },
                            label = {
                                Text(
                                    text = filter.label,
                                    style = MaterialTheme.typography.labelLarge
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            modifier = Modifier.testTag("filter_chip_${filter.name.lowercase()}")
                        )
                    }
                }
            }

            when {
                videosState is VideosUiState.Loading && snapshot == null -> {
                    item {
                        Text(
                            text = stringResource(R.string.loading_videos),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        LoadingVideoSkeletonList(count = 5)
                    }
                }

                filteredVideos.isNotEmpty() -> {
                    items(filteredVideos, key = { it.id }) { video ->
                        VideoListRowCard(
                            video = video,
                            onClick = { IntentHelpers.openUrl(context, video.watchUrl) }
                        )
                    }
                    item {
                        Spacer(modifier = Modifier.height(6.dp))
                        PrimaryCrimsonButton(
                            text = stringResource(R.string.action_watch_videos),
                            icon = Icons.Filled.OpenInNew,
                            onClick = { IntentHelpers.openYouTubeVideos(context) },
                            testTag = "videos_open_all_youtube",
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                else -> {
                    item {
                        VideoEmptyStateCard(
                            title = if (snapshot != null && snapshot.videos.isNotEmpty()) {
                                "No ${selectedFilter.label} Found"
                            } else {
                                stringResource(R.string.empty_videos_title)
                            },
                            subtitle = if (snapshot != null && snapshot.videos.isNotEmpty()) {
                                "Switch filter chips above or browse the full library live on YouTube."
                            } else {
                                stringResource(R.string.empty_videos_subtitle)
                            },
                            onRetry = onRefresh,
                            onOpenYouTube = { IntentHelpers.openYouTubeVideos(context) }
                        )
                    }
                }
            }
        }
    }
}
