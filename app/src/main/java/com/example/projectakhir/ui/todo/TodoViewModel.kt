/*
 * File    : TodoViewModel.kt
 * Package : com.example.projectakhir.ui.todo
 * Fungsi  : Mengelola state fitur To Do List (MVVM).
 * Isi     : TodoUi, Urgency, TodoFilter -> data dan pilihan tampilan
 *           TodoUiState -> daftar tugas, filter, loading, error, form
 *           load() (Read + Search, membatalkan permintaan lama), setFilter(),
 *           toggleDone(), delete(), loadForEdit() (dipakai Detail dan form
 *           Update), save() (Create/Update dengan validasi judul tanpa simbol
 *           dan tenggat), loadChannels() (pilihan mata kuliah), resetForm()
 */
package com.example.projectakhir.ui.todo

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.projectakhir.data.local.TokenStore
import com.example.projectakhir.data.remote.ApiClient
import com.example.projectakhir.data.remote.ChannelDto
import com.example.projectakhir.data.remote.TodoDto
import com.example.projectakhir.data.remote.TodoRequest
import com.example.projectakhir.data.repository.ChannelRepository
import com.example.projectakhir.data.repository.TodoRepository
import com.example.projectakhir.util.TimeFormat
import com.example.projectakhir.util.Validators
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// Tingkat kedesakan tugas, menentukan warna kartu
enum class Urgency { TERLAMBAT, SEGERA, NORMAL, SELESAI }

// Pilihan filter di atas daftar
enum class TodoFilter(val label: String) { SEMUA("Semua"), AKTIF("Belum selesai"), SELESAI("Selesai") }

data class TodoUi(
    val id: Int,
    val title: String,
    val description: String,
    val dueMillis: Long,
    val dueText: String,      // contoh "Hari ini, 23:59"
    val isDone: Boolean,
    val channelId: Int?,      // mata kuliah terkait (opsional)
    val course: String?,      // contoh "PAM-C • Pengembangan Aplikasi Mobile"
    val urgency: Urgency
)

private const val DAY = 24 * 60 * 60 * 1000L

private fun TodoDto.toUi(now: Long = System.currentTimeMillis()): TodoUi {
    val due = TimeFormat.parse(dueDate) ?: 0L
    return TodoUi(
        id = id,
        title = title,
        description = description.orEmpty(),
        dueMillis = due,
        dueText = TimeFormat.due(due, now),
        isDone = isDone,
        channelId = channelId,
        course = when {
            courseCode != null && courseName != null -> "$courseCode • $courseName"
            else -> courseName
        },
        urgency = when {
            isDone -> Urgency.SELESAI
            due < now -> Urgency.TERLAMBAT
            due - now < DAY -> Urgency.SEGERA     // kurang dari 24 jam lagi
            else -> Urgency.NORMAL
        }
    )
}

data class TodoUiState(
    val todos: List<TodoUi> = emptyList(),
    val filter: TodoFilter = TodoFilter.SEMUA,
    val loading: Boolean = false,
    val error: String? = null,
    val editing: TodoUi? = null,     // tugas yang sedang dilihat (Detail) atau diubah (form Update)
    val saving: Boolean = false,
    val formError: String? = null,
    val saved: Boolean = false,
    val channels: List<ChannelDto> = emptyList()   // pilihan mata kuliah di form
)

class TodoViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = TodoRepository(ApiClient.api, TokenStore(app))
    private val channelRepo = ChannelRepository(ApiClient.api, TokenStore(app))

    private val _state = MutableStateFlow(TodoUiState())
    val state: StateFlow<TodoUiState> = _state.asStateFlow()

    private var loadJob: Job? = null

    // READ + SEARCH; permintaan sebelumnya dibatalkan agar hasil lama tidak menimpa hasil baru
    fun load(query: String? = null) {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            repo.list(query).fold(
                onSuccess = { list -> _state.update { it.copy(loading = false, todos = list.map { t -> t.toUi() }) } },
                onFailure = { e -> _state.update { it.copy(loading = false, error = e.message) } }
            )
        }
    }

    fun setFilter(filter: TodoFilter) {
        _state.update { it.copy(filter = filter) }
    }

    // Tandai selesai / belum selesai (daftar dan halaman Detail ikut diperbarui)
    fun toggleDone(todo: TodoUi) {
        viewModelScope.launch {
            repo.setDone(todo.id, !todo.isDone).fold(
                onSuccess = { t ->
                    val ui = t.toUi()
                    _state.update { s ->
                        s.copy(
                            todos = s.todos.map { if (it.id == ui.id) ui else it },
                            editing = if (s.editing?.id == ui.id) ui else s.editing
                        )
                    }
                },
                onFailure = { e -> _state.update { it.copy(error = e.message) } }
            )
        }
    }

    // DELETE; onDone dipanggil setelah berhasil (misalnya kembali dari Detail)
    fun delete(id: Int, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repo.delete(id).fold(
                onSuccess = {
                    _state.update { s -> s.copy(todos = s.todos.filterNot { it.id == id }) }
                    onDone()
                },
                onFailure = { e -> _state.update { it.copy(error = e.message) } }
            )
        }
    }

    // Ambil satu tugas (untuk halaman Detail dan form Update)
    fun loadForEdit(id: Int) {
        viewModelScope.launch {
            repo.detail(id).fold(
                onSuccess = { t -> _state.update { it.copy(editing = t.toUi()) } },
                onFailure = { e -> _state.update { it.copy(formError = e.message) } }
            )
        }
    }

    // Mata kuliah yang bisa dipilih = channel yang diikuti pengguna
    fun loadChannels() {
        viewModelScope.launch {
            channelRepo.list().onSuccess { list -> _state.update { it.copy(channels = list) } }
        }
    }

    // CREATE (id null) atau UPDATE (id ada), dengan validasi dulu
    fun save(id: Int?, title: String, description: String, dueMillis: Long?, channelId: Int?) {
        val oldDue = _state.value.editing?.takeIf { it.id == id }?.dueMillis
        val err = when {
            Validators.todoTitleError(title) != null -> Validators.todoTitleError(title)
            dueMillis == null -> "Tenggat wajib diisi"
            dueMillis == oldDue -> null                // tenggat tidak diubah
            else -> Validators.dueError(dueMillis)     // tenggat baru tidak boleh lewat
        }
        if (err != null) {
            _state.update { it.copy(formError = err) }
            return
        }
        val body = TodoRequest(
            title = title.trim(),
            description = description.trim().ifBlank { null },
            dueDate = TimeFormat.toIso(dueMillis!!),
            channelId = channelId
        )
        viewModelScope.launch {
            _state.update { it.copy(saving = true, formError = null) }
            val result = if (id == null) repo.create(body) else repo.update(id, body)
            result.fold(
                onSuccess = { _state.update { it.copy(saving = false, saved = true) } },
                onFailure = { e -> _state.update { it.copy(saving = false, formError = e.message) } }
            )
        }
    }

    fun resetForm() {
        _state.update { it.copy(saving = false, formError = null, saved = false) }
    }
}
// ===== AKHIR FILE =====