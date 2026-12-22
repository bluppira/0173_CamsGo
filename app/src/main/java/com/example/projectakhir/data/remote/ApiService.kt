/*
 * File    : ApiService.kt
 * Package : com.example.projectakhir.data.remote
 * Fungsi  : Daftar endpoint REST API yang dipanggil aplikasi (Retrofit).
 * Isi     : Auth  -> activate, login, refresh, logout
 *           User  -> me
 *           Post  -> getPosts (Read + Search + milik sendiri), getPost,
 *                    createPost, updatePost, deletePost, toggleLike
 *           Endpoint yang butuh login menerima header "Authorization: Bearer <token>".
 */
package com.example.projectakhir.data.remote

import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    // ===== AUTH =====
    @POST("auth/activate")
    suspend fun activate(@Body body: ActivateRequest): Response<LoginResponse>

    @POST("auth/login")
    suspend fun login(@Body body: LoginRequest): Response<LoginResponse>

    @POST("auth/refresh")
    suspend fun refresh(@Body body: RefreshRequest): Response<RefreshResponse>

    @POST("auth/logout")
    suspend fun logout(@Body body: RefreshRequest): Response<MessageResponse>

    // ===== USER =====
    @GET("users/me")
    suspend fun me(@Header("Authorization") auth: String): Response<MeDto>

    // ===== POST =====
    // q    = kata kunci / #hashtag / nama penulis (null = semua post)
    // mine = "1" untuk mengambil post milik sendiri saja
    @GET("posts")
    suspend fun getPosts(
        @Header("Authorization") auth: String,
        @Query("q") q: String? = null,
        @Query("mine") mine: String? = null
    ): Response<List<PostDto>>

    @GET("posts/{id}")
    suspend fun getPost(
        @Header("Authorization") auth: String,
        @Path("id") id: Int
    ): Response<PostDto>

    @POST("posts")
    suspend fun createPost(
        @Header("Authorization") auth: String,
        @Body body: PostRequest
    ): Response<PostDto>

    @PUT("posts/{id}")
    suspend fun updatePost(
        @Header("Authorization") auth: String,
        @Path("id") id: Int,
        @Body body: PostRequest
    ): Response<PostDto>

    @DELETE("posts/{id}")
    suspend fun deletePost(
        @Header("Authorization") auth: String,
        @Path("id") id: Int
    ): Response<MessageResponse>

    @POST("posts/{id}/like")
    suspend fun toggleLike(
        @Header("Authorization") auth: String,
        @Path("id") id: Int
    ): Response<PostDto>
}