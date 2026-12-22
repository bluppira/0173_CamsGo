/*
 * File    : TodoModels.kt
 * Package : com.example.projectakhir.data.remote
 * Fungsi  : Data class JSON untuk fitur To Do List.
 * Isi     : TodoDto (tugas dari server), TodoRequest (form tambah/ubah),
 *           DoneRequest (tandai selesai).
 */
package com.example.projectakhir.data.remote

import com.google.gson.annotations.SerializedName

data class TodoDto(
    val id: Int,
    val title: String,
    val description: String?,
    @SerializedName("due_date") val dueDate: String,
    @SerializedName("is_done") val isDone: Boolean,
    @SerializedName("channel_id") val channelId: Int?,
    @SerializedName("course_name") val courseName: String?,
    @SerializedName("course_code") val courseCode: String?,
    @SerializedName("created_at") val createdAt: String
)

data class TodoRequest(
    val title: String,
    val description: String?,
    @SerializedName("due_date") val dueDate: String,
    @SerializedName("channel_id") val channelId: Int? = null
)

data class DoneRequest(@SerializedName("is_done") val isDone: Boolean)