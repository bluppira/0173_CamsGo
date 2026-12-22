/*
 * File    : PostModels.kt
 * Package : com.example.projectakhir.data.remote
 * Fungsi  : Data class JSON untuk fitur Post.
 * Isi     : PostDto (post dari server, lengkap dengan penulis, jumlah like,
 *           jumlah komentar, status like, dan hashtag); PostRequest (isi post
 *           yang dikirim saat membuat atau mengubah post).
 *           @SerializedName menyamakan nama kolom snake_case dari server.
 */
package com.example.projectakhir.data.remote

import com.google.gson.annotations.SerializedName

data class PostDto(
    val id: Int,
    val content: String,
    @SerializedName("image_url") val imageUrl: String?,
    @SerializedName("created_at") val createdAt: String,
    @SerializedName("updated_at") val updatedAt: String,
    @SerializedName("user_id") val userId: Int,
    val author: String,
    val nickname: String?,
    val role: String,
    val likes: Int,
    val comments: Int,
    val liked: Boolean,
    val hashtags: List<String>
)

data class PostRequest(val content: String)