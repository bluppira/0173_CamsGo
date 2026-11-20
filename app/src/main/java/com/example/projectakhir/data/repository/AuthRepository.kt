package com.example.projectakhir.data.repository

import android.util.Log
import com.example.projectakhir.data.local.TokenStore
import com.example.projectakhir.data.remote.ApiService
import com.example.projectakhir.data.remote.LoginRequest
import com.example.projectakhir.data.remote.MessageResponse
import com.example.projectakhir.data.remote.RegisterRequest
import com.example.projectakhir.data.remote.VerifyOtpRequest
import com.google.gson.Gson
import retrofit2.Response

class AuthRepository(
    private val api: ApiService,
    private val store: TokenStore
) {

    private fun errorOf(r: Response<*>): String = try {
        Gson().fromJson(r.errorBody()?.string(), MessageResponse::class.java)?.error
            ?: "Terjadi kesalahan (kode ${r.code()})"
    } catch (e: Exception) {
        "Terjadi kesalahan (kode ${r.code()})"
    }

    private fun failureOf(tag: String, e: Exception): Result<String> {
        Log.e("AuthRepo", "$tag gagal: ${e.javaClass.simpleName} - ${e.message}", e)
        return Result.failure(Exception("Gagal: ${e.javaClass.simpleName} - ${e.message}"))
    }

    private suspend fun safeMessage(
        tag: String,
        block: suspend () -> Response<MessageResponse>
    ): Result<String> = try {
        val r = block()
        if (r.isSuccessful) Result.success(r.body()?.message ?: "Berhasil")
        else Result.failure(Exception(errorOf(r)))
    } catch (e: Exception) {
        failureOf(tag, e)
    }

    suspend fun register(nama: String, email: String, password: String): Result<String> =
        safeMessage("Register") { api.register(RegisterRequest(nama, email, password)) }

    suspend fun verifyOtp(email: String, kode: String): Result<String> =
        safeMessage("VerifyOtp") { api.verifyOtp(VerifyOtpRequest(email, kode)) }

    suspend fun login(email: String, password: String): Result<String> = try {
        val r = api.login(LoginRequest(email, password))
        val body = r.body()
        if (r.isSuccessful && body != null) {
            store.save(body.accessToken, body.refreshToken)
            Result.success(body.user.nama)
        } else {
            Result.failure(Exception(errorOf(r)))
        }
    } catch (e: Exception) {
        failureOf("Login", e)
    }

    suspend fun logout() = store.clear()
}