/*
 * File    : BaseRepository.kt
 * Package : com.example.projectakhir.data.repository
 * Fungsi  : Dasar untuk semua repository fitur.
 * Isi     : call() -> menjalankan request dengan access token; jika 401,
 *           otomatis refresh token lalu mengulang sekali. Jika refresh token
 *           juga ditolak server, token dihapus dan pengguna diarahkan ke Login.
 *           errorOf() -> mengambil pesan error dari server.
 */
package com.example.projectakhir.data.repository

import android.util.Log
import com.example.projectakhir.data.local.SessionEvents
import com.example.projectakhir.data.local.TokenStore
import com.example.projectakhir.data.remote.ApiService
import com.example.projectakhir.data.remote.MessageResponse
import com.example.projectakhir.data.remote.RefreshRequest
import com.google.gson.Gson
import kotlinx.coroutines.CancellationException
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

    // true jika dapat access token baru. Error koneksi diteruskan ke call(),
    // supaya internet putus tidak dianggap sesi berakhir.
    private suspend fun refreshAccessToken(): Boolean {
        val refresh = store.refreshToken.first() ?: return false
        val r = api.refresh(RefreshRequest(refresh))
        val body = r.body()
        if (r.isSuccessful && body != null) {
            store.save(body.accessToken, refresh)
            return true
        }
        return false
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
            r.code() == 401 -> {
                store.clear()
                SessionEvents.expired.tryEmit(Unit)
                Result.failure(Exception("Sesi berakhir, silakan login lagi"))
            }
            else -> Result.failure(Exception(errorOf(r)))
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.e("Repo", "$tag gagal: ${e.javaClass.simpleName} - ${e.message}", e)
        Result.failure(Exception("Tidak dapat terhubung ke server. Periksa koneksi."))
    }
}
// ===== AKHIR FILE =====