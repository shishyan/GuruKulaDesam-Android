package org.gurukuladesam.app.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import org.gurukuladesam.app.MainActivity
import org.gurukuladesam.app.R
import org.json.JSONObject
import java.util.Calendar

class DailyKuralWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        val (header, body, footer) = loadDailyKural(context)
        for (appWidgetId in appWidgetIds) {
            val views = RemoteViews(context.packageName, R.layout.widget_daily_kural).apply {
                setTextViewText(R.id.widget_kural_header, header)
                setTextViewText(R.id.widget_kural_text, body)
                setTextViewText(R.id.widget_kural_footer, footer)

                val openIntent = PendingIntent.getActivity(
                    context,
                    0,
                    Intent(context, MainActivity::class.java),
                    PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
                )
                setOnClickPendingIntent(R.id.widget_root, openIntent)
            }
            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }

    private fun loadDailyKural(context: Context): Triple<String, String, String> {
        return runCatching {
            val raw = context.assets.open("seed/thirukkural_133_index.json")
                .bufferedReader(Charsets.UTF_8)
                .use { it.readText() }
            val root = JSONObject(raw)
            val chapters = root.getJSONArray("chapters")
            val dayOfYear = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
            val chIdx = (dayOfYear - 1).coerceAtLeast(0) % chapters.length()
            val ch = chapters.getJSONObject(chIdx)
            val kurals = ch.getJSONArray("kurals")
            val kIdx = (dayOfYear * 3) % kurals.length()
            val k = kurals.getJSONObject(kIdx)
            val num = k.getInt("num")
            val line1 = k.getString("line1")
            val line2 = k.getString("line2")
            val adhikaram = ch.getString("adhikaram_ta")
            Triple("✦ குரு குல தேசம் • குறள் #$num", "$line1\n$line2", adhikaram)
        }.getOrElse {
            Triple(
                "✦ குரு குல தேசம் • குறள் #1",
                "அகர முதல எழுத்தெல்லாம் ஆதி\nபகவன் முதற்றே உலகு.",
                "கடவுள் வாழ்த்து"
            )
        }
    }
}
