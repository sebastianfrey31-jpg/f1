package de.cuzimlion.f1.data

import android.util.Xml
import org.xmlpull.v1.XmlPullParser
import java.io.StringReader
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

// =====================================================================
// F1-News aus öffentlichen RSS-Feeds
// =====================================================================

data class NewsItem(
    val title: String,
    val link: String,
    val summary: String,
    val source: String,
    val publishedAt: Long,
    val image: String? = null,
    /** false, wenn der Feed kein Datum liefert (Zeit ist dann nur geschätzt). */
    val dated: Boolean = true,
)

data class NewsSource(val name: String, val url: String, val german: Boolean)

object News {
    val sources = listOf(
        NewsSource("formel1.de", "https://www.formel1.de/rss/news/feed.xml", german = true),
        NewsSource("Formula1.com", "https://www.formula1.com/en/latest/all.xml", german = false),
    )

    private val tags = Regex("<[^>]+>")
    private val spaces = Regex("\\s+")

    fun clean(html: String): String =
        tags.replace(html, " ")
            .replace("&nbsp;", " ").replace("&amp;", "&").replace("&quot;", "\"").replace("&#39;", "'")
            .replace("&lt;", "<").replace("&gt;", ">")
            .let { spaces.replace(it, " ").trim() }

    private fun parseDate(s: String): Long {
        val t = s.trim()
        if (t.isBlank()) return 0L
        return runCatching { ZonedDateTime.parse(t, DateTimeFormatter.RFC_1123_DATE_TIME).toInstant().toEpochMilli() }
            .recoverCatching { ZonedDateTime.parse(t, DateTimeFormatter.ofPattern("EEE, d MMM yyyy HH:mm:ss Z", Locale.ENGLISH)).toInstant().toEpochMilli() }
            .recoverCatching { ZonedDateTime.parse(t).toInstant().toEpochMilli() }
            .getOrDefault(0L)
    }

    /** RSS 2.0 und Atom. Einträge ohne Datum bekommen [fallbackTime] minus Reihenfolge. */
    fun parse(xml: String, source: String, fallbackTime: Long = System.currentTimeMillis()): List<NewsItem> {
        val p = Xml.newPullParser()
        p.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false)
        p.setInput(StringReader(xml))
        val out = ArrayList<NewsItem>()
        var inItem = false
        var title = ""; var link = ""; var desc = ""; var date = ""; var image: String? = null
        var event = p.eventType
        while (event != XmlPullParser.END_DOCUMENT) {
            val name = p.name?.lowercase()
            when (event) {
                XmlPullParser.START_TAG -> when {
                    name == "item" || name == "entry" -> {
                        inItem = true; title = ""; link = ""; desc = ""; date = ""; image = null
                    }
                    inItem && name == "title" -> title = p.nextText()
                    inItem && name == "link" -> {
                        val href = p.getAttributeValue(null, "href")
                        link = href ?: p.nextText()
                    }
                    inItem && (name == "description" || name == "summary" || name == "content:encoded") ->
                        if (desc.isBlank()) desc = p.nextText()
                    inItem && (name == "pubdate" || name == "published" || name == "updated" || name == "dc:date") ->
                        if (date.isBlank()) date = p.nextText()
                    inItem && (name == "enclosure" || name == "media:content" || name == "media:thumbnail") -> {
                        val url = p.getAttributeValue(null, "url")
                        val type = p.getAttributeValue(null, "type").orEmpty()
                        if (image == null && url != null && (type.isBlank() || type.startsWith("image"))) image = url
                    }
                }
                XmlPullParser.END_TAG -> if (name == "item" || name == "entry") {
                    inItem = false
                    if (title.isNotBlank() && link.isNotBlank()) {
                        if (image == null) image = Regex("<img[^>]+src=\"([^\"]+)\"").find(desc)?.groupValues?.get(1)
                        val parsed = parseDate(date)
                        out += NewsItem(
                            title = clean(title),
                            link = link.trim(),
                            summary = clean(desc).take(280),
                            source = source,
                            publishedAt = parsed.takeIf { it > 0 } ?: (fallbackTime - out.size * 60_000L),
                            image = image,
                            dated = parsed > 0,
                        )
                    }
                }
            }
            event = p.next()
        }
        return out
    }
}
