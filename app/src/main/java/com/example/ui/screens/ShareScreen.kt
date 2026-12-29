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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.CreatorConstants
import com.example.ui.components.BrandLogoBadge
import com.example.ui.components.PrimaryCrimsonButton
import com.example.ui.components.StudioOutlineButton
import com.example.ui.theme.CrimsonRed
import com.example.util.IntentHelpers

@Composable
fun ShareScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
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
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("share_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.action_back),
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }
                    Text(
                        text = stringResource(R.string.screen_share_app),
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF090A0E)),
                    border = BorderStroke(1.dp, CrimsonRed.copy(alpha = 0.4f))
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
                                        listOf(
                                            Color.Black.copy(alpha = 0.45f),
                                            Color(0xFF090A0E).copy(alpha = 0.9f)
                                        )
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            BrandLogoBadge(
                                size = 76.dp,
                                shape = RoundedCornerShape(20.dp),
                                borderWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = CreatorConstants.APP_NAME,
                                style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color.White,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Spread the fun! Invite friends & family to subscribe on YouTube.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.82f),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    PrimaryCrimsonButton(
                        text = stringResource(R.string.action_share_app),
                        icon = Icons.Filled.Share,
                        onClick = {
                            IntentHelpers.shareText(
                                context = context,
                                text = context.getString(R.string.share_app_text),
                                chooserTitle = context.getString(R.string.action_share_app)
                            )
                        },
                        testTag = "share_app_primary_button",
                        modifier = Modifier.fillMaxWidth()
                    )
                    StudioOutlineButton(
                        text = stringResource(R.string.action_share_channel),
                        icon = Icons.Filled.PlayCircle,
                        onClick = {
                            IntentHelpers.shareText(
                                context = context,
                                text = context.getString(R.string.share_channel_text),
                                chooserTitle = context.getString(R.string.action_share_channel)
                            )
                        },
                        testTag = "share_channel_secondary_button",
                        modifier = Modifier.fillMaxWidth()
                    )
                    StudioOutlineButton(
                        text = "Copy Channel Link",
                        icon = Icons.Filled.ContentCopy,
                        onClick = {
                            IntentHelpers.copyToClipboard(
                                context,
                                "SHOUKAT FUN Channel",
                                CreatorConstants.CHANNEL_URL
                            )
                        },
                        testTag = "share_copy_link_button",
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}
