package com.breena.s34475699.medtrack.data.medcoach.info

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

/**
 * Reference: ChatGPT
 *
 * Handling retrofit in a cleaner and maintainable method.
 * */
object RetrofitClient {

    private val base_url = "https://api.fda.gov/"

    val apiService: OpenFdaApiService = Retrofit.Builder()
        .baseUrl(base_url)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(OpenFdaApiService::class.java)
}