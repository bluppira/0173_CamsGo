/*
 * File    : ChannelModels.kt
 * Package : com.example.projectakhir.data.remote
 * Fungsi  : Data class JSON untuk channel, anggota, pesan, laporan,
 *           ganti password, dan Panel Admin.
 */
package com.example.projectakhir.data.remote

import com.google.gson.annotations.SerializedName

// ----- Channel mata kuliah -----
data class ChannelDto(
    val id: Int,
    @SerializedName("course_code") val courseCode: String,
    val name: String,
    val description: String?,
    @SerializedName("my_role") val myRole: String?,          // MEMBER, LECTURER, atau null (bukan anggota)
    @SerializedName("member_count") val memberCount: Int,
    @SerializedName("last_message") val lastMessage: String?,
    @SerializedName("last_sender") val lastSender: String?,
    @SerializedName("last_at") val lastAt: String?
)

data class ChannelRequest(
    @SerializedName("course_code") val courseCode: String,
    val name: String,
    val description: String?
)

// ----- Anggota channel -----
data class MemberDto(
    @SerializedName("user_id") val userId: Int,
    val nama: String,
    val email: String,
    val role: String,
    @SerializedName("photo_url") val photoUrl: String?,
    @SerializedName("member_role") val memberRole: String
)

data class MemberRequest(val email: String)

// ----- Pesan -----
data class MessageDto(
    val id: Int,
    @SerializedName("sender_id") val senderId: Int,
    val sender: String,
    val role: String,
    @SerializedName("sender_photo") val senderPhoto: String?,
    val content: String,
    @SerializedName("is_announcement") val isAnnouncement: Boolean,
    @SerializedName("created_at") val createdAt: String
)

data class MessageRequest(
    val content: String,
    @SerializedName("is_announcement") val isAnnouncement: Boolean = false
)

// ----- Laporan konten (isi salah satu id) -----
data class ReportRequest(
    val reason: String,
    @SerializedName("post_id") val postId: Int? = null,
    @SerializedName("comment_id") val commentId: Int? = null,
    @SerializedName("message_id") val messageId: Int? = null
)

// ----- Ganti password -----
data class PasswordRequest(
    @SerializedName("old_password") val oldPassword: String,
    @SerializedName("new_password") val newPassword: String
)

// ----- Panel Admin: pengguna -----
data class AdminUserDto(
    val id: Int,
    val nama: String,
    val email: String,
    val nickname: String?,
    val role: String,
    @SerializedName("is_active") val isActive: Boolean,
    @SerializedName("photo_url") val photoUrl: String?
)

data class ActiveRequest(@SerializedName("is_active") val isActive: Boolean)
// ===== AKHIR FILE =====