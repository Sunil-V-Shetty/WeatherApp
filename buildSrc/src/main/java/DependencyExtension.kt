package com.sunilvshetty.weatherapp.buildconfig

import org.gradle.api.artifacts.dsl.DependencyHandler

object DependencyExtension {
    @JvmStatic
    fun addWeatherAppDependencies(handler: DependencyHandler) {
        handler.add("implementation", Dependencies.appCompat)
        handler.add("implementation", Dependencies.coreKtx)
        handler.add("implementation", Dependencies.coreSplashScreen)
        handler.add("implementation", Dependencies.lifecycleViewModel)
        handler.add("implementation", Dependencies.lifecycleLiveData)
        handler.add("testImplementation", Dependencies.junit)
        handler.add("androidTestImplementation", Dependencies.androidJUnit)
        handler.add("androidTestImplementation", Dependencies.espresso)
    }
}
