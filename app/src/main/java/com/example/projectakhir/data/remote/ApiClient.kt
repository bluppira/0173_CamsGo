package com.example.projectakhir.data.remote

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object ApiClient {
    // Emulator: jalankan "adb reverse tcp:3000 tcp:3000", lalu 127.0.0.1 diteruskan ke laptop.
// HP asli: ganti dengan IP laptop (contoh http://192.168.1.5:3000/) atau URL deploy.
    private const val BASE_URL = "http://127.0.0.1:3000/"

    private val client = OkHttpClient.Builder()
        .addInterceptor(HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        })
        .build()

    val api: ApiService = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(client)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(ApiService::class.java)
}