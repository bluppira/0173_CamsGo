/*
 * File    : ApiService.kt
 * Package : com.example.projectakhir.data.remote
 * Fungsi  : Daftar endpoint REST API yang dipanggil aplikasi (Retrofit).
 * Isi     : activate(), login(), logout().
 */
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

    // Logout: mencabut refresh token di server
    @POST("auth/logout")
    suspend fun logout(@Body body: RefreshRequest): Response<MessageResponse>
}