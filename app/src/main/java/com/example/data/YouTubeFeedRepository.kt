package com.example.data

import android.util.Xml
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.xmlpull.v1.XmlPullParser
import java.io.StringReader
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.TimeUnit

class YouTubeFeedRepository(
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()
) {

    @Volatile
    private var resolvedChannelId: String? = null

    suspend fun fetchLiveChannelSnapshot(): Result<ChannelSnapshot> = withContext(Dispatchers.IO) {
        try {
            val channelMeta = resolveChannelMetadata()
            val channelId = channelMeta.channelId
                ?: return@withContext Result.failure(
                    IllegalStateException("Could not resolve official channel ID right now.")
                )

            val feedUrl = "https://www.youtube.com/feeds/videos.xml?channel_id=$channelId"
            val request = Request.Builder()
                .url(feedUrl)
                .header("User-Agent", USER_AGENT)
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    return@withContext Result.failure(
                        IllegalStateException("YouTube feed returned HTTP ${response.code}")
                    )
                }
                val xmlBody = response.body?.string().orEmpty()
                if (xmlBody.isBlank()) {
                    return@withContext Result.failure(
                        IllegalStateException("YouTube feed returned an empty response.")
                    )
                }
                val parsed = parseAtomFeed(
                    xml = xmlBody,
                    channelId = channelId,
                    fallbackTitle = channelMeta.title,
                    subscriberText = channelMeta.subscriberCountText
                )
                Result.success(parsed)
            }
        } catch (t: Throwable) {
            Result.failure(t)
        }
    }

    private data class ResolvedChannelMeta(
        val channelId: String?,
        val title: String?,
        val subscriberCountText: String?
    )

    private fun resolveChannelMetadata(): ResolvedChannelMeta {
        val request = Request.Builder()
            .url(CreatorConstants.CHANNEL_WWW_URL)
            .header("User-Agent", USER_AGENT)
            .header("Accept-Language", "en-US,en;q=0.9")
            .header("Cookie", "CONSENT=YES+1")
            .build()

        var html = ""
        try {
            client.newCall(request).execute().use { response ->
                if (response.isSuccessful) {
                    html = response.body?.string().orEmpty()
                }
            }
        } catch (_: Throwable) {
            // Fall through to cached channel ID if available
        }

        if (html.isBlank()) {
            return ResolvedChannelMeta(
                channelId = resolvedChannelId,
                title = null,
                subscriberCountText = null
            )
        }

        val idPatterns = listOf(
            Regex("""<meta\s+itemprop="identifier"\s+content="(UC[a-zA-Z0-9_-]{20,})""""),
            Regex(""""externalId"\s*:\s*"(UC[a-zA-Z0-9_-]{20,})""""),
            Regex(""""channelId"\s*:\s*"(UC[a-zA-Z0-9_-]{20,})""""),
            Regex("""https://www\.youtube\.com/feeds/videos\.xml\?channel_id=(UC[a-zA-Z0-9_-]{20,})""")
        )
        val extractedId = idPatterns.firstNotNullOfOrNull { pattern ->
            pattern.find(html)?.groupValues?.getOrNull(1)
        } ?: resolvedChannelId

        if (extractedId != null) {
            resolvedChannelId = extractedId
        }

        val title = Regex("""<meta\s+property="og:title"\s+content="([^"]+)"""")
            .find(html)?.groupValues?.getOrNull(1)?.trim()

        val subText = Regex(""""subscriberCountText"\s*:\s*\{\s*"simpleText"\s*:\s*"([^"]+)"""")
            .find(html)?.groupValues?.getOrNull(1)?.trim()
            ?: Regex(""""text"\s*:\s*"([0-9.,KMBkmb]+\s+subscribers?)"""")
                .find(html)?.groupValues?.getOrNull(1)?.trim()

        return ResolvedChannelMeta(
            channelId = extractedId,
            title = title,
            subscriberCountText = subText
        )
    }

    private fun parseAtomFeed(
        xml: String,
        channelId: String,
        fallbackTitle: String?,
        subscriberText: String?
    ): ChannelSnapshot {
        val parser = Xml.newPullParser()
        parser.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false)
        parser.setInput(StringReader(xml))

        var feedTitle: String? = fallbackTitle
        val videos = mutableListOf<YouTubeVideo>()

        var inEntry = false
        var currentTag: String? = null
        var videoId = ""
        var title = ""
        var published = ""
        var watchUrl = ""
        var viewCount: Long? = null

        var eventType = parser.eventType
        while (eventType != XmlPullParser.END_DOCUMENT) {
            when (eventType) {
                XmlPullParser.START_TAG -> {
                    val name = parser.name
                    currentTag = name
                    if (name == "entry") {
                        inEntry = true
                        videoId = ""
                        title = ""
                        published = ""
                        watchUrl = ""
                        viewCount = null
                    } else if (inEntry) {
                        if (name == "link") {
                            val rel = parser.getAttributeValue(null, "rel")
                            val href = parser.getAttributeValue(null, "href")
                            if (rel == "alternate" && !href.isNullOrBlank()) {
                                watchUrl = href
                            }
                        } else if (name == "media:statistics") {
                            viewCount = parser.getAttributeValue(null, "views")?.toLongOrNull()
                        }
                    }
                }

                XmlPullParser.TEXT -> {
                    val text = parser.text?.trim().orEmpty()
                    if (text.isNotEmpty()) {
                        if (!inEntry && currentTag == "title" && feedTitle.isNullOrBlank()) {
                            feedTitle = text
                        } else if (inEntry) {
                            when (currentTag) {
                                "yt:videoId" -> videoId = text
                                "title" -> if (title.isEmpty()) title = text
                                "published" -> if (published.isEmpty()) published = text
                            }
                        }
                    }
                }

                XmlPullParser.END_TAG -> {
                    if (parser.name == "entry" && inEntry) {
                        if (videoId.isNotBlank() && title.isNotBlank()) {
                            val finalUrl = watchUrl.ifBlank {
                                "https://www.youtube.com/watch?v=$videoId"
                            }
                            videos.add(
                                YouTubeVideo(
                                    id = videoId,
                                    title = title,
                                    publishedIso = published,
                                    formattedDate = formatIsoDate(published),
                                    thumbnailUrl = "https://i.ytimg.com/vi/$videoId/hqdefault.jpg",
                                    watchUrl = finalUrl,
                                    viewCount = viewCount,
                                    isShort = finalUrl.contains("/shorts/", ignoreCase = true)
                                )
                            )
                        }
                        inEntry = false
                    }
                    currentTag = null
                }
            }
            eventType = parser.next()
        }

        val updatedTime = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date())
        return ChannelSnapshot(
            channelId = channelId,
            displayTitle = feedTitle,
            subscriberCountText = subscriberText,
            videos = videos,
            lastUpdatedLabel = updatedTime
        )
    }

    private fun formatIsoDate(iso: String): String {
        if (iso.isBlank()) return ""
        return try {
            val parser = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US).apply {
                timeZone = TimeZone.getTimeZone("UTC")
            }
            val date = parser.parse(iso.take(19)) ?: return iso.take(10)
            SimpleDateFormat("MMM d, yyyy", Locale.getDefault()).format(date)
        } catch (_: Throwable) {
            iso.take(10)
        }
    }

    companion object {
        private const val USER_AGENT =
            "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0 Mobile Safari/537.36"

        fun formatViews(views: Long?): String? {
            if (views == null || views < 0) return null
            return when {
                views >= 1_000_000 -> String.format(Locale.US, "%.1fM views", views / 1_000_000.0)
                views >= 1_000 -> String.format(Locale.US, "%.1fK views", views / 1_000.0)
                else -> "${NumberFormat.getIntegerInstance(Locale.US).format(views)} views"
            }
        }
    }
}
