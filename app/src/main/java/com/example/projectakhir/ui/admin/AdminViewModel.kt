/*
 * File    : AdminViewModel.kt
 * Package : com.example.projectakhir.ui.admin
 * Fungsi  : State Panel Admin dan halaman Anggota Channel (REQ-ROLE-3, REQ-MSG-1).
 * Isi     : Pengguna : loadUsers() (lihat, cari, filter peran), setActive()
 *           Channel  : loadChannels(), saveChannel() (tambah/ubah), deleteChannel()
 *           Anggota  : loadMembers(), addMember(), removeMember()
 */
package com.example.projectakhir.ui.admin

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.projectakhir.data.local.TokenStore
import com.example.projectakhir.data.remote.AdminUserDto
import com.example.projectakhir.data.remote.ApiClient
import com.example.projectakhir.data.remote.ChannelDto
import com.example.projectakhir.data.remote.ChannelRequest
import com.example.projectakhir.data.remote.MeDto
import com.example.projectakhir.data.remote.MemberDto
import com.example.projectakhir.data.repository.AdminRepository
import com.example.projectakhir.data.repository.ChannelRepository
import com.example.projectakhir.data.repository.UserRepository
import com.example.projectakhir.util.Validators
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AdminUiState(
    val me: MeDto? = null,
    val users: List<AdminUserDto> = emptyList(),
    val channels: List<ChannelDto> = emptyList(),
    val channel: ChannelDto? = null,             // channel yang anggotanya dibuka
    val members: List<MemberDto> = emptyList(),
    val loading: Boolean = false,
    val error: String? = null,
    val formError: String? = null,               // error di dialog/form
    val info: String? = null                     // pesan singkat (toast)
) {
    val isAdmin: Boolean get() = me?.role == "ADMIN"
}

class AdminViewModel(app: Application) : AndroidViewModel(app) {

    private val store = TokenStore(app)
    private val adminRepo = AdminRepository(ApiClient.api, store)
    private val channelRepo = ChannelRepository(ApiClient.api, store)
    private val userRepo = UserRepository(ApiClient.api, store)

    private val _state = MutableStateFlow(AdminUiState())
    val state: StateFlow<AdminUiState> = _state.asStateFlow()

    private var loadJob: Job? = null

    init {
        viewModelScope.launch {
            userRepo.me().onSuccess { me -> _state.update { it.copy(me = me) } }
        }
    }

    // Muat data; permintaan sebelumnya dibatalkan agar hasil lama tidak menimpa
    private fun load(block: suspend () -> Result<AdminUiState.() -> AdminUiState>) {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            block().fold(
                onSuccess = { change -> _state.update { it.change().copy(loading = false) } },
                onFailure = { e -> _state.update { it.copy(loading = false, error = e.message) } }
            )
        }
    }

    // ===================== PENGGUNA =====================
    fun loadUsers(query: String, role: String?) = load {
        adminRepo.users(query, role).map { list -> { copy(users = list) } }
    }

    fun setActive(user: AdminUserDto, active: Boolean) {
        viewModelScope.launch {
            adminRepo.setActive(user.id, active).fold(
                onSuccess = { new ->
                    _state.update { s ->
                        s.copy(
                            users = s.users.map { if (it.id == new.id) new else it },
                            info = "${new.nama} ${if (active) "diaktifkan" else "dinonaktifkan"}"
                        )
                    }
                },
                onFailure = { e -> _state.update { it.copy(info = e.message) } }
            )
        }
    }

    // ===================== CHANNEL =====================
    fun loadChannels(query: String) = load {
        channelRepo.list(query).map { list -> { copy(channels = list) } }
    }

    // CREATE (id null) atau UPDATE (id ada)
    fun saveChannel(id: Int?, code: String, name: String, description: String, onDone: () -> Unit) {
        val err = when {
            code.isBlank() -> "Kode mata kuliah wajib diisi"
            !Regex("^[A-Za-z0-9-]{2,20}$").matches(code.trim()) -> "Kode 2–20 karakter: huruf, angka, atau tanda -"
            name.isBlank() -> "Nama mata kuliah wajib diisi"
            else -> null
        }
        if (err != null) {
            _state.update { it.copy(formError = err) }
            return
        }
        val body = ChannelRequest(code.trim(), name.trim(), description.trim().ifBlank { null })
        viewModelScope.launch {
            val result = if (id == null) channelRepo.create(body) else channelRepo.update(id, body)
            result.fold(
                onSuccess = {
                    _state.update { it.copy(formError = null, info = "Channel tersimpan") }
                    onDone()
                },
                onFailure = { e -> _state.update { it.copy(formError = e.message) } }
            )
        }
    }

    fun deleteChannel(id: Int) {
        viewModelScope.launch {
            channelRepo.delete(id).fold(
                onSuccess = {
                    _state.update { s ->
                        s.copy(channels = s.channels.filterNot { it.id == id }, info = "Channel dihapus")
                    }
                },
                onFailure = { e -> _state.update { it.copy(info = e.message) } }
            )
        }
    }

    // ===================== ANGGOTA =====================
    fun loadMembers(channelId: Int) {
        viewModelScope.launch {
            channelRepo.detail(channelId).onSuccess { ch -> _state.update { it.copy(channel = ch) } }
        }
        load { channelRepo.members(channelId).map { list -> { copy(members = list) } } }
    }

    fun addMember(channelId: Int, email: String, onDone: () -> Unit) {
        val err = Validators.emailError(email)
        if (err != null) {
            _state.update { it.copy(formError = err) }
            return
        }
        viewModelScope.launch {
            channelRepo.addMember(channelId, email.trim().lowercase()).fold(
                onSuccess = { list ->
                    _state.update { it.copy(members = list, formError = null, info = "Anggota ditambahkan") }
                    onDone()
                },
                onFailure = { e -> _state.update { it.copy(formError = e.message) } }
            )
        }
    }

    fun removeMember(channelId: Int, userId: Int) {
        viewModelScope.launch {
            channelRepo.removeMember(channelId, userId).fold(
                onSuccess = { list -> _state.update { it.copy(members = list, info = "Anggota dikeluarkan") } },
                onFailure = { e -> _state.update { it.copy(info = e.message) } }
            )
        }
    }

    fun clearFormError() {
        _state.update { it.copy(formError = null) }
    }

    fun clearInfo() {
        _state.update { it.copy(info = null) }
    }
}
// ===== AKHIR FILE =====