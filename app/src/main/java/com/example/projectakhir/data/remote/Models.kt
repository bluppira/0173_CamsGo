package com.example.projectakhir.data.remote

data class RegisterRequest(val nama: String, val email: String, val password: String)
data class VerifyOtpRequest(val email: String, val kode: String)
data class LoginRequest(val email: String, val password: String)

data class UserDto(val id: Int, val nama: String, val email: String, val role: String)
data class LoginResponse(val accessToken: String, val refreshToken: String, val user: UserDto)
data class MessageResponse(val message: String?, val error: String?)