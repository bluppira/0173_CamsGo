/*
 * File    : BaseRepository.kt
 * Package : com.example.projectakhir.data.repository
 * Fungsi  : Dasar untuk repository fitur (To Do, dan fitur berikutnya).
 * Isi     : call() -> menjalankan request dengan access token; jika 401,
 *           otomatis refresh token lalu mengulang sekali (REQ-AUTH-9).
 *           errorOf() -> mengambil pesan error dari server.
 */
package com.example.projectakhir.data.repository

import android.util.Log
import com.example.projectakhir.data.local.TokenStore
import com.example.projectakhir.data.remote.ApiService
import com.example.projectakhir.data.remote.MessageResponse
import com.example.projectakhir.data.remote.RefreshRequest
import com.google.gson.Gson
import kotlinx.coroutines.flow.first
import retrofit2.Response

open class BaseRepository(
    protected val api: ApiService,
    protected val store: TokenStore
) {

    private fun errorOf(r: Response<*>): String = try {
        Gson().fromJson(r.errorBody()?.string(), MessageResponse::class.java)?.error
            ?: "Terjadi kesalahan (kode ${r.code()})"
    } catch (e: Exception) {
        "Terjadi kesalahan (kode ${r.code()})"
    }

    private suspend fun bearer() = "Bearer ${store.accessToken.first().orEmpty()}"

    private suspend fun refreshAccessToken(): Boolean {
        val refresh = store.refreshToken.first() ?: return false
        return try {
            val r = api.refresh(RefreshRequest(refresh))
            val body = r.body()
            if (r.isSuccessful && body != null) {
                store.save(body.accessToken, refresh)
                true
            } else false
        } catch (e: Exception) {
            false
        }
    }

    protected suspend fun <T> call(
        tag: String,
        block: suspend (String) -> Response<T>
    ): Result<T> = try {
        var r = block(bearer())
        if (r.code() == 401 && refreshAccessToken()) r = block(bearer())
        val body = r.body()
        when {
            r.isSuccessful && body != null -> Result.success(body)
            r.code() == 401 -> Result.failure(Exception("Sesi berakhir, silakan masuk lagi"))
            else -> Result.failure(Exception(errorOf(r)))
        }
    } catch (e: Exception) {
        Log.e("Repo", "$tag gagal: ${e.javaClass.simpleName} - ${e.message}", e)
        Result.failure(Exception("Tidak dapat terhubung ke server. Periksa koneksi."))
    }
}