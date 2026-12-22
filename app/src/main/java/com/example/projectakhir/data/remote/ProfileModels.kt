/*
 * File    : ProfileModels.kt
 * Package : com.example.projectakhir.data.remote
 * Fungsi  : Data class JSON untuk ubah profil.
 * Isi     : ProfileUpdateRequest (nama panggilan dan bio yang dikirim ke server)
 */
package com.example.projectakhir.data.remote

data class ProfileUpdateRequest(val nickname: String, val bio: String?)