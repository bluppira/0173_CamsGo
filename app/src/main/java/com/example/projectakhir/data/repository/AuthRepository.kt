/*
 * File    : AuthRepository.kt
 * Package : com.example.projectakhir.data.repository
 * Fungsi  : Penghubung antara ViewModel dan sumber data (API + DataStore)
 *           untuk proses autentikasi.
 * Isi     : login(), activate() -> memanggil API lalu menyimpan token;
 *           logout() -> mencabut refresh token di server lalu menghapus token;
 *           errorOf() dan failureOf() -> mengubah error server/koneksi
 *           menjadi pesan yang mudah dibaca.
 */
package com.example.projectakhir.data.repository

import android.util.Log
import com.example.projectakhir.data.local.TokenStore
import com.example.projectakhir.data.remote.ActivateRequest
import com.example.projectakhir.data.remote.ApiService
import com.example.projectakhir.data.remote.LoginRequest
import com.example.projectakhir.data.remote.LoginResponse
import com.example.projectakhir.data.remote.MessageResponse
import com.example.projectakhir.data.remote.RefreshRequest
import com.google.gson.Gson
import kotlinx.coroutines.flow.first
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

    // Pesan error jika gagal terhubung (misalnya backend mati).
    // Detail teknis tetap dicatat di Logcat dengan tag "AuthRepo".
    private fun failureOf(tag: String, e: Exception): Result<String> {
        Log.e("AuthRepo", "$tag gagal: ${e.javaClass.simpleName} - ${e.message}", e)
        return Result.failure(Exception("Tidak dapat terhubung ke server. Periksa koneksi."))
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

    // Aktivasi akun pada login pertama: cukup email + password
    suspend fun activate(email: String, password: String): Result<String> =
        authCall("Activate") { api.activate(ActivateRequest(email, password)) }

    // Logout: cabut refresh token di server, lalu hapus token di perangkat.
    // Jika server tidak bisa dihubungi, token di perangkat tetap dihapus.
    suspend fun logout() {
        val refresh = store.refreshToken.first()
        if (refresh != null) {
            try {
                api.logout(RefreshRequest(refresh))
            } catch (e: Exception) {
                Log.e("AuthRepo", "Logout server gagal: ${e.message}")
            }
        }
        store.clear()
    }
}