package com.sunilvshetty.weatherapp.data

import com.sunilvshetty.weatherapp.BuildConfig
import com.sunilvshetty.weatherapp.core.WeatherConfig
import com.sunilvshetty.weatherapp.domain.model.WeatherData
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.SimpleTimeZone

class MissingWeatherApiKeyException : IOException()

class WeatherServiceException(message: String?) : IOException(message)

class WeatherRepository {
    fun getCurrentWeather(city: String = WeatherConfig.DEFAULT_CITY): WeatherData {
        val apiKey = BuildConfig.WEATHER_API_KEY.trim()
        if (apiKey.isEmpty()) throw MissingWeatherApiKeyException()

        val encodedCity = URLEncoder.encode(city, Charsets.UTF_8.name())
        val requestUrl = "${WeatherConfig.API_BASE_URL}?q=$encodedCity&units=${WeatherConfig.UNITS}&appid=$apiKey"
        val connection = (URL(requestUrl).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = WeatherConfig.NETWORK_TIMEOUT_MS
            readTimeout = WeatherConfig.NETWORK_TIMEOUT_MS
            setRequestProperty("Accept", "application/json")
        }

        try {
            val status = connection.responseCode
            val stream = if (status in 200..299) connection.inputStream else connection.errorStream
            val response = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
                ?: throw WeatherServiceException(null)
            if (status !in 200..299) {
                val message = runCatching { JSONObject(response).optString("message") }.getOrNull()
                throw WeatherServiceException(message?.takeIf(String::isNotBlank))
            }
            return parseWeather(response)
        } finally {
            connection.disconnect()
        }
    }

    private fun parseWeather(response: String): WeatherData {
        val root = JSONObject(response)
        val main = root.getJSONObject("main")
        val system = root.getJSONObject("sys")
        val timezoneOffsetSeconds = root.optInt("timezone", 0)
        val wind = root.optJSONObject("wind") ?: JSONObject()
        val weather = root.getJSONArray("weather").optJSONObject(0)
            ?: throw WeatherServiceException(null)

        return WeatherData(
            address = "${root.optString("name", WeatherConfig.DEFAULT_CITY)}, ${system.optString("country")}".trimEnd(',', ' '),
            updatedAt = formatTime(root.getLong("dt"), WeatherConfig.UPDATED_AT_PATTERN, timezoneOffsetSeconds),
            description = weather.optString("description").replaceFirstChar { it.titlecase(Locale.getDefault()) },
            temperature = main.getDouble("temp").toInt().toString(),
            minimumTemperature = main.getDouble("temp_min").toInt().toString(),
            maximumTemperature = main.getDouble("temp_max").toInt().toString(),
            sunrise = formatTime(system.getLong("sunrise"), WeatherConfig.DAILY_TIME_PATTERN, timezoneOffsetSeconds),
            sunset = formatTime(system.getLong("sunset"), WeatherConfig.DAILY_TIME_PATTERN, timezoneOffsetSeconds),
            windSpeed = "${wind.optDouble("speed", 0.0)} ${WeatherConfig.WIND_SPEED_UNIT}",
            pressure = "${main.optInt("pressure")} ${WeatherConfig.PRESSURE_UNIT}",
            humidity = "${main.optInt("humidity")}${WeatherConfig.HUMIDITY_UNIT}"
        )
    }

    private fun formatTime(timestampSeconds: Long, pattern: String, timezoneOffsetSeconds: Int): String =
        SimpleDateFormat(pattern, Locale.getDefault()).apply {
            timeZone = SimpleTimeZone(timezoneOffsetSeconds * 1_000, "WeatherLocation")
        }.format(Date(timestampSeconds * 1_000L))
}
