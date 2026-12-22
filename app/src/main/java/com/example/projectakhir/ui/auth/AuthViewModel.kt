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
import com.example.projectakhir.util.Validators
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

    // Login: email harus format kampus, password tidak boleh kosong
    fun login(email: String, password: String) {
        val err = Validators.emailError(email)
            ?: if (password.isBlank()) "Password wajib diisi" else null
        if (err != null) { _state.value = AuthUiState(error = err); return }
        run { repo.login(email.trim().lowercase(), password) }
    }

    // Aktivasi akun: validasi email, password, dan konfirmasi sebelum dikirim
    fun activate(email: String, password: String, confirm: String) {
        val err = Validators.emailError(email)
            ?: Validators.passwordError(password)
            ?: if (password != confirm) "Konfirmasi password tidak sama" else null
        if (err != null) { _state.value = AuthUiState(error = err); return }
        run { repo.activate(email.trim().lowercase(), password) }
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