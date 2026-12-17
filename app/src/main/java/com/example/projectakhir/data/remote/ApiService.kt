package com.example.projectakhir.data.remote

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface ApiService {
    // Aktivasi akun: langsung mengembalikan token seperti login
    @POST("auth/activate")
    suspend fun activate(@Body body: ActivateRequest): Response<LoginResponse>

    @POST("auth/login")
    suspend fun login(@Body body: LoginRequest): Response<LoginResponse>
}