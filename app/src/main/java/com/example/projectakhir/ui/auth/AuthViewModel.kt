/*
 * File    : AuthViewModel.kt
 * Package : com.example.projectakhir.ui.auth
 * Fungsi  : Menyimpan dan mengelola state layar login/aktivasi (MVVM),
 *           terpisah dari tampilan.
 * Isi     : AuthUiState (loading, error, success);
 *           login(), activate() -> validasi dengan Validators lalu memanggil
 *           AuthRepository; clearError(); logout().
 */
package com.example.projectakhir.ui.auth

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.projectakhir.data.local.TokenStore
import com.example.projectakhir.data.remote.ApiClient
import com.example.projectakhir.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// Keadaan layar auth: sedang memuat, pesan error, dan berhasil
data class AuthUiState(
    val loading: Boolean = false,
    val error: String? = null,
    val success: Boolean = false
)

class AuthViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = AuthRepository(ApiClient.api, TokenStore(app))

    private val _state = MutableStateFlow(AuthUiState())
    val state: StateFlow<AuthUiState> = _state.asStateFlow()

    private val domain = "@mail.umy.ac.id"

    // Menjalankan permintaan ke server lalu memperbarui state
    private fun run(block: suspend () -> Result<String>) {
        viewModelScope.launch {
            _state.value = AuthUiState(loading = true)
            val result = block()
            _state.value = result.fold(
                onSuccess = { AuthUiState(success = true) },
                onFailure = { AuthUiState(error = it.message) }
            )
        }
    }

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _state.value = AuthUiState(error = "Email dan password wajib diisi")
            return
        }
        run { repo.login(email.trim(), password) }
    }

    // Aktivasi akun saat login pertama, dengan validasi sebelum dikirim
    fun activate(nama: String, email: String, password: String) {
        when {
            nama.isBlank() || email.isBlank() || password.isBlank() ->
                _state.value = AuthUiState(error = "Isi semua kolom")
            !email.trim().lowercase().endsWith(domain) ->
                _state.value = AuthUiState(error = "Gunakan email kampus ($domain)")
            password.length < 6 ->
                _state.value = AuthUiState(error = "Password minimal 6 karakter")
            else -> run { repo.activate(nama.trim(), email.trim(), password) }
        }
    }

    // Menghapus pesan error (dipakai saat pindah tab)
    fun clearError() {
        _state.value = AuthUiState()
    }

    fun logout(onDone: () -> Unit) {
        viewModelScope.launch {
            repo.logout()
            onDone()
        }
    }
}