# Weather

A Kotlin Android app that shows current conditions for Bengaluru using the OpenWeather API.

![Weather app screenshot](images/Weather%20Display.png)

## Features

- Current temperature and daily high and low
- Weather conditions, update time, and location
- Sunrise, sunset, wind speed, pressure, and humidity
- Clear loading and error states with a retry action

## Architecture

- `presentation` contains the activity and `WeatherViewModel`. The activity renders screen state; the view model owns loading, retry, and error state.
- `data` contains `WeatherRepository`, which requests and parses current weather.
- `domain/model` contains the weather data model.
- `core/WeatherConfig.kt` holds the default city and weather API settings. Gradle and dependency versions are centralized in `buildSrc`.

## Requirements

- Android Studio with JDK 17 or newer
- Android SDK Platform 37
- An OpenWeather API key

## Run locally

1. Clone the repository and open it in Android Studio.
2. Add your new API key to the ignored `local.properties` file:

   ```properties
   WEATHER_API_KEY=your_openweather_api_key
   ```

3. Sync Gradle and run the `app` configuration on an emulator or device.

You can also pass `WEATHER_API_KEY` as a Gradle property or environment variable when building. The app reads the key at build time; Android apps cannot keep API keys secret from someone who can inspect the installed package. Use a restricted key and monitor its usage.

If a key has ever been committed or shared publicly, revoke it and create a replacement with your API provider. Removing it from the current Git history does not invalidate the key.

## Build

```bash
./gradlew assembleDebug
```
