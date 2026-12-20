package ru.nothinginside.widget

import android.content.Context
import android.util.Xml
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.xmlpull.v1.XmlPullParser
import java.net.HttpURLConnection
import java.net.URL

data class NewsItem(val title: String, val link: String, val date: String)

object NewsRepository {
    private const val FEED =
        "https://news.google.com/rss/search?q=Nothing+Technology+when%3A7d&hl=en-US&gl=US&ceid=US%3Aen"

    suspend fun refresh(context: Context): Boolean = withContext(Dispatchers.IO) {
        var connection: HttpURLConnection? = null
        try {
            connection = (URL(FEED).openConnection() as HttpURLConnection).apply {
                connectTimeout = 12000
                readTimeout = 12000
                setRequestProperty("User-Agent", "NothingInsideWidget/1.0")
            }
            connection.inputStream.use { input ->
                val parser = Xml.newPullParser()
                parser.setInput(input, "UTF-8")
                val items = mutableListOf<NewsItem>()
                var insideItem = false
                var tag = ""
                var title = ""
                var link = ""
                var date = ""

                while (parser.eventType != XmlPullParser.END_DOCUMENT && items.size < 8) {
                    when (parser.eventType) {
                        XmlPullParser.START_TAG -> {
                            tag = parser.name
                            if (tag == "item") {
                                insideItem = true
                                title = ""; link = ""; date = ""
                            }
                        }
                        XmlPullParser.TEXT -> if (insideItem) {
                            when (tag) {
                                "title" -> title += parser.text
                                "link" -> link += parser.text
                                "pubDate" -> date += parser.text
                            }
                        }
                        XmlPullParser.END_TAG -> if (parser.name == "item" && insideItem) {
                            if (title.isNotBlank() && link.isNotBlank()) {
                                items.add(NewsItem(title.trim(), link.trim(), date.trim()))
                            }
                            insideItem = false
                        }
                    }
                    parser.next()
                }

                if (items.isNotEmpty()) {
                    val prefs = context.getSharedPreferences("news_cache", Context.MODE_PRIVATE)
                    prefs.edit().putString("items", items.joinToString("\n|||NEWS|||\n") {
                        listOf(it.title, it.link, it.date).joinToString("\n")
                    }).putLong("updated_at", System.currentTimeMillis()).apply()
                    true
                } else false
            }
        } catch (_: Exception) {
            false
        } finally {
            connection?.disconnect()
        }
    }

    fun cached(context: Context): List<NewsItem> {
        val raw = context.getSharedPreferences("news_cache", Context.MODE_PRIVATE)
            .getString("items", null) ?: return emptyList()
        return raw.split("\n|||NEWS|||\n").mapNotNull { block ->
            val parts = block.split("\n", limit = 3)
            if (parts.size >= 2) NewsItem(parts[0], parts[1], parts.getOrElse(2) { "" }) else null
        }
    }
}
