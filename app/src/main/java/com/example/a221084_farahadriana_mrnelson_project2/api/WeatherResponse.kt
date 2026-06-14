package com.example.a221084_farahadriana_mrnelson_project2.api

import com.google.gson.annotations.SerializedName

//Data classes that match the Open-Meteo JSON response.
// Gson uses @SerializedName to map JSON keys to Kotlin field names.

data class WeatherResponse(
    @SerializedName("current_weather")
    val currentWeather: CurrentWeather
)

data class CurrentWeather(
    @SerializedName("temperature")
    val temperature: Double,

    @SerializedName("weathercode")
    val weatherCode: Int,

    @SerializedName("windspeed")
    val windSpeed: Double
)