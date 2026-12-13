package com.mycar.launcher.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import kotlin.math.roundToInt

data class Weather(val temp: Int, val code: Int)

/** Free weather from Open-Meteo (no account or key needed). */
suspend fun fetchWeather(lat: Double, lng: Double): Weather? = withContext(Dispatchers.IO) {
    try {
        val url = URL(
            "https://api.open-meteo.com/v1/forecast?latitude=$lat&longitude=$lng" +
                "&current=temperature_2m,weather_code"
        )
        val conn = url.openConnection() as HttpURLConnection
        conn.connectTimeout = 10_000
        conn.readTimeout = 10_000
        val text = conn.inputStream.bufferedReader().use { it.readText() }
        conn.disconnect()
        val cur = JSONObject(text).getJSONObject("current")
        Weather(cur.getDouble("temperature_2m").roundToInt(), cur.getInt("weather_code"))
    } catch (e: Exception) {
        null
    }
}

fun weatherLabel(code: Int): String = when (code) {
    0 -> "صافٍ"
    in 1..3 -> "غائم جزئياً"
    45, 48 -> "ضباب"
    in 51..67 -> "ممطر"
    in 71..77 -> "ثلج"
    in 80..82 -> "زخات مطر"
    in 95..99 -> "عواصف رعدية"
    else -> "الطقس الآن"
}
