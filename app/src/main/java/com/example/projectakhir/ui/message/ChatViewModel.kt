/*
 * File    : ChatViewModel.kt
 * Package : com.example.projectakhir.ui.message
 * Fungsi  : State chat satu channel mata kuliah (REQ-MSG-2 s.d. 6).
 * Isi     : open()    -> data channel dan pengguna
 *           refresh() -> Read + Search pesan (dipanggil berkala tiap 4 detik)
 *           send()    -> kirim pesan; bila gagal, pesan ditandai gagal
 *           retry(), cancelPending() -> kirim ulang / buang pesan gagal
 *           edit(), delete(), report()
 */
package com.example.projectakhir.ui.message

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.projectakhir.data.local.TokenStore
import com.example.projectakhir.data.remote.ApiClient
import com.example.projectakhir.data.remote.ChannelDto
import com.example.projectakhir.data.remote.MeDto
import com.example.projectakhir.data.remote.MessageDto
import com.example.projectakhir.data.repository.ChannelRepository
import com.example.projectakhir.data.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// Pesan yang sedang dikirim atau gagal terkirim (belum ada di server)
data class PendingMessage(
    val localId: Long,
    val content: String,
    val announcement: Boolean,
    val failed: Boolean = false
)

data class ChatUiState(
    val me: MeDto? = null,
    val channel: ChannelDto? = null,
    val messages: List<MessageDto> = emptyList(),
    val pending: List<PendingMessage> = emptyList(),
    val loading: Boolean = true,
    val error: String? = null,
    val info: String? = null          // pesan singkat (toast)
) {
    val isAdmin: Boolean get() = me?.role == "ADMIN"
    val isMember: Boolean get() = channel?.myRole != null
    val isLecturer: Boolean get() = channel?.myRole == "LECTURER"
}

class ChatViewModel(app: Application) : AndroidViewModel(app) {

    private val store = TokenStore(app)
    private val repo = ChannelRepository(ApiClient.api, store)
    private val userRepo = UserRepository(ApiClient.api, store)

    private val _state = MutableStateFlow(ChatUiState())
    val state: StateFlow<ChatUiState> = _state.asStateFlow()

    private var channelId = 0
    private var query = ""
    private var nextLocalId = 1L

    fun open(id: Int) {
        channelId = id
        viewModelScope.launch {
            userRepo.me().onSuccess { me -> _state.update { it.copy(me = me) } }
            repo.detail(id).fold(
                onSuccess = { ch -> _state.update { it.copy(channel = ch) } },
                onFailure = { e -> _state.update { it.copy(error = e.message, loading = false) } }
            )
        }
    }

    suspend fun refresh(q: String = query) {
        query = q
        repo.messages(channelId, q).fold(
            onSuccess = { list ->
                // Abaikan hasil pencarian lama
                if (q == query) _state.update { it.copy(messages = list, loading = false, error = null) }
            },
            onFailure = { e -> _state.update { it.copy(loading = false, error = e.message) } }
        )
    }

    // CREATE
    fun send(content: String, announcement: Boolean) {
        val text = content.trim()
        if (text.isEmpty()) return
        val item = PendingMessage(nextLocalId++, text, announcement)
        _state.update { it.copy(pending = it.pending + item) }
        deliver(item)
    }

    // Kirim lagi pesan yang gagal (REQ-MSG-6)
    fun retry(item: PendingMessage) {
        val again = item.copy(failed = false)
        replacePending(item.localId, again)
        deliver(again)
    }

    fun cancelPending(item: PendingMessage) = replacePending(item.localId, null)

    private fun replacePending(localId: Long, new: PendingMessage?) {
        _state.update { s -> s.copy(pending = s.pending.mapNotNull { if (it.localId == localId) new else it }) }
    }

    private fun deliver(item: PendingMessage) {
        viewModelScope.launch {
            repo.send(channelId, item.content, item.announcement).fold(
                onSuccess = {
                    refresh()
                    replacePending(item.localId, null)
                },
                onFailure = { e ->
                    replacePending(item.localId, item.copy(failed = true))
                    _state.update { it.copy(info = e.message) }
                }
            )
        }
    }

    // UPDATE (pesan sendiri)
    fun edit(messageId: Int, content: String) = act { repo.updateMessage(channelId, messageId, content.trim()) }

    // DELETE (pesan sendiri, atau semua pesan untuk admin)
    fun delete(messageId: Int) = act { repo.deleteMessage(channelId, messageId) }

    fun report(messageId: Int, reason: String) =
        act("Laporan terkirim ke admin") { repo.reportMessage(messageId, reason) }

    // Jalankan aksi, lalu muat ulang pesan atau tampilkan pesan error
    private fun act(success: String? = null, block: suspend () -> Result<Any>) {
        viewModelScope.launch {
            block().fold(
                onSuccess = {
                    _state.update { it.copy(info = success) }
                    refresh()
                },
                onFailure = { e -> _state.update { it.copy(info = e.message) } }
            )
        }
    }

    fun clearInfo() {
        _state.update { it.copy(info = null) }
    }
}
// ===== AKHIR FILE =====