package com.sunilvshetty.weatherapp.presentation

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ProgressBar
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.ViewModelProvider
import com.sunilvshetty.weatherapp.R
import com.sunilvshetty.weatherapp.domain.model.WeatherData

class MainActivity : AppCompatActivity() {
    private lateinit var viewModel: WeatherViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        setContentView(R.layout.activity_main)
        applySystemBarInsets()

        viewModel = ViewModelProvider(this)[WeatherViewModel::class.java]
        viewModel.uiState.observe(this, ::render)
        findViewById<Button>(R.id.retryButton).setOnClickListener { viewModel.refreshWeather() }
    }

    private fun applySystemBarInsets() {
        val root = findViewById<View>(R.id.rootContainer)
        val initialLeft = root.paddingLeft
        val initialTop = root.paddingTop
        val initialRight = root.paddingRight
        val initialBottom = root.paddingBottom

        ViewCompat.setOnApplyWindowInsetsListener(root) { view, insets ->
            val safeArea = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            view.setPadding(
                initialLeft + safeArea.left,
                initialTop + safeArea.top,
                initialRight + safeArea.right,
                initialBottom + safeArea.bottom
            )
            insets
        }
        ViewCompat.requestApplyInsets(root)
    }

    private fun render(state: WeatherUiState) {
        when (state) {
            WeatherUiState.Loading -> showLoading()
            is WeatherUiState.Success -> showWeather(state.weather)
            is WeatherUiState.Error -> showError(state)
        }
    }

    private fun showLoading() {
        findViewById<ProgressBar>(R.id.loader).visibility = View.VISIBLE
        findViewById<RelativeLayout>(R.id.mainContainer).visibility = View.GONE
        findViewById<TextView>(R.id.errorText).visibility = View.GONE
        findViewById<Button>(R.id.retryButton).visibility = View.GONE
    }

    private fun showWeather(weather: WeatherData) {
        findViewById<TextView>(R.id.address).text = weather.address
        findViewById<TextView>(R.id.updated_at).text = getString(R.string.updated_at, weather.updatedAt)
        findViewById<TextView>(R.id.status).text = weather.description
        findViewById<TextView>(R.id.temp).text = getString(R.string.temperature, weather.temperature)
        findViewById<TextView>(R.id.temp_min).text = getString(R.string.minimum_temperature, weather.minimumTemperature)
        findViewById<TextView>(R.id.temp_max).text = getString(R.string.maximum_temperature, weather.maximumTemperature)
        findViewById<TextView>(R.id.sunrise).text = weather.sunrise
        findViewById<TextView>(R.id.sunset).text = weather.sunset
        findViewById<TextView>(R.id.wind).text = weather.windSpeed
        findViewById<TextView>(R.id.pressure).text = weather.pressure
        findViewById<TextView>(R.id.humidity).text = weather.humidity

        findViewById<ProgressBar>(R.id.loader).visibility = View.GONE
        findViewById<TextView>(R.id.errorText).visibility = View.GONE
        findViewById<Button>(R.id.retryButton).visibility = View.GONE
        findViewById<RelativeLayout>(R.id.mainContainer).visibility = View.VISIBLE
    }

    private fun showError(error: WeatherUiState.Error) {
        findViewById<ProgressBar>(R.id.loader).visibility = View.GONE
        findViewById<RelativeLayout>(R.id.mainContainer).visibility = View.GONE
        findViewById<TextView>(R.id.errorText).apply {
            text = when (error.reason) {
                WeatherUiState.Reason.MISSING_API_KEY -> getString(R.string.missing_api_key)
                WeatherUiState.Reason.REQUEST_FAILED -> error.serverMessage
                    ?.takeIf(String::isNotBlank)
                    ?: getString(R.string.weather_error)
            }
            visibility = View.VISIBLE
        }
        findViewById<Button>(R.id.retryButton).visibility = View.VISIBLE
    }
}
