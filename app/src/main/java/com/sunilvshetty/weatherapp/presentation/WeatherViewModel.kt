package com.sunilvshetty.weatherapp.presentation

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.sunilvshetty.weatherapp.data.MissingWeatherApiKeyException
import com.sunilvshetty.weatherapp.data.WeatherRepository
import com.sunilvshetty.weatherapp.data.WeatherServiceException
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import java.util.concurrent.Future

class WeatherViewModel(
    private val repository: WeatherRepository = WeatherRepository(),
    private val worker: ExecutorService = Executors.newSingleThreadExecutor()
) : ViewModel() {
    private val mutableUiState = MutableLiveData<WeatherUiState>(WeatherUiState.Loading)
    val uiState: LiveData<WeatherUiState> = mutableUiState

    @Volatile
    private var requestGeneration = 0
    private var request: Future<*>? = null

    init {
        refreshWeather()
    }

    fun refreshWeather() {
        val generation = ++requestGeneration
        mutableUiState.value = WeatherUiState.Loading
        request?.cancel(true)
        request = worker.submit {
            val state = try {
                WeatherUiState.Success(repository.getCurrentWeather())
            } catch (_: MissingWeatherApiKeyException) {
                WeatherUiState.Error(WeatherUiState.Reason.MISSING_API_KEY)
            } catch (error: WeatherServiceException) {
                WeatherUiState.Error(WeatherUiState.Reason.REQUEST_FAILED, error.message)
            } catch (_: Exception) {
                WeatherUiState.Error(WeatherUiState.Reason.REQUEST_FAILED)
            }
            if (generation == requestGeneration) mutableUiState.postValue(state)
        }
    }

    override fun onCleared() {
        requestGeneration++
        request?.cancel(true)
        worker.shutdownNow()
    }
}
