package com.trimrio.boardgametracker.data.network

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {

    // Сюда вставляй свою ссылку из MockAPI (пример: "https://65c3...mockapi.io/api/v1/")
    private const val BASE_URL = "https://6a173d9d1b90031f81b22a52.mockapi.io/api/v1/"

    val instance: ApiService by lazy {
        val retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            // Подключаем конвертер GSON, который автоматически превратит JSON-текст от сервера в наши Kotlin-объекты BoardGame
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        retrofit.create(ApiService::class.java)
    }
}