package com.example.projectakhir.data.repository

import android.util.Log
import com.example.projectakhir.data.local.TokenStore
import com.example.projectakhir.data.remote.ActivateRequest
import com.example.projectakhir.data.remote.ApiService
import com.example.projectakhir.data.remote.LoginRequest
import com.example.projectakhir.data.remote.LoginResponse
import com.example.projectakhir.data.remote.MessageResponse
import com.google.gson.Gson
import retrofit2.Response

class AuthRepository(
    private val api: ApiService,
    private val store: TokenStore
) {

    // Mengambil pesan error dari respons server
    private fun errorOf(r: Response<*>): String = try {
        Gson().fromJson(r.errorBody()?.string(), MessageResponse::class.java)?.error
            ?: "Terjadi kesalahan (kode ${r.code()})"
    } catch (e: Exception) {
        "Terjadi kesalahan (kode ${r.code()})"
    }

    // Pesan error jika gagal terhubung (misalnya backend mati)
    private fun failureOf(tag: String, e: Exception): Result<String> {
        Log.e("AuthRepo", "$tag gagal: ${e.javaClass.simpleName} - ${e.message}", e)
        return Result.failure(Exception("Gagal: ${e.javaClass.simpleName} - ${e.message}"))
    }

    // Login dan aktivasi sama-sama menghasilkan token, jadi proses simpannya dipakai bersama
    private suspend fun authCall(
        tag: String,
        block: suspend () -> Response<LoginResponse>
    ): Result<String> = try {
        val r = block()
        val body = r.body()
        if (r.isSuccessful && body != null) {
            store.save(body.accessToken, body.refreshToken) // simpan token di DataStore
            Result.success(body.user.nama)
        } else {
            Result.failure(Exception(errorOf(r)))
        }
    } catch (e: Exception) {
        failureOf(tag, e)
    }

    suspend fun login(email: String, password: String): Result<String> =
        authCall("Login") { api.login(LoginRequest(email, password)) }

    suspend fun activate(nama: String, email: String, password: String): Result<String> =
        authCall("Activate") { api.activate(ActivateRequest(nama, email, password)) }

    suspend fun logout() = store.clear()
}