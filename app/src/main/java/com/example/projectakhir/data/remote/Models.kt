/*
 * File    : Models.kt
 * Package : com.example.projectakhir.data.remote
 * Fungsi  : Data class untuk request dan response JSON dari REST API.
 * Isi     : ActivateRequest, LoginRequest, RefreshRequest (data yang dikirim);
 *           UserDto, LoginResponse, MessageResponse (data yang diterima).
 *           Gson otomatis mengubah JSON <-> objek Kotlin berdasarkan nama field.
 */
package com.example.projectakhir.data.remote

// Aktivasi akun: cukup email + password (REQ-AUTH-1)
data class ActivateRequest(val email: String, val password: String)
data class LoginRequest(val email: String, val password: String)

// Dipakai untuk logout dan (nanti) refresh token
data class RefreshRequest(val refreshToken: String)

// Data pengguna dari server
data class UserDto(
    val id: Int,
    val nama: String,
    val email: String,
    val role: String,
    val nickname: String? = null
)
data class LoginResponse(val accessToken: String, val refreshToken: String, val user: UserDto)
data class MessageResponse(val message: String?, val error: String?)