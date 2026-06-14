package com.example.a221084_farahadriana_mrnelson_project2.api

import retrofit2.http.GET
import retrofit2.http.Query

//Retrofit Interface for Open-Meteo

// This interface defines ONE API endpoint.
// Retrofit reads this at runtime and builds the actual HTTP call.
interface WeatherApi {

    @GET("v1/forecast")
    suspend fun getCurrentWeather(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("current_weather") currentWeather: Boolean = true,
        @Query("hourly") hourly: String = "temperature_2m,weathercode"
    ): WeatherResponse
}