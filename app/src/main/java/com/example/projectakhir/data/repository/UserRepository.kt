/*
 * File    : UserRepository.kt
 * Package : com.example.projectakhir.data.repository
 * Fungsi  : Penghubung ViewModel profil dengan REST API data pengguna.
 * Isi     : me(), updateMe() (ubah nama panggilan dan bio),
 *           profile() (profil publik), posts() (post milik pengguna),
 *           toggleLike() (like post dari halaman profil)
 */
package com.example.projectakhir.data.repository

import com.example.projectakhir.data.local.TokenStore
import com.example.projectakhir.data.remote.ApiService
import com.example.projectakhir.data.remote.ProfileUpdateRequest

class UserRepository(api: ApiService, store: TokenStore) : BaseRepository(api, store) {

    suspend fun me() = call("Me") { api.me(it) }

    suspend fun updateMe(nickname: String, bio: String?) =
        call("UpdateMe") { api.updateMe(it, ProfileUpdateRequest(nickname, bio)) }

    suspend fun profile(id: Int) = call("Profile") { api.getUserProfile(it, id) }

    suspend fun posts(id: Int) = call("UserPosts") { api.getUserPosts(it, id) }

    suspend fun toggleLike(id: Int) = call("Like") { api.toggleLike(it, id) }
}