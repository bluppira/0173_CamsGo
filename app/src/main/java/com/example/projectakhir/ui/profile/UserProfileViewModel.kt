/*
 * File    : UserProfileViewModel.kt
 * Package : com.example.projectakhir.ui.profile
 * Fungsi  : State halaman profil pengguna lain (hanya lihat).
 * Isi     : UserProfileState (profil, post, loading, error, meId)
 *           load() -> ambil profil publik dan post miliknya
 *           toggleLike() -> like post dari halaman profil
 */
package com.example.projectakhir.ui.profile

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.projectakhir.data.local.TokenStore
import com.example.projectakhir.data.remote.ApiClient
import com.example.projectakhir.data.remote.PostDto
import com.example.projectakhir.data.remote.ProfileDto
import com.example.projectakhir.data.repository.UserRepository
import com.example.projectakhir.ui.home.PostUi
import com.example.projectakhir.ui.home.roleLabel
import com.example.projectakhir.util.TimeFormat
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private fun PostDto.toPostUi() = PostUi(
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

data class UserProfileState(
    val profile: ProfileDto? = null,
    val posts: List<PostUi> = emptyList(),
    val loading: Boolean = false,
    val error: String? = null,
    val meId: Int? = null
) {
    val isMe: Boolean get() = profile != null && profile.id == meId
}

class UserProfileViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = UserRepository(ApiClient.api, TokenStore(app))

    private val _state = MutableStateFlow(UserProfileState())
    val state: StateFlow<UserProfileState> = _state.asStateFlow()

    fun load(userId: Int) {
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            repo.me().onSuccess { me -> _state.update { it.copy(meId = me.id) } }
            repo.profile(userId).fold(
                onSuccess = { p -> _state.update { it.copy(profile = p) } },
                onFailure = { e -> _state.update { it.copy(error = e.message) } }
            )
            repo.posts(userId).onSuccess { list ->
                _state.update { it.copy(posts = list.map { p -> p.toPostUi() }) }
            }
            _state.update { it.copy(loading = false) }
        }
    }

    fun toggleLike(postId: Int) {
        viewModelScope.launch {
            repo.toggleLike(postId).onSuccess { p ->
                val ui = p.toPostUi()
                _state.update { s -> s.copy(posts = s.posts.map { if (it.id == postId) ui else it }) }
            }
        }
    }
}
// ===== AKHIR FILE =====