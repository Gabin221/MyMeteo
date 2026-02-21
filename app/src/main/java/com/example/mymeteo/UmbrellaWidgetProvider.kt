package com.example.mymeteo

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import kotlinx.coroutines.*
import org.json.JSONArray
import org.json.JSONObject
import java.net.URL
import java.util.Calendar

class UmbrellaWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        for (appWidgetId in appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId)
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == "REFRESH_ACTION") {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(ComponentName(context, UmbrellaWidgetProvider::class.java))
            for (id in ids) updateAppWidget(context, manager, id)
        }
    }

    private fun updateAppWidget(context: Context, manager: AppWidgetManager, id: Int) {
        val views = RemoteViews(context.packageName, R.layout.widget_horizontal)

        val intent = Intent(context, UmbrellaWidgetProvider::class.java).apply { action = "REFRESH_ACTION" }
        val pi = PendingIntent.getBroadcast(context, id, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        views.setOnClickPendingIntent(R.id.widget_refresh_button, pi)

        views.setTextViewText(R.id.widget_weather_text, "...")
        manager.updateAppWidget(id, views)

        CoroutineScope(Dispatchers.IO).launch {
            val result = checkRainStatus(context)
            withContext(Dispatchers.Main) {
                views.setTextViewText(R.id.widget_weather_text, result)
                manager.updateAppWidget(id, views)
            }
        }
    }

    private fun checkRainStatus(context: Context): String {
        val prefs = context.getSharedPreferences("UmbrellaPrefs", Context.MODE_PRIVATE)
        val lat = prefs.getString("lat", "47.24")
        val lon = prefs.getString("lon", "6.02")
        val slotsArray = JSONArray(prefs.getString("slots_json", "[]"))

        if (slotsArray.length() == 0) return "Pas d'horaire"

        return try {
            // 1. On demande 2 jours de prévisions (forecast_days=2)
            val url = "https://api.open-meteo.com/v1/forecast?latitude=$lat&longitude=$lon&hourly=precipitation_probability&forecast_days=2"
            val json = JSONObject(URL(url).readText())
            val hourlyProbs = json.getJSONObject("hourly").getJSONArray("precipitation_probability")

            val now = Calendar.getInstance()
            val currentHour = now.get(Calendar.HOUR_OF_DAY)

            var rainRisk = false
            var maxProbFound = 0

            for (i in 0 until slotsArray.length()) {
                val slot = slotsArray.getJSONObject(i)
                val start = slot.getInt("start")
                val end = slot.getInt("end")

                for (h in start..end) {
                    // 2. LOGIQUE INTELLIGENTE :
                    // Si l'heure du créneau (ex: 7h) est déjà passée aujourd'hui (ex: il est 19h),
                    // on regarde l'heure de demain (+24h).
                    val targetHour = if (h <= currentHour) h + 24 else h

                    if (targetHour < hourlyProbs.length()) {
                        val prob = hourlyProbs.getInt(targetHour)
                        if (prob > 20) {
                            rainRisk = true
                            if (prob > maxProbFound) maxProbFound = prob
                        }
                    }
                }
            }

            if (rainRisk) "☔ Oui ($maxProbFound%)" else "☀ Non"
        } catch (e: Exception) {
            "Erreur API"
        }
    }
}