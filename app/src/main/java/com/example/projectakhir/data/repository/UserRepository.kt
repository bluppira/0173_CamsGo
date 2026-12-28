/*
 * File    : UserRepository.kt
 * Package : com.example.projectakhir.data.repository
 * Fungsi  : Penghubung ViewModel profil dan pengaturan dengan REST API.
 * Isi     : me(), updateMe() (nama panggilan dan bio), uploadPhoto(),
 *           changePassword(), profile() (profil publik), posts(),
 *           toggleLike() (like post dari halaman profil)
 */
package com.example.projectakhir.data.repository

import com.example.projectakhir.data.local.TokenStore
import com.example.projectakhir.data.remote.ApiService
import com.example.projectakhir.data.remote.PasswordRequest
import com.example.projectakhir.data.remote.ProfileUpdateRequest
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody

class UserRepository(api: ApiService, store: TokenStore) : BaseRepository(api, store) {

    suspend fun me() = call("Me") { api.me(it) }

    suspend fun updateMe(nickname: String, bio: String?) =
        call("UpdateMe") { api.updateMe(it, ProfileUpdateRequest(nickname, bio)) }

    suspend fun uploadPhoto(jpeg: ByteArray) = call("UploadPhoto") {
        val part = MultipartBody.Part.createFormData(
            "photo", "photo.jpg", jpeg.toRequestBody("image/jpeg".toMediaType())
        )
        api.uploadPhoto(it, part)
    }

    suspend fun changePassword(old: String, new: String) =
        call("ChangePassword") { api.changePassword(it, PasswordRequest(old, new)) }

    suspend fun profile(id: Int) = call("Profile") { api.getUserProfile(it, id) }

    suspend fun posts(id: Int) = call("UserPosts") { api.getUserPosts(it, id) }

    suspend fun toggleLike(id: Int) = call("Like") { api.toggleLike(it, id) }
}
// ===== AKHIR FILE =====