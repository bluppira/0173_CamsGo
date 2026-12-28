/*
 * File    : PostRepository.kt
 * Package : com.example.projectakhir.data.repository
 * Fungsi  : Penghubung PostViewModel dengan REST API untuk fitur Post dan Komentar.
 * Isi     : Memakai call() dari BaseRepository (otomatis refresh token saat 401).
 *           Pengguna : me()
 *           Post     : list() (semua / cari / milik sendiri), detail(), create(),
 *                      update(), delete(), toggleLike(),
 *                      uploadImage() / removeImage() (gambar lampiran)
 *           Komentar : comments() (lihat + cari), addComment(), updateComment(),
 *                      deleteComment()
 *           Laporan  : reportPost(), reportComment()
 */
package com.example.projectakhir.data.repository

import com.example.projectakhir.data.local.TokenStore
import com.example.projectakhir.data.remote.ApiService
import com.example.projectakhir.data.remote.CommentRequest
import com.example.projectakhir.data.remote.PostRequest
import com.example.projectakhir.data.remote.ReportRequest
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody

class PostRepository(api: ApiService, store: TokenStore) : BaseRepository(api, store) {

    // ----- Pengguna -----
    suspend fun me() = call("Me") { api.me(it) }

    // ----- Post -----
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

    // Unggah gambar JPEG untuk post
    suspend fun uploadImage(id: Int, jpeg: ByteArray) = call("UploadImage") {
        val part = MultipartBody.Part.createFormData(
            "image", "post_$id.jpg", jpeg.toRequestBody("image/jpeg".toMediaType())
        )
        api.uploadPostImage(it, id, part)
    }

    suspend fun removeImage(id: Int) = call("RemoveImage") { api.deletePostImage(it, id) }

    // ----- Komentar -----
    // Read + Search komentar pada satu post
    suspend fun comments(postId: Int, query: String? = null) =
        call("Comments") { api.getComments(it, postId, query?.trim()?.ifBlank { null }) }

    suspend fun addComment(postId: Int, content: String) =
        call("AddComment") { api.createComment(it, postId, CommentRequest(content)) }

    suspend fun updateComment(id: Int, content: String) =
        call("UpdateComment") { api.updateComment(it, id, CommentRequest(content)) }

    suspend fun deleteComment(id: Int) = call("DeleteComment") { api.deleteComment(it, id) }

    // ----- Laporan ke admin -----
    suspend fun reportPost(id: Int, reason: String) =
        call("ReportPost") { api.report(it, ReportRequest(reason, postId = id)) }

    suspend fun reportComment(id: Int, reason: String) =
        call("ReportComment") { api.report(it, ReportRequest(reason, commentId = id)) }
}
// ===== AKHIR FILE =====