package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.ChannelSnapshot
import com.example.data.CreatorConstants
import com.example.data.VideosUiState
import com.example.ui.components.BrandLogoBadge
import com.example.ui.components.PrimaryCrimsonButton
import com.example.ui.components.StudioOutlineButton
import com.example.ui.theme.CrimsonRed
import com.example.util.IntentHelpers

@Composable
fun ChannelScreen(
    videosState: VideosUiState,
    onNavigateToVideos: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val snapshot: ChannelSnapshot? = when (videosState) {
        is VideosUiState.Success -> videosState.snapshot
        is VideosUiState.Error -> videosState.cachedSnapshot
        VideosUiState.Loading -> null
    }
    val showcasePreview = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_studio_showcase)
    } else {
        null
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
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            item {
                Text(
                    text = stringResource(R.string.screen_my_channel),
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                    border = BorderStroke(1.dp, CrimsonRed.copy(alpha = 0.35f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 5.dp)
                ) {
                    Column {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(16f / 9f)
                        ) {
                            AsyncImage(
                                model = R.drawable.img_studio_showcase,
                                contentDescription = stringResource(R.string.content_desc_studio_showcase),
                                placeholder = showcasePreview,
                                error = showcasePreview,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(
                                                Color.Transparent,
                                                Color(0xFF090A0E).copy(alpha = 0.88f)
                                            )
                                        )
                                    )
                            )
                            Row(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                BrandLogoBadge(
                                    size = 64.dp,
                                    shape = CircleShape,
                                    borderWidth = 2.dp
                                )
                                Column {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = snapshot?.displayTitle?.takeIf { it.isNotBlank() }
                                                ?: CreatorConstants.APP_NAME,
                                            style = MaterialTheme.typography.headlineMedium,
                                            color = Color.White,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Icon(
                                            imageVector = Icons.Filled.Verified,
                                            contentDescription = stringResource(R.string.content_desc_channel_verified),
                                            tint = CrimsonRed,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    Text(
                                        text = CreatorConstants.CHANNEL_HANDLE,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color.White.copy(alpha = 0.8f)
                                    )
                                }
                            }
                        }

                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                ChannelInfoChip(
                                    label = "Subscribers",
                                    value = snapshot?.subscriberCountText ?: "Live on YouTube",
                                    modifier = Modifier.weight(1f)
                                )
                                ChannelInfoChip(
                                    label = "Loaded Uploads",
                                    value = if (snapshot != null && snapshot.videos.isNotEmpty()) {
                                        "${snapshot.videos.size}"
                                    } else {
                                        "On YouTube"
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            Text(
                                text = stringResource(R.string.no_fake_metrics_note),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Spacer(modifier = Modifier.height(2.dp))

                            PrimaryCrimsonButton(
                                text = stringResource(R.string.action_subscribe_now),
                                icon = Icons.Filled.NotificationsActive,
                                onClick = { IntentHelpers.subscribeOnYouTube(context) },
                                testTag = "channel_subscribe_now_button",
                                modifier = Modifier.fillMaxWidth()
                            )

                            StudioOutlineButton(
                                text = stringResource(R.string.action_visit_channel),
                                icon = Icons.Filled.OpenInNew,
                                onClick = { IntentHelpers.openYouTubeChannel(context) },
                                testTag = "channel_visit_button",
                                modifier = Modifier.fillMaxWidth()
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                StudioOutlineButton(
                                    text = stringResource(R.string.action_watch_videos),
                                    icon = Icons.Filled.PlayCircle,
                                    onClick = onNavigateToVideos,
                                    testTag = "channel_watch_videos_button",
                                    modifier = Modifier.weight(1f)
                                )
                                StudioOutlineButton(
                                    text = stringResource(R.string.action_share_channel),
                                    icon = Icons.Filled.Share,
                                    onClick = {
                                        IntentHelpers.shareText(
                                            context = context,
                                            text = context.getString(R.string.share_channel_text),
                                            chooserTitle = context.getString(R.string.action_share_channel)
                                        )
                                    },
                                    testTag = "channel_share_button",
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 6.dp, top = 12.dp, bottom = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Official Channel URL",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = CreatorConstants.CHANNEL_URL,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(
                            onClick = {
                                IntentHelpers.copyToClipboard(
                                    context,
                                    "YouTube Channel",
                                    CreatorConstants.CHANNEL_URL
                                )
                            },
                            modifier = Modifier.testTag("channel_copy_url_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.ContentCopy,
                                contentDescription = stringResource(R.string.action_copy),
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            item {
                StudioOutlineButton(
                    text = "Open Shorts on YouTube",
                    icon = Icons.Filled.VideoLibrary,
                    onClick = { IntentHelpers.openUrl(context, CreatorConstants.CHANNEL_SHORTS_URL) },
                    testTag = "channel_open_shorts_button",
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun ChannelInfoChip(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
