/*
 * File    : PostViewModel.kt
 * Package : com.example.projectakhir.ui.home
 * Fungsi  : Mengelola state fitur Post (MVVM): feed, pencarian, post milik
 *           sendiri, detail, form buat/ubah post, like, dan hapus.
 * Isi     : PostUi       -> bentuk data post untuk tampilan
 *           PostUiState  -> state layar (daftar post, loading, error, data
 *                           pengguna yang login, detail, status form)
 *           loadFeed(), refresh(), loadDetail(), toggleLike(), delete(),
 *           save() (buat atau ubah), resetForm()
 */
package com.example.projectakhir.ui.home

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.projectakhir.data.local.TokenStore
import com.example.projectakhir.data.remote.ApiClient
import com.example.projectakhir.data.remote.MeDto
import com.example.projectakhir.data.remote.PostDto
import com.example.projectakhir.data.repository.PostRepository
import com.example.projectakhir.util.TimeFormat
import com.example.projectakhir.util.Validators
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// ----- Data post untuk tampilan -----
data class PostUi(
    val id: Int,
    val userId: Int,
    val author: String,
    val nickname: String,      // nama panggilan, ditampilkan sebagai @nickname
    val role: String,          // "Mahasiswa", "Dosen", atau "Admin"
    val time: String,          // contoh "5 menit lalu"
    val content: String,
    val hashtags: List<String>,
    val likes: Int,
    val comments: Int,
    val liked: Boolean,
    val edited: Boolean        // true jika post pernah diubah
)

fun roleLabel(role: String) = when (role) {
    "DOSEN" -> "Dosen"
    "ADMIN" -> "Admin"
    else -> "Mahasiswa"
}

// Mengubah data dari server menjadi data tampilan
private fun PostDto.toUi() = PostUi(
    id = id,
    userId = userId,
    author = author,
    nickname = nickname.orEmpty(),
    role = roleLabel(role),
    time = TimeFormat.relative(createdAt),
    content = content,
    hashtags = hashtags,
    likes = likes,
    comments = comments,
    liked = liked,
    edited = updatedAt != createdAt
)

// ----- State layar -----
data class PostUiState(
    val posts: List<PostUi> = emptyList(),
    val loading: Boolean = false,
    val error: String? = null,
    val me: MeDto? = null,         // data pengguna yang login (profil, tombol ubah/hapus)
    val detail: PostUi? = null,    // post yang sedang dibuka
    val saving: Boolean = false,   // form sedang menyimpan
    val formError: String? = null,
    val saved: Boolean = false     // form berhasil disimpan
) {
    val meId: Int? get() = me?.id
    val isAdmin: Boolean get() = me?.role == "ADMIN"
}

class PostViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = PostRepository(ApiClient.api, TokenStore(app))

    private val _state = MutableStateFlow(PostUiState())
    val state: StateFlow<PostUiState> = _state.asStateFlow()

    private var lastQuery: String? = null
    private var lastMine = false

    init {
        loadMe()
    }

    // Ambil data pengguna yang sedang login
    fun loadMe() {
        viewModelScope.launch {
            repo.me().onSuccess { me -> _state.update { it.copy(me = me) } }
        }
    }

    // READ + SEARCH: query null = semua post; mine = true = post milik sendiri
    fun loadFeed(query: String? = null, mine: Boolean = false) {
        lastQuery = query
        lastMine = mine
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            repo.list(query, mine).fold(
                onSuccess = { list -> _state.update { it.copy(loading = false, posts = list.map { p -> p.toUi() }) } },
                onFailure = { e -> _state.update { it.copy(loading = false, error = e.message) } }
            )
        }
    }

    fun refresh() = loadFeed(lastQuery, lastMine)

    // READ satu post (detail dan form ubah)
    fun loadDetail(id: Int) {
        viewModelScope.launch {
            repo.detail(id).fold(
                onSuccess = { p -> _state.update { it.copy(detail = p.toUi(), error = null) } },
                onFailure = { e -> _state.update { it.copy(error = e.message) } }
            )
        }
    }

    // Suka / batal suka, lalu perbarui post di daftar dan detail
    fun toggleLike(id: Int) {
        viewModelScope.launch {
            repo.toggleLike(id).fold(
                onSuccess = { p ->
                    val ui = p.toUi()
                    _state.update { s ->
                        s.copy(
                            posts = s.posts.map { if (it.id == id) ui else it },
                            detail = if (s.detail?.id == id) ui else s.detail
                        )
                    }
                },
                onFailure = { e -> _state.update { it.copy(error = e.message) } }
            )
        }
    }

    // DELETE: hapus dari server lalu dari daftar
    fun delete(id: Int, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repo.delete(id).fold(
                onSuccess = {
                    _state.update { s -> s.copy(posts = s.posts.filterNot { it.id == id }) }
                    onDone()
                },
                onFailure = { e -> _state.update { it.copy(error = e.message) } }
            )
        }
    }

    // CREATE (postId null) atau UPDATE (postId ada), dengan validasi dulu
    fun save(postId: Int?, content: String) {
        val err = Validators.postError(content)
        if (err != null) {
            _state.update { it.copy(formError = err) }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(saving = true, formError = null) }
            val result = if (postId == null) repo.create(content.trim())
            else repo.update(postId, content.trim())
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