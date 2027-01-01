package com.starnet6000.launcher.data

import com.starnet6000.launcher.model.PrayerCity
import com.starnet6000.launcher.model.WeatherInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.Calendar

/**
 * Fetches live temperature (°C) for the user's selected city via free Open-Meteo API (zero API key required),
 * and provides hourly rotating Arabic Dhikr matching "ذكر قصير أعلى الشاشة - يتغير كل ساعة".
 */
object WeatherAndDhikrProvider {

    private val dhikrPool = listOf(
        "لَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللَّهِ",
        "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ، سُبْحَانَ اللَّهِ الْعَظِيمِ",
        "اللَّهُمَّ صَلِّ وَسَلِّمْ عَلَى نَبِيِّنَا مُحَمَّدٍ",
        "أَسْتَغْفِرُ اللَّهَ الْعَظِيمَ وَأَتُوبُ إِلَيْهِ",
        "سُبْحَانَ اللَّهِ، وَالْحَمْدُ لِلَّهِ، وَلَا إِلَهَ إِلَّا اللَّهُ، وَاللَّهُ أَكْبَرُ",
        "لَا إِلَهَ إِلَّا أَنْتَ سُبْحَانَكَ إِنِّي كُنْتُ مِنَ الظَّالِمِينَ",
        "حَسْبُنَا اللَّهُ وَنِعْمَ الْوَكِيلُ"
    )

    fun currentHourlyDhikr(calendar: Calendar = Calendar.getInstance()): String {
        val hourIndex = calendar.get(Calendar.HOUR_OF_DAY) % dhikrPool.size
        return dhikrPool[hourIndex]
    }

    suspend fun fetchLiveWeather(city: PrayerCity): WeatherInfo = withContext(Dispatchers.IO) {
        val urlStr = "https://api.open-meteo.com/v1/forecast?latitude=${city.lat}&longitude=${city.lng}&current_weather=true"
        var conn: HttpURLConnection? = null
        try {
            conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
                connectTimeout = 4_500
                readTimeout = 4_500
                requestMethod = "GET"
            }
            if (conn.responseCode in 200..299) {
                val body = conn.inputStream.bufferedReader().use { it.readText() }
                val temp = JSONObject(body)
                    .optJSONObject("current_weather")
                    ?.optDouble("temperature", 18.0)
                    ?.toInt() ?: 18
                WeatherInfo(temperatureC = temp, isLive = true)
            } else {
                fallbackWeather(city)
            }
        } catch (_: Exception) {
            fallbackWeather(city)
        } finally {
            conn?.disconnect()
        }
    }

    private fun fallbackWeather(city: PrayerCity): WeatherInfo = when (city) {
        PrayerCity.FAYED -> WeatherInfo(18, false)
        PrayerCity.CAIRO -> WeatherInfo(19, false)
        PrayerCity.ALEXANDRIA -> WeatherInfo(17, false)
        PrayerCity.RIYADH -> WeatherInfo(21, false)
        PrayerCity.JEDDAH -> WeatherInfo(26, false)
        PrayerCity.DUBAI -> WeatherInfo(24, false)
        PrayerCity.DAMASCUS -> WeatherInfo(13, false)
        PrayerCity.AMMAN -> WeatherInfo(14, false)
        PrayerCity.BAGHDAD -> WeatherInfo(17, false)
        PrayerCity.CASABLANCA -> WeatherInfo(18, false)
    }
}
