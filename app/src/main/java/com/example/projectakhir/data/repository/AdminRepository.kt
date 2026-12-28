/*
 * File    : AdminRepository.kt
 * Package : com.example.projectakhir.data.repository
 * Fungsi  : Penghubung Panel Admin dengan REST API pengguna (REQ-ROLE-3).
 * Isi     : users() (lihat + cari + filter peran), setActive()
 */
package com.example.projectakhir.data.repository

import com.example.projectakhir.data.local.TokenStore
import com.example.projectakhir.data.remote.ActiveRequest
import com.example.projectakhir.data.remote.ApiService

class AdminRepository(api: ApiService, store: TokenStore) : BaseRepository(api, store) {

    suspend fun users(query: String?, role: String?) =
        call("AdminUsers") { api.getAdminUsers(it, query?.trim()?.ifBlank { null }, role) }

    suspend fun setActive(id: Int, active: Boolean) =
        call("AdminActive") { api.setUserActive(it, id, ActiveRequest(active)) }
}
// ===== AKHIR FILE =====