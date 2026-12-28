/*
 * File    : PostViewModel.kt
 * Package : com.example.projectakhir.ui.home
 * Fungsi  : Mengelola state fitur Post dan Komentar (MVVM).
 * Isi     : PostUi, CommentUi -> bentuk data untuk tampilan
 *           PostUiState       -> state layar (post, komentar, pengguna, form)
 *           Post     : loadFeed() (membatalkan permintaan lama), refresh(),
 *                      loadDetail(), toggleLike(), delete(), save() (teks +
 *                      gambar lampiran), resetForm()
 *           Komentar : loadComments(), sendComment() (tambah/ubah),
 *                      deleteComment(), clearCommentError()
 *           Laporan  : reportPost(), reportComment(), clearInfo()
 */
package com.example.projectakhir.ui.home

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.projectakhir.data.local.TokenStore
import com.example.projectakhir.data.remote.ApiClient
import com.example.projectakhir.data.remote.CommentDto
import com.example.projectakhir.data.remote.MeDto
import com.example.projectakhir.data.remote.PostDto
import com.example.projectakhir.data.repository.PostRepository
import com.example.projectakhir.util.TimeFormat
import com.example.projectakhir.util.Validators
import kotlinx.coroutines.Job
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
    val nickname: String,
    val role: String,          // "Mahasiswa", "Dosen", atau "Admin"
    val time: String,
    val content: String,
    val hashtags: List<String>,
    val likes: Int,
    val comments: Int,
    val liked: Boolean,
    val edited: Boolean,
    val imageUrl: String? = null,  // path gambar lampiran, contoh "/uploads/post_5.jpg"
    val authorPhoto: String? = null
)

// ----- Data komentar untuk tampilan -----
data class CommentUi(
    val id: Int,
    val userId: Int,
    val author: String,
    val nickname: String,
    val role: String,
    val time: String,
    val content: String,
    val edited: Boolean,
    val authorPhoto: String? = null
)

fun roleLabel(role: String) = when (role) {
    "DOSEN" -> "Dosen"
    "ADMIN" -> "Admin"
    else -> "Mahasiswa"
}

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
    edited = updatedAt != createdAt,
    imageUrl = imageUrl,
    authorPhoto = authorPhoto
)

private fun CommentDto.toUi() = CommentUi(
    id = id,
    userId = userId,
    author = author,
    nickname = nickname.orEmpty(),
    role = roleLabel(role),
    time = TimeFormat.relative(createdAt),
    content = content,
    edited = updatedAt != createdAt,
    authorPhoto = authorPhoto
)

// ----- State layar -----
data class PostUiState(
    val posts: List<PostUi> = emptyList(),
    val loading: Boolean = false,
    val error: String? = null,
    val me: MeDto? = null,
    val detail: PostUi? = null,
    val saving: Boolean = false,
    val formError: String? = null,
    val saved: Boolean = false,
    val comments: List<CommentUi> = emptyList(),   // komentar pada post yang dibuka
    val sendingComment: Boolean = false,
    val commentError: String? = null,
    val info: String? = null                       // pesan singkat (toast)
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
    private var loadJob: Job? = null
    private var createdId: Int? = null   // post baru yang teksnya sudah tersimpan

    init {
        loadMe()
    }

    // ===================== PENGGUNA =====================
    fun loadMe() {
        viewModelScope.launch {
            repo.me().onSuccess { me -> _state.update { it.copy(me = me) } }
        }
    }

    // ===================== POST =====================

    // READ + SEARCH; permintaan sebelumnya dibatalkan agar hasil lama tidak menimpa hasil baru
    fun loadFeed(query: String? = null, mine: Boolean = false) {
        lastQuery = query
        lastMine = mine
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            repo.list(query, mine).fold(
                onSuccess = { list -> _state.update { it.copy(loading = false, posts = list.map { p -> p.toUi() }) } },
                onFailure = { e -> _state.update { it.copy(loading = false, error = e.message) } }
            )
        }
    }

    fun refresh() = loadFeed(lastQuery, lastMine)

    fun loadDetail(id: Int) {
        viewModelScope.launch {
            repo.detail(id).fold(
                onSuccess = { p -> _state.update { it.copy(detail = p.toUi(), error = null) } },
                onFailure = { e -> _state.update { it.copy(error = e.message) } }
            )
        }
    }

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

    // CREATE (postId null) atau UPDATE (postId ada), dengan validasi dulu.
    // image       = gambar baru (JPEG) yang dipilih, null jika tidak ada
    // removeImage = true jika gambar lama dihapus saat mengubah post
    fun save(postId: Int?, content: String, image: ByteArray? = null, removeImage: Boolean = false) {
        val err = Validators.postError(content)
        if (err != null) {
            _state.update { it.copy(formError = err) }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(saving = true, formError = null) }
            // Jika teks sudah tersimpan tetapi gambar gagal, percobaan berikutnya
            // memperbarui post yang sama supaya post tidak dobel
            val targetId = postId ?: createdId
            val result = if (targetId == null) repo.create(content.trim())
            else repo.update(targetId, content.trim())
            result.fold(
                onSuccess = { post ->
                    if (postId == null) createdId = post.id
                    // Setelah teks tersimpan, urus gambarnya
                    val imageResult = when {
                        image != null -> repo.uploadImage(post.id, image)
                        removeImage -> repo.removeImage(post.id)
                        else -> null
                    }
                    if (imageResult != null && imageResult.isFailure) {
                        _state.update {
                            it.copy(
                                saving = false,
                                formError = "Post tersimpan, tetapi gambar gagal diproses: " +
                                        imageResult.exceptionOrNull()?.message
                            )
                        }
                    } else {
                        createdId = null
                        _state.update { it.copy(saving = false, saved = true) }
                    }
                },
                onFailure = { e -> _state.update { it.copy(saving = false, formError = e.message) } }
            )
        }
    }

    fun resetForm() {
        _state.update { it.copy(saving = false, formError = null, saved = false) }
    }

    // ===================== KOMENTAR =====================

    // READ + SEARCH komentar pada satu post
    fun loadComments(postId: Int, query: String? = null) {
        viewModelScope.launch {
            repo.comments(postId, query).fold(
                onSuccess = { list -> _state.update { it.copy(comments = list.map { c -> c.toUi() }) } },
                onFailure = { e -> _state.update { it.copy(commentError = e.message) } }
            )
        }
    }

    // CREATE (editingId null) atau UPDATE (editingId ada)
    fun sendComment(postId: Int, editingId: Int?, content: String, onDone: () -> Unit) {
        val text = content.trim()
        val err = when {
            text.isEmpty() -> "Komentar tidak boleh kosong"
            Validators.wordCount(text) > Validators.MAX_POST_WORDS ->
                "Komentar maksimal ${Validators.MAX_POST_WORDS} kata"
            else -> null
        }
        if (err != null) {
            _state.update { it.copy(commentError = err) }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(sendingComment = true, commentError = null) }
            val result = if (editingId == null) repo.addComment(postId, text)
            else repo.updateComment(editingId, text)
            result.fold(
                onSuccess = {
                    _state.update { it.copy(sendingComment = false) }
                    loadComments(postId)
                    loadDetail(postId) // perbarui jumlah komentar pada post
                    onDone()
                },
                onFailure = { e -> _state.update { it.copy(sendingComment = false, commentError = e.message) } }
            )
        }
    }

    // DELETE komentar (pemilik atau admin)
    fun deleteComment(postId: Int, id: Int) {
        viewModelScope.launch {
            repo.deleteComment(id).fold(
                onSuccess = {
                    _state.update { s -> s.copy(comments = s.comments.filterNot { it.id == id }) }
                    loadDetail(postId)
                },
                onFailure = { e -> _state.update { it.copy(commentError = e.message) } }
            )
        }
    }

    fun clearCommentError() {
        _state.update { it.copy(commentError = null) }
    }

    // ===================== LAPORAN =====================
    fun reportPost(id: Int, reason: String) = report { repo.reportPost(id, reason) }

    fun reportComment(id: Int, reason: String) = report { repo.reportComment(id, reason) }

    private fun report(block: suspend () -> Result<Any>) {
        viewModelScope.launch {
            val message = block().fold(
                onSuccess = { "Laporan terkirim ke admin" },
                onFailure = { it.message ?: "Laporan gagal dikirim" }
            )
            _state.update { it.copy(info = message) }
        }
    }

    fun clearInfo() {
        _state.update { it.copy(info = null) }
    }
}
// ===== AKHIR FILE =====