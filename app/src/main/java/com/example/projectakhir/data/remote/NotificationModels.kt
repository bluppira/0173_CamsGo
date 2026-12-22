/*
 * File    : NotificationModels.kt
 * Package : com.example.projectakhir.data.remote
 * Fungsi  : Data class JSON untuk fitur Notifikasi.
 * Isi     : NotificationDto (satu notifikasi), CountResponse (jumlah belum dibaca).
 *           type: COMMENT (komentar), ANNOUNCEMENT (pengumuman dosen), MESSAGE (pesan baru)
 */
package com.example.projectakhir.data.remote

import com.google.gson.annotations.SerializedName

data class NotificationDto(
    val id: Int,
    val type: String,
    val content: String,
    @SerializedName("post_id") val postId: Int?,
    @SerializedName("channel_id") val channelId: Int?,
    @SerializedName("is_read") val isRead: Boolean,
    @SerializedName("created_at") val createdAt: String
)

data class CountResponse(val count: Int)