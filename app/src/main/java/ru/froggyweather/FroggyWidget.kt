
package ru.froggyweather

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.util.Log
import android.widget.RemoteViews
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.Executors

class FroggyWidget : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        manager: AppWidgetManager,
        ids: IntArray
    ) {
        ids.forEach {
            render(context, manager, it, "--°", "Загружаем погоду…", R.drawable.fallback)
        }
        schedule(context)
        refresh(context)
    }

    companion object {
        private val executor = Executors.newSingleThreadExecutor()

        fun refresh(context: Context) {
            executor.execute {
                var connection: HttpURLConnection? = null

                try {
                    val url = URL(
                        "https://api.open-meteo.com/v1/forecast" +
                        "?latitude=44.0444&longitude=42.8606" +
                        "&current=temperature_2m,weather_code,is_day" +
                        "&timezone=Europe%2FMoscow"
                    )

                    connection = url.openConnection() as HttpURLConnection
                    connection.connectTimeout = 15000
                    connection.readTimeout = 15000
                    connection.requestMethod = "GET"

                    val responseCode = connection.responseCode
                    Log.d("FroggyWeather", "HTTP: $responseCode")

                    if (responseCode != 200) {
                        throw Exception("HTTP error: $responseCode")
                    }

                    val json = connection.inputStream
                        .bufferedReader()
                        .use { it.readText() }

                    Log.d("FroggyWeather", "Ответ сервера: $json")

                    val current = JSONObject(json).getJSONObject("current")

                    val temp = "${current.getDouble("temperature_2m").toInt()}°"
                    val code = current.getInt("weather_code")
                    val isDay = current.optInt("is_day", 1) == 1

                    val desc = description(code)
                    val drawable = ScenePicker.pick(context, code, isDay)

                    val manager = AppWidgetManager.getInstance(context)
                    val ids = manager.getAppWidgetIds(
                        ComponentName(context, FroggyWidget::class.java)
                    )

                    ids.forEach {
                        render(context, manager, it, temp, desc, drawable)
                    }

                } catch (e: Exception) {
                    Log.e("FroggyWeather", "Ошибка загрузки погоды", e)

                    val manager = AppWidgetManager.getInstance(context)
                    val ids = manager.getAppWidgetIds(
                        ComponentName(context, FroggyWidget::class.java)
                    )

                    ids.forEach {
                        render(
                            context, manager, it,
                            "--°",
                            "Ошибка: ${e.javaClass.simpleName}",
                            R.drawable.fallback
                        )
                    }

                } finally {
                    connection?.disconnect()
                }
            }
        }

        fun render(
            c: Context,
            m: AppWidgetManager,
            id: Int,
            temp: String,
            desc: String,
            image: Int
        ) {
            val v = RemoteViews(c.packageName, R.layout.widget_froggy)
            v.setTextViewText(R.id.city, "Ессентуки")
            v.setTextViewText(R.id.temp, temp)
            v.setTextViewText(R.id.description, desc)
            v.setImageViewResource(R.id.frog_scene, image)
            m.updateAppWidget(id, v)
        }

        fun schedule(c: Context) {
            val alarm = c.getSystemService(Context.ALARM_SERVICE)
                as android.app.AlarmManager

            val intent = Intent(c, RefreshReceiver::class.java)

            val pi = android.app.PendingIntent.getBroadcast(
                c, 71, intent,
                android.app.PendingIntent.FLAG_UPDATE_CURRENT or
                android.app.PendingIntent.FLAG_IMMUTABLE
            )

            alarm.setInexactRepeating(
                android.app.AlarmManager.RTC,
                System.currentTimeMillis() + 30 * 60 * 1000L,
                2 * 60 * 60 * 1000L,
                pi
            )
        }

        private fun description(code: Int): String = when (code) {
            0 -> "Ясно"
            1, 2 -> "Переменная облачность"
            3 -> "Облачно"
            45, 48 -> "Туман"
            in 51..67 -> "Дождь"
            in 71..77 -> "Снег"
            in 80..82 -> "Ливень"
            in 85..86 -> "Снегопад"
            in 95..99 -> "Гроза"
            else -> "Погода сейчас"
        }
    }
}
