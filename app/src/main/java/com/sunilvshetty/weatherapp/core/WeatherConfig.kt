package com.sunilvshetty.weatherapp.core

object WeatherConfig {
    const val DEFAULT_CITY = "Bengaluru"
    const val API_BASE_URL = "https://api.openweathermap.org/data/2.5/weather"
    const val UNITS = "metric"
    const val WIND_SPEED_UNIT = "m/s"
    const val PRESSURE_UNIT = "hPa"
    const val HUMIDITY_UNIT = "%"
    const val NETWORK_TIMEOUT_MS = 10_000
    const val UPDATED_AT_PATTERN = "dd MMM yyyy, hh:mm a"
    const val DAILY_TIME_PATTERN = "hh:mm a"
}
