/*
 * File    : ApiService.kt
 * Package : com.example.projectakhir.data.remote
 * Fungsi  : Daftar endpoint REST API yang dipanggil aplikasi (Retrofit).
 * Isi     : Auth       -> activate, login, refresh, logout
 *           User       -> me, getUserProfile, getUserPosts, updateMe
 *           Post       -> getPosts, getPost, createPost, updatePost, deletePost, toggleLike,
 *                         uploadPostImage, deletePostImage (gambar lampiran)
 *           Komentar   -> getComments, createComment, updateComment, deleteComment
 *           To Do      -> getTodos, getTodo, createTodo, updateTodo, setTodoDone, deleteTodo
 *           Notifikasi -> getNotifications, unreadCount, markNotificationRead,
 *                         markAllNotificationsRead, deleteNotification
 *           Endpoint yang butuh login menerima header "Authorization: Bearer <token>".
 */
package com.example.projectakhir.data.remote

import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    // ===== AUTH =====
    @POST("auth/activate")
    suspend fun activate(@Body body: ActivateRequest): Response<LoginResponse>

    @POST("auth/login")
    suspend fun login(@Body body: LoginRequest): Response<LoginResponse>

    @POST("auth/refresh")
    suspend fun refresh(@Body body: RefreshRequest): Response<RefreshResponse>

    @POST("auth/logout")
    suspend fun logout(@Body body: RefreshRequest): Response<MessageResponse>

    // ===== USER =====
    @GET("users/me")
    suspend fun me(@Header("Authorization") auth: String): Response<MeDto>

    @GET("users/{id}")
    suspend fun getUserProfile(@Header("Authorization") auth: String, @Path("id") id: Int): Response<ProfileDto>

    @GET("users/{id}/posts")
    suspend fun getUserPosts(@Header("Authorization") auth: String, @Path("id") id: Int): Response<List<PostDto>>

    @PUT("users/me")
    suspend fun updateMe(@Header("Authorization") auth: String, @Body body: ProfileUpdateRequest): Response<MeDto>

    // ===== POST =====
    @GET("posts")
    suspend fun getPosts(
        @Header("Authorization") auth: String,
        @Query("q") q: String? = null,
        @Query("mine") mine: String? = null
    ): Response<List<PostDto>>

    @GET("posts/{id}")
    suspend fun getPost(@Header("Authorization") auth: String, @Path("id") id: Int): Response<PostDto>

    @POST("posts")
    suspend fun createPost(@Header("Authorization") auth: String, @Body body: PostRequest): Response<PostDto>

    @PUT("posts/{id}")
    suspend fun updatePost(
        @Header("Authorization") auth: String,
        @Path("id") id: Int,
        @Body body: PostRequest
    ): Response<PostDto>

    @DELETE("posts/{id}")
    suspend fun deletePost(@Header("Authorization") auth: String, @Path("id") id: Int): Response<MessageResponse>

    @POST("posts/{id}/like")
    suspend fun toggleLike(@Header("Authorization") auth: String, @Path("id") id: Int): Response<PostDto>

    // Gambar lampiran post (multipart, field "image")
    @Multipart
    @POST("posts/{id}/image")
    suspend fun uploadPostImage(
        @Header("Authorization") auth: String,
        @Path("id") id: Int,
        @Part image: MultipartBody.Part
    ): Response<MessageResponse>

    @DELETE("posts/{id}/image")
    suspend fun deletePostImage(@Header("Authorization") auth: String, @Path("id") id: Int): Response<MessageResponse>

    // ===== KOMENTAR =====
    @GET("posts/{id}/comments")
    suspend fun getComments(
        @Header("Authorization") auth: String,
        @Path("id") postId: Int,
        @Query("q") q: String? = null
    ): Response<List<CommentDto>>

    @POST("posts/{id}/comments")
    suspend fun createComment(
        @Header("Authorization") auth: String,
        @Path("id") postId: Int,
        @Body body: CommentRequest
    ): Response<CommentDto>

    @PUT("comments/{id}")
    suspend fun updateComment(
        @Header("Authorization") auth: String,
        @Path("id") id: Int,
        @Body body: CommentRequest
    ): Response<CommentDto>

    @DELETE("comments/{id}")
    suspend fun deleteComment(@Header("Authorization") auth: String, @Path("id") id: Int): Response<MessageResponse>

    // ===== TO DO =====
    // q = kata kunci judul atau mata kuliah
    @GET("todos")
    suspend fun getTodos(
        @Header("Authorization") auth: String,
        @Query("q") q: String? = null
    ): Response<List<TodoDto>>

    @GET("todos/{id}")
    suspend fun getTodo(@Header("Authorization") auth: String, @Path("id") id: Int): Response<TodoDto>

    @POST("todos")
    suspend fun createTodo(@Header("Authorization") auth: String, @Body body: TodoRequest): Response<TodoDto>

    @PUT("todos/{id}")
    suspend fun updateTodo(
        @Header("Authorization") auth: String,
        @Path("id") id: Int,
        @Body body: TodoRequest
    ): Response<TodoDto>

    @PATCH("todos/{id}/done")
    suspend fun setTodoDone(
        @Header("Authorization") auth: String,
        @Path("id") id: Int,
        @Body body: DoneRequest
    ): Response<TodoDto>

    @DELETE("todos/{id}")
    suspend fun deleteTodo(@Header("Authorization") auth: String, @Path("id") id: Int): Response<MessageResponse>

    // ===== NOTIFIKASI =====
    // q = kata kunci isi, type = COMMENT / ANNOUNCEMENT / MESSAGE
    @GET("notifications")
    suspend fun getNotifications(
        @Header("Authorization") auth: String,
        @Query("q") q: String? = null,
        @Query("type") type: String? = null
    ): Response<List<NotificationDto>>

    @GET("notifications/unread-count")
    suspend fun unreadCount(@Header("Authorization") auth: String): Response<CountResponse>

    @PATCH("notifications/{id}/read")
    suspend fun markNotificationRead(
        @Header("Authorization") auth: String,
        @Path("id") id: Int
    ): Response<NotificationDto>

    @PATCH("notifications/read-all")
    suspend fun markAllNotificationsRead(@Header("Authorization") auth: String): Response<MessageResponse>

    @DELETE("notifications/{id}")
    suspend fun deleteNotification(@Header("Authorization") auth: String, @Path("id") id: Int): Response<MessageResponse>
}
// ===== AKHIR FILE =====