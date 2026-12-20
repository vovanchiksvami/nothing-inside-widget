package ru.nothinginside.widget

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.action.clickable
import androidx.glance.action.actionStartActivity
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import androidx.glance.unit.dp
import androidx.glance.unit.sp
import android.graphics.Color

private const val CHANNEL_URL = "https://t.me/nothinginsideru"

private fun openChannelAction() = actionStartActivity(
    Intent(Intent.ACTION_VIEW, Uri.parse(CHANNEL_URL))
)

private fun titleOrFallback(context: Context, index: Int): String {
    val items = NewsRepository.cached(context)
    return items.getOrNull(index)?.title ?: when (index) {
        0 -> "Свежие новости Nothing появятся после обновления"
        1 -> "Nothing OS и новые устройства"
        else -> "Откройте Telegram, чтобы читать новости"
    }
}

private fun dateLabel(context: Context): String {
    val updated = context.getSharedPreferences("news_cache", Context.MODE_PRIVATE)
        .getLong("updated_at", 0L)
    if (updated == 0L) return "ОЖИДАЕТ ОБНОВЛЕНИЯ"
    val mins = ((System.currentTimeMillis() - updated) / 60000L).coerceAtLeast(0)
    return if (mins < 1) "ОБНОВЛЕНО ТОЛЬКО ЧТО" else "ОБНОВЛЕНО ${mins} МИН. НАЗАД"
}

private val white = ColorProvider(Color.WHITE)
private val muted = ColorProvider(Color.LTGRAY)
private val red = ColorProvider(Color.rgb(235, 45, 50))
private val black = ColorProvider(Color.rgb(15, 15, 15))
private val panel = ColorProvider(Color.rgb(35, 35, 35))

abstract class NewsBaseWidget : GlanceAppWidget() {
    protected abstract val mode: Int

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        provideContent {
            val items = NewsRepository.cached(context)
            Column(
                modifier = GlanceModifier.fillMaxSize()
                    .background(black)
                    .clickable(openChannelAction())
                    .padding(12.dp),
                verticalAlignment = Alignment.Top,
                horizontalAlignment = Alignment.Start
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("NOTHING INSIDE", style = TextStyle(color = white, fontSize = 12.sp))
                    Spacer(GlanceModifier.defaultWeight())
                    Text("● NEWS", style = TextStyle(color = red, fontSize = 10.sp))
                }
                Spacer(GlanceModifier.height(6.dp))
                if (mode == 1) {
                    Text(
                        items.firstOrNull()?.title ?: titleOrFallback(context, 0),
                        style = TextStyle(color = white, fontSize = 11.sp),
                        maxLines = 1
                    )
                } else if (mode == 2) {
                    Text(
                        items.firstOrNull()?.title ?: titleOrFallback(context, 0),
                        style = TextStyle(color = white, fontSize = 13.sp),
                        maxLines = 3
                    )
                    Spacer(GlanceModifier.height(5.dp))
                    Text("НАЖМИ, ЧТОБЫ ОТКРЫТЬ TELEGRAM ↗",
                        style = TextStyle(color = muted, fontSize = 9.sp), maxLines = 1)
                } else {
                    for (i in 0..2) {
                        Text("0${i + 1}  ${items.getOrNull(i)?.title ?: titleOrFallback(context, i)}",
                            style = TextStyle(color = if (i == 0) white else muted, fontSize = 11.sp),
                            maxLines = 2)
                        if (i != 2) Spacer(GlanceModifier.height(7.dp))
                    }
                    Spacer(GlanceModifier.defaultWeight())
                    Text(dateLabel(context), style = TextStyle(color = red, fontSize = 9.sp))
                }
            }
        }
    }
}

class CompactNewsWidget : NewsBaseWidget() { override val mode = 1 }
class SquareNewsWidget : NewsBaseWidget() { override val mode = 2 }
class TallNewsWidget : NewsBaseWidget() { override val mode = 4 }

class CompactWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = CompactNewsWidget()
    companion object {
        suspend fun update(context: Context) {
            CompactNewsWidget().updateAll(context)
        }
    }
}
class SquareWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = SquareNewsWidget()
    companion object {
        suspend fun update(context: Context) {
            SquareNewsWidget().updateAll(context)
        }
    }
}
class TallWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = TallNewsWidget()
    companion object {
        suspend fun update(context: Context) {
            TallNewsWidget().updateAll(context)
        }
    }
}
