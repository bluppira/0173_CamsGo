/*
 * File    : NotificationRepository.kt
 * Package : com.example.projectakhir.data.repository
 * Fungsi  : Penghubung NotificationViewModel dengan REST API fitur Notifikasi.
 * Isi     : list() (Read + Search), unread() (jumlah belum dibaca),
 *           markRead(), markAllRead() (Update), delete() (Delete)
 */
package com.example.projectakhir.data.repository

import com.example.projectakhir.data.local.TokenStore
import com.example.projectakhir.data.remote.ApiService

class NotificationRepository(api: ApiService, store: TokenStore) : BaseRepository(api, store) {

    suspend fun list(query: String? = null, type: String? = null) =
        call("NotifList") { api.getNotifications(it, query?.trim()?.ifBlank { null }, type) }

    suspend fun unread() = call("NotifCount") { api.unreadCount(it) }

    suspend fun markRead(id: Int) = call("NotifRead") { api.markNotificationRead(it, id) }

    suspend fun markAllRead() = call("NotifReadAll") { api.markAllNotificationsRead(it) }

    suspend fun delete(id: Int) = call("NotifDelete") { api.deleteNotification(it, id) }
}