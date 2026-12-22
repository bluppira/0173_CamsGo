/*
 * File    : NotificationViewModel.kt
 * Package : com.example.projectakhir.ui.notification
 * Fungsi  : Mengelola state fitur Notifikasi (MVVM).
 * Isi     : NotifFilter (Semua/Komentar/Pengumuman/Pesan), NotifUi, NotifUiState
 *           load() (Read + Search), setFilter(), loadUnread() (lencana),
 *           open() (tandai terbaca lalu buka konten), markRead(),
 *           markAllRead(), delete()
 */
package com.example.projectakhir.ui.notification

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.projectakhir.data.local.TokenStore
import com.example.projectakhir.data.remote.ApiClient
import com.example.projectakhir.data.remote.NotificationDto
import com.example.projectakhir.data.repository.NotificationRepository
import com.example.projectakhir.util.TimeFormat
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// Filter tipe notifikasi (type = nilai kolom type di database)
enum class NotifFilter(val label: String, val type: String?) {
    SEMUA("Semua", null),
    KOMENTAR("Komentar", "COMMENT"),
    PENGUMUMAN("Pengumuman", "ANNOUNCEMENT"),
    PESAN("Pesan", "MESSAGE")
}

data class NotifUi(
    val id: Int,
    val type: String,
    val content: String,
    val postId: Int?,
    val channelId: Int?,
    val isRead: Boolean,
    val time: String
)

private fun NotificationDto.toUi() = NotifUi(
    id = id,
    type = type,
    content = content,
    postId = postId,
    channelId = channelId,
    isRead = isRead,
    time = TimeFormat.relative(createdAt)
)

data class NotifUiState(
    val items: List<NotifUi> = emptyList(),
    val filter: NotifFilter = NotifFilter.SEMUA,
    val unread: Int = 0,
    val loading: Boolean = false,
    val error: String? = null
)

class NotificationViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = NotificationRepository(ApiClient.api, TokenStore(app))

    private val _state = MutableStateFlow(NotifUiState())
    val state: StateFlow<NotifUiState> = _state.asStateFlow()

    private var lastQuery: String? = null
    private var loadJob: Job? = null

    // READ + SEARCH berdasarkan kata kunci dan tipe
    fun load(query: String? = lastQuery) {
        lastQuery = query
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            repo.list(query, _state.value.filter.type).fold(
                onSuccess = { list -> _state.update { it.copy(loading = false, items = list.map { n -> n.toUi() }) } },
                onFailure = { e -> _state.update { it.copy(loading = false, error = e.message) } }
            )
        }
        loadUnread()
    }

    fun setFilter(filter: NotifFilter) {
        _state.update { it.copy(filter = filter) }
        load()
    }

    // Jumlah belum dibaca untuk lencana ikon lonceng (REQ-NOTIF-1)
    fun loadUnread() {
        viewModelScope.launch {
            repo.unread().onSuccess { c -> _state.update { it.copy(unread = c.count) } }
        }
    }

    // Ubah tampilan satu notifikasi menjadi terbaca
    private fun markLocal(id: Int) {
        _state.update { s ->
            val wasUnread = s.items.any { it.id == id && !it.isRead }
            s.copy(
                items = s.items.map { if (it.id == id) it.copy(isRead = true) else it },
                unread = if (wasUnread) (s.unread - 1).coerceAtLeast(0) else s.unread
            )
        }
    }

    // Ketuk notifikasi: tandai terbaca, lalu buka konten terkait
    fun open(n: NotifUi, onOpen: (NotifUi) -> Unit) {
        if (!n.isRead) {
            viewModelScope.launch { repo.markRead(n.id).onSuccess { markLocal(n.id) } }
        }
        onOpen(n)
    }

    // UPDATE satu (REQ-NOTIF-2)
    fun markRead(id: Int) {
        viewModelScope.launch {
            repo.markRead(id).fold(
                onSuccess = { markLocal(id) },
                onFailure = { e -> _state.update { it.copy(error = e.message) } }
            )
        }
    }

    // UPDATE semua
    fun markAllRead() {
        viewModelScope.launch {
            repo.markAllRead().fold(
                onSuccess = {
                    _state.update { s -> s.copy(items = s.items.map { it.copy(isRead = true) }, unread = 0) }
                },
                onFailure = { e -> _state.update { it.copy(error = e.message) } }
            )
        }
    }

    // DELETE (REQ-NOTIF-3)
    fun delete(id: Int) {
        viewModelScope.launch {
            repo.delete(id).fold(
                onSuccess = {
                    _state.update { s ->
                        val wasUnread = s.items.any { it.id == id && !it.isRead }
                        s.copy(
                            items = s.items.filterNot { it.id == id },
                            unread = if (wasUnread) (s.unread - 1).coerceAtLeast(0) else s.unread
                        )
                    }
                },
                onFailure = { e -> _state.update { it.copy(error = e.message) } }
            )
        }
    }
}
// ===== AKHIR FILE =====