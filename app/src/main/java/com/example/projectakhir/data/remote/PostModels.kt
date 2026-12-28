/*
 * File    : PostModels.kt
 * Package : com.example.projectakhir.data.remote
 * Fungsi  : Data class JSON untuk fitur Post dan Komentar.
 * Isi     : PostDto, PostRequest (post);
 *           CommentDto, CommentRequest (komentar).
 *           @SerializedName menyamakan nama kolom snake_case dari server.
 */
package com.example.projectakhir.data.remote

import com.google.gson.annotations.SerializedName

// ----- Post -----
data class PostDto(
    val id: Int,
    val content: String,
    @SerializedName("image_url") val imageUrl: String?,
    @SerializedName("author_photo") val authorPhoto: String?,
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

// ----- Komentar -----
data class CommentDto(
    val id: Int,
    @SerializedName("post_id") val postId: Int,
    val content: String,
    @SerializedName("created_at") val createdAt: String,
    @SerializedName("updated_at") val updatedAt: String,
    @SerializedName("user_id") val userId: Int,
    val author: String,
    val nickname: String?,
    @SerializedName("author_photo") val authorPhoto: String?,
    val role: String
)

data class CommentRequest(val content: String)