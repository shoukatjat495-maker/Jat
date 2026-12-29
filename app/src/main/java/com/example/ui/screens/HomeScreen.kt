package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.ChannelSnapshot
import com.example.data.CreatorConstants
import com.example.data.VideosUiState
import com.example.ui.components.BrandLogoBadge
import com.example.ui.components.LivePulseBadge
import com.example.ui.components.LoadingVideoSkeletonList
import com.example.ui.components.PrimaryCrimsonButton
import com.example.ui.components.SectionHeader
import com.example.ui.components.StudioOutlineButton
import com.example.ui.components.VideoEmptyStateCard
import com.example.ui.components.VideoHighlightCard
import com.example.ui.components.VideoListRowCard
import com.example.ui.theme.CrimsonRed
import com.example.ui.theme.WhatsAppGreen
import com.example.util.IntentHelpers

@Composable
fun HomeScreen(
    videosState: VideosUiState,
    isRefreshing: Boolean,
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    onRefresh: () -> Unit,
    onNavigateToVideos: () -> Unit,
    onNavigateToChannel: () -> Unit,
    onNavigateToContact: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val snapshot: ChannelSnapshot? = when (videosState) {
        is VideosUiState.Success -> videosState.snapshot
        is VideosUiState.Error -> videosState.cachedSnapshot
        VideosUiState.Loading -> null
    }
    val heroPreview = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_hero_banner)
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
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Top branded header bar
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        BrandLogoBadge(size = 40.dp, shape = RoundedCornerShape(12.dp))
                        Column {
                            Text(
                                text = buildAnnotatedString {
                                    withStyle(SpanStyle(color = MaterialTheme.colorScheme.onBackground)) {
                                        append("SHOUKAT ")
                                    }
                                    withStyle(SpanStyle(color = MaterialTheme.colorScheme.primary)) {
                                        append("FUN")
                                    }
                                },
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                maxLines = 1,
                                softWrap = false
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.channel_handle),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Icon(
                                    imageVector = Icons.Filled.Verified,
                                    contentDescription = stringResource(R.string.content_desc_channel_verified),
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onRefresh,
                            enabled = !isRefreshing,
                            modifier = Modifier.testTag("home_refresh_button")
                        ) {
                            if (isRefreshing) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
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
                        IconButton(
                            onClick = onToggleTheme,
                            modifier = Modifier.testTag("home_theme_toggle")
                        ) {
                            Icon(
                                imageVector = if (isDarkTheme) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                                contentDescription = stringResource(R.string.action_toggle_theme),
                                tint = MaterialTheme.colorScheme.onBackground
                            )
                        }
                    }
                }
            }

            // Hero welcome banner
            item {
                AnimatedVisibility(
                    visible = true,
                    enter = fadeIn() + slideInVertically { it / 6 }
                ) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF0B0C11)),
                        border = BorderStroke(1.dp, CrimsonRed.copy(alpha = 0.35f)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(16f / 11f)
                        ) {
                            AsyncImage(
                                model = R.drawable.img_hero_banner,
                                contentDescription = stringResource(R.string.content_desc_hero_banner),
                                placeholder = heroPreview,
                                error = heroPreview,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(
                                                Color.Black.copy(alpha = 0.25f),
                                                Color.Black.copy(alpha = 0.72f),
                                                Color(0xFF090A0E).copy(alpha = 0.96f)
                                            )
                                        )
                                    )
                            )
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(20.dp),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                LivePulseBadge(text = stringResource(R.string.live_feed_badge))

                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(
                                        text = stringResource(R.string.welcome_title),
                                        style = MaterialTheme.typography.displayMedium,
                                        color = Color.White,
                                        maxLines = 2
                                    )
                                    Text(
                                        text = stringResource(R.string.welcome_subtitle),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color.White.copy(alpha = 0.82f),
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    PrimaryCrimsonButton(
                                        text = stringResource(R.string.action_subscribe_on_youtube),
                                        icon = Icons.Filled.NotificationsActive,
                                        onClick = { IntentHelpers.subscribeOnYouTube(context) },
                                        testTag = "home_subscribe_button",
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Channel overview card (zero fake subscriber counts)
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onNavigateToChannel),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            BrandLogoBadge(
                                size = 54.dp,
                                shape = CircleShape,
                                borderWidth = 2.dp
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = snapshot?.displayTitle?.takeIf { it.isNotBlank() }
                                            ?: CreatorConstants.APP_NAME,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Icon(
                                        imageVector = Icons.Filled.Verified,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Text(
                                    text = buildString {
                                        append(CreatorConstants.CHANNEL_HANDLE)
                                        val subs = snapshot?.subscriberCountText
                                        if (!subs.isNullOrBlank()) {
                                            append(" • ")
                                            append(subs)
                                        }
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = if (snapshot != null && snapshot.videos.isNotEmpty()) {
                                        "${snapshot.videos.size} live uploads loaded"
                                    } else {
                                        stringResource(R.string.no_fake_metrics_note)
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            StudioOutlineButton(
                                text = stringResource(R.string.action_visit_channel),
                                icon = Icons.Filled.OpenInNew,
                                onClick = { IntentHelpers.openYouTubeChannel(context) },
                                testTag = "home_visit_channel_button",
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
                                testTag = "home_share_channel_button",
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // Latest videos carousel
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SectionHeader(
                        title = stringResource(R.string.section_latest_videos),
                        actionLabel = stringResource(R.string.action_watch_all),
                        actionTestTag = "home_latest_view_all",
                        onActionClick = onNavigateToVideos
                    )

                    when {
                        videosState is VideosUiState.Loading && snapshot == null -> {
                            LoadingVideoSkeletonList(count = 2)
                        }

                        snapshot != null && snapshot.latestVideos.isNotEmpty() -> {
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(14.dp),
                                contentPadding = PaddingValues(end = 8.dp)
                            ) {
                                items(snapshot.latestVideos.take(8), key = { it.id }) { video ->
                                    VideoHighlightCard(
                                        video = video,
                                        onClick = { IntentHelpers.openUrl(context, video.watchUrl) }
                                    )
                                }
                            }
                        }

                        else -> {
                            VideoEmptyStateCard(
                                title = stringResource(R.string.empty_videos_title),
                                subtitle = stringResource(R.string.empty_videos_subtitle),
                                onRetry = onRefresh,
                                onOpenYouTube = { IntentHelpers.openYouTubeVideos(context) }
                            )
                        }
                    }
                }
            }

            // Popular videos section (only shown with real data when available)
            if (snapshot != null && snapshot.popularVideos.isNotEmpty()) {
                item {
                    SectionHeader(
                        title = stringResource(R.string.section_popular_videos),
                        actionLabel = stringResource(R.string.action_watch_videos),
                        actionTestTag = "home_popular_watch_videos",
                        onActionClick = { IntentHelpers.openYouTubeVideos(context) }
                    )
                }

                items(snapshot.popularVideos.take(4), key = { "pop_${it.id}" }) { video ->
                    VideoListRowCard(
                        video = video,
                        onClick = { IntentHelpers.openUrl(context, video.watchUrl) }
                    )
                }
            }

            // Quick Connect Owner Bar
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SectionHeader(
                        title = stringResource(R.string.section_quick_connect),
                        actionLabel = stringResource(R.string.nav_contact),
                        actionTestTag = "home_quick_contact_more",
                        onActionClick = onNavigateToContact
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        QuickConnectTile(
                            label = stringResource(R.string.action_call_now),
                            icon = Icons.Filled.Call,
                            accent = MaterialTheme.colorScheme.primary,
                            onClick = { IntentHelpers.callOwner(context) },
                            testTag = "home_call_button",
                            modifier = Modifier.weight(1f)
                        )
                        QuickConnectTile(
                            label = stringResource(R.string.action_whatsapp),
                            icon = Icons.Filled.Chat,
                            accent = WhatsAppGreen,
                            onClick = { IntentHelpers.openWhatsApp(context) },
                            testTag = "home_whatsapp_button",
                            modifier = Modifier.weight(1f)
                        )
                        QuickConnectTile(
                            label = stringResource(R.string.action_send_email),
                            icon = Icons.Filled.Email,
                            accent = MaterialTheme.colorScheme.secondary,
                            onClick = { IntentHelpers.sendEmail(context) },
                            testTag = "home_email_button",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Watch all button footer
            item {
                StudioOutlineButton(
                    text = stringResource(R.string.action_watch_videos),
                    icon = Icons.Filled.PlayCircle,
                    onClick = { IntentHelpers.openYouTubeVideos(context) },
                    testTag = "home_watch_videos_footer",
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun QuickConnectTile(
    label: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .testTag(testTag)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                modifier = Modifier.size(40.dp),
                shape = CircleShape,
                color = accent.copy(alpha = 0.16f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = accent,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
