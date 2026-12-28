/*
 * File    : MessageViewModel.kt
 * Package : com.example.projectakhir.ui.message
 * Fungsi  : State daftar channel di tab Message (MVVM).
 * Isi     : refresh() -> Read + Search channel yang diikuti (admin: semua)
 */
package com.example.projectakhir.ui.message

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.projectakhir.data.local.TokenStore
import com.example.projectakhir.data.remote.ApiClient
import com.example.projectakhir.data.remote.ChannelDto
import com.example.projectakhir.data.repository.ChannelRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class ChannelListState(
    val channels: List<ChannelDto> = emptyList(),
    val loading: Boolean = true,
    val error: String? = null
)

class MessageViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = ChannelRepository(ApiClient.api, TokenStore(app))

    private val _state = MutableStateFlow(ChannelListState())
    val state: StateFlow<ChannelListState> = _state.asStateFlow()

    suspend fun refresh(query: String) {
        repo.list(query).fold(
            onSuccess = { list -> _state.update { it.copy(channels = list, loading = false, error = null) } },
            onFailure = { e -> _state.update { it.copy(loading = false, error = e.message) } }
        )
    }
}
// ===== AKHIR FILE =====