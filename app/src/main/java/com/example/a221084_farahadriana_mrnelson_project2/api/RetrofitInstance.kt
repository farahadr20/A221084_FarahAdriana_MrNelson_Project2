package com.example.a221084_farahadriana_mrnelson_project2.api

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

//Retrofit Singleton

object RetrofitInstance {

    private const val BASE_URL = "https://api.open-meteo.com/"

    // lazy = only created the first time RetrofitInstance.api is accessed
    val api: WeatherApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(WeatherApi::class.java)
    }
}