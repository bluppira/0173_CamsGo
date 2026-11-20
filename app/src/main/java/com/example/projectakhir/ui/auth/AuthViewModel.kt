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

data class AuthUiState(
    val loading: Boolean = false,
    val error: String? = null,
    val success: Boolean = false
)

class AuthViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = AuthRepository(ApiClient.api, TokenStore(app))

    private val _state = MutableStateFlow(AuthUiState())
    val state: StateFlow<AuthUiState> = _state.asStateFlow()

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

    fun register(nama: String, email: String, password: String) {
        if (nama.isBlank() || email.isBlank() || password.length < 6) {
            _state.value = AuthUiState(error = "Isi semua kolom, password minimal 6 karakter")
            return
        }
        run { repo.register(nama.trim(), email.trim(), password) }
    }

    fun verifyOtp(email: String, kode: String) {
        if (kode.length != 6) {
            _state.value = AuthUiState(error = "Kode OTP harus 6 digit")
            return
        }
        run { repo.verifyOtp(email, kode.trim()) }
    }

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _state.value = AuthUiState(error = "Email dan password wajib diisi")
            return
        }
        run { repo.login(email.trim(), password) }
    }

    fun logout(onDone: () -> Unit) {
        viewModelScope.launch {
            repo.logout()
            onDone()
        }
    }
}