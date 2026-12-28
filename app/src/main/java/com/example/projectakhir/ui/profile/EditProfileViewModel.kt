/*
 * File    : EditProfileViewModel.kt
 * Package : com.example.projectakhir.ui.profile
 * Fungsi  : State halaman Edit Profil (REQ-PROF-1).
 * Isi     : load() -> ambil data diri
 *           save() -> validasi lalu simpan nama panggilan, bio, dan foto
 *                     (foto juga disimpan sebagai file lokal, PhotoStore)
 *           nicknameError() -> aturan nama panggilan: 3–30 karakter,
 *           huruf kecil/angka, boleh dipisah titik
 */
package com.example.projectakhir.ui.profile

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.projectakhir.data.local.TokenStore
import com.example.projectakhir.data.remote.ApiClient
import com.example.projectakhir.data.remote.MeDto
import com.example.projectakhir.data.repository.UserRepository
import com.example.projectakhir.util.PhotoStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

const val MAX_BIO = 160
private val NICKNAME = Regex("^[a-z0-9]+(\\.[a-z0-9]+)*$")

fun nicknameError(n: String): String? {
    val v = n.trim().lowercase()
    return when {
        v.isEmpty() -> "Nama panggilan wajib diisi"
        v.length < 3 -> "Nama panggilan minimal 3 karakter"
        v.length > 30 -> "Nama panggilan maksimal 30 karakter"
        !NICKNAME.matches(v) -> "Hanya huruf kecil, angka, dan titik (tidak di awal/akhir)"
        else -> null
    }
}

data class EditProfileState(
    val me: MeDto? = null,
    val saving: Boolean = false,
    val error: String? = null,
    val saved: Boolean = false
)

class EditProfileViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = UserRepository(ApiClient.api, TokenStore(app))

    private val _state = MutableStateFlow(EditProfileState())
    val state: StateFlow<EditProfileState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            repo.me().fold(
                onSuccess = { me -> _state.update { it.copy(me = me) } },
                onFailure = { e -> _state.update { it.copy(error = e.message) } }
            )
        }
    }

    // photo = foto baru (JPEG) yang dipilih, null jika foto tidak diganti
    fun save(nickname: String, bio: String, photo: ByteArray?) {
        val err = nicknameError(nickname)
            ?: if (bio.trim().length > MAX_BIO) "Bio maksimal $MAX_BIO karakter" else null
        if (err != null) {
            _state.update { it.copy(error = err) }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(saving = true, error = null) }
            var result = repo.updateMe(nickname.trim().lowercase(), bio.trim().ifBlank { null })
            if (result.isSuccess && photo != null) {
                result = repo.uploadPhoto(photo).onSuccess { me ->
                    me.photoUrl?.let { PhotoStore.save(getApplication(), it, photo) }
                }
            }
            result.fold(
                onSuccess = { me -> _state.update { it.copy(saving = false, saved = true, me = me) } },
                onFailure = { e -> _state.update { it.copy(saving = false, error = e.message) } }
            )
        }
    }

    fun clearError() {
        _state.update { it.copy(error = null) }
    }
}
// ===== AKHIR FILE =====