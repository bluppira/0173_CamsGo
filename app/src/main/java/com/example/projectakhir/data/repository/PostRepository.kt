/*
 * File    : PostRepository.kt
 * Package : com.example.projectakhir.data.repository
 * Fungsi  : Penghubung PostViewModel dengan REST API untuk fitur Post.
 * Isi     : call()  -> menjalankan request dengan access token; jika token
 *                      kedaluwarsa (401), otomatis meminta token baru memakai
 *                      refresh token lalu mengulang request (REQ-AUTH-9)
 *           me(), list() (semua / cari / milik sendiri), detail(), create(),
 *           update(), delete(), toggleLike()
 */
package com.example.projectakhir.data.repository

import android.util.Log
import com.example.projectakhir.data.local.TokenStore
import com.example.projectakhir.data.remote.ApiService
import com.example.projectakhir.data.remote.MessageResponse
import com.example.projectakhir.data.remote.PostRequest
import com.example.projectakhir.data.remote.RefreshRequest
import com.google.gson.Gson
import kotlinx.coroutines.flow.first
import retrofit2.Response

class PostRepository(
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

    // Header Authorization dari access token yang tersimpan
    private suspend fun bearer() = "Bearer ${store.accessToken.first().orEmpty()}"

    // Minta access token baru memakai refresh token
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

    // Menjalankan request; jika 401, refresh token lalu ulangi sekali
    private suspend fun <T> call(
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
        Log.e("PostRepo", "$tag gagal: ${e.javaClass.simpleName} - ${e.message}", e)
        Result.failure(Exception("Tidak dapat terhubung ke server. Periksa koneksi."))
    }

    // Data pengguna yang sedang login
    suspend fun me() = call("Me") { api.me(it) }

    // Read + Search; mine = true untuk post milik sendiri
    suspend fun list(query: String? = null, mine: Boolean = false) =
        call("List") { api.getPosts(it, query?.trim()?.ifBlank { null }, if (mine) "1" else null) }

    suspend fun detail(id: Int) = call("Detail") { api.getPost(it, id) }

    suspend fun create(content: String) =
        call("Create") { api.createPost(it, PostRequest(content)) }

    suspend fun update(id: Int, content: String) =
        call("Update") { api.updatePost(it, id, PostRequest(content)) }

    suspend fun delete(id: Int) = call("Delete") { api.deletePost(it, id) }

    suspend fun toggleLike(id: Int) = call("Like") { api.toggleLike(it, id) }
}