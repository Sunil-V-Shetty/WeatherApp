package com.sunilvshetty.weatherapp.domain.model

data class WeatherData(
    val address: String,
    val updatedAt: String,
    val description: String,
    val temperature: String,
    val minimumTemperature: String,
    val maximumTemperature: String,
    val sunrise: String,
    val sunset: String,
    val windSpeed: String,
    val pressure: String,
    val humidity: String
)
