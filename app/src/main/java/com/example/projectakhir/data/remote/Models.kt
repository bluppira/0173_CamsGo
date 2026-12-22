/*
 * File    : Models.kt
 * Package : com.example.projectakhir.data.remote
 * Fungsi  : Data class untuk request dan response JSON autentikasi dan pengguna.
 * Isi     : ActivateRequest, LoginRequest, RefreshRequest (dikirim);
 *           UserDto, LoginResponse, RefreshResponse, MeDto, MessageResponse (diterima).
 */
package com.example.projectakhir.data.remote

import com.google.gson.annotations.SerializedName

// ----- Dikirim ke server -----
data class ActivateRequest(val email: String, val password: String)
data class LoginRequest(val email: String, val password: String)
data class RefreshRequest(val refreshToken: String)

// ----- Diterima dari server -----
data class UserDto(
    val id: Int,
    val nama: String,
    val email: String,
    val role: String,
    val nickname: String? = null
)
data class LoginResponse(val accessToken: String, val refreshToken: String, val user: UserDto)
data class RefreshResponse(val accessToken: String)

// Data pengguna yang sedang login (GET /users/me)
data class MeDto(
    val id: Int,
    val nama: String,
    val email: String,
    val role: String,
    val nickname: String?,
    val bio: String?,
    @SerializedName("photo_url") val photoUrl: String?
)

data class MessageResponse(val message: String?, val error: String?)