package com.sunilvshetty.weatherapp.presentation

import com.sunilvshetty.weatherapp.domain.model.WeatherData

sealed class WeatherUiState {
    object Loading : WeatherUiState()
    data class Success(val weather: WeatherData) : WeatherUiState()
    data class Error(val reason: Reason, val serverMessage: String? = null) : WeatherUiState()

    enum class Reason { MISSING_API_KEY, REQUEST_FAILED }
}
