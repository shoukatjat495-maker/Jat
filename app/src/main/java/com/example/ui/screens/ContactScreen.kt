package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Verified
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CreatorConstants
import com.example.ui.components.BrandLogoBadge
import com.example.ui.components.PrimaryCrimsonButton
import com.example.ui.components.StudioOutlineButton
import com.example.ui.theme.CrimsonRed
import com.example.ui.theme.WhatsAppGreen
import com.example.util.IntentHelpers

@Composable
fun ContactScreen(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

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
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = stringResource(R.string.screen_contact_us),
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Reach out directly for collaborations, feedback, and inquiries.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Owner profile card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                    border = BorderStroke(1.dp, CrimsonRed.copy(alpha = 0.3f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        BrandLogoBadge(
                            size = 64.dp,
                            shape = CircleShape,
                            borderWidth = 2.dp
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = CreatorConstants.OWNER_NAME,
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Icon(
                                    imageVector = Icons.Filled.Verified,
                                    contentDescription = stringResource(R.string.content_desc_channel_verified),
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Text(
                                text = CreatorConstants.OWNER_ROLE,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "${CreatorConstants.APP_NAME} • ${CreatorConstants.CHANNEL_HANDLE}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Functional contact buttons
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    PrimaryCrimsonButton(
                        text = stringResource(R.string.action_call_now),
                        icon = Icons.Filled.Call,
                        onClick = { IntentHelpers.callOwner(context) },
                        testTag = "contact_call_now_button",
                        modifier = Modifier.fillMaxWidth()
                    )
                    PrimaryCrimsonButton(
                        text = stringResource(R.string.action_whatsapp),
                        icon = Icons.Filled.Chat,
                        onClick = { IntentHelpers.openWhatsApp(context) },
                        containerColor = WhatsAppGreen,
                        contentColor = Color.White,
                        testTag = "contact_whatsapp_button",
                        modifier = Modifier.fillMaxWidth()
                    )
                    StudioOutlineButton(
                        text = stringResource(R.string.action_send_email),
                        icon = Icons.Filled.Email,
                        onClick = { IntentHelpers.sendEmail(context) },
                        testTag = "contact_send_email_button",
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Copyable direct contact details
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    ContactInfoRow(
                        label = "Owner",
                        value = CreatorConstants.OWNER_NAME,
                        icon = Icons.Filled.Person,
                        onCopy = null,
                        copyTestTag = null
                    )
                    ContactInfoRow(
                        label = "Phone & WhatsApp",
                        value = CreatorConstants.OWNER_PHONE_DISPLAY,
                        icon = Icons.Filled.Call,
                        onCopy = {
                            IntentHelpers.copyToClipboard(
                                context,
                                "Phone Number",
                                CreatorConstants.OWNER_PHONE_DISPLAY
                            )
                        },
                        copyTestTag = "copy_phone_button"
                    )
                    ContactInfoRow(
                        label = "Email Address",
                        value = CreatorConstants.OWNER_EMAIL,
                        icon = Icons.Filled.Email,
                        onCopy = {
                            IntentHelpers.copyToClipboard(
                                context,
                                "Email Address",
                                CreatorConstants.OWNER_EMAIL
                            )
                        },
                        copyTestTag = "copy_email_button"
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Calls open your device dialer so you can confirm before dialing.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun ContactInfoRow(
    label: String,
    value: String,
    icon: ImageVector,
    onCopy: (() -> Unit)?,
    copyTestTag: String?
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 6.dp, top = 12.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                modifier = Modifier.size(40.dp),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (onCopy != null) {
                IconButton(
                    onClick = onCopy,
                    modifier = if (copyTestTag != null) Modifier.testTag(copyTestTag) else Modifier
                ) {
                    Icon(
                        imageVector = Icons.Filled.ContentCopy,
                        contentDescription = stringResource(R.string.action_copy),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
