/*
 * File    : SettingsViewModel.kt
 * Package : com.example.projectakhir.ui.settings
 * Fungsi  : State halaman Pengaturan dan Ganti Password.
 * Isi     : notifEnabled, setNotif() -> izinkan notifikasi atau tidak
 *           changePassword()         -> validasi lalu kirim ke server
 *                                       (wajib password lama, REQ-PROF-3)
 */
package com.example.projectakhir.ui.settings

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.projectakhir.data.local.TokenStore
import com.example.projectakhir.data.remote.ApiClient
import com.example.projectakhir.data.repository.UserRepository
import com.example.projectakhir.util.Validators
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class PasswordUiState(
    val saving: Boolean = false,
    val error: String? = null,
    val saved: Boolean = false
)

class SettingsViewModel(app: Application) : AndroidViewModel(app) {

    private val store = TokenStore(app)
    private val repo = UserRepository(ApiClient.api, store)

    val notifEnabled: StateFlow<Boolean> =
        store.notifEnabled.stateIn(viewModelScope, SharingStarted.Eagerly, true)

    private val _password = MutableStateFlow(PasswordUiState())
    val password: StateFlow<PasswordUiState> = _password.asStateFlow()

    fun setNotif(enabled: Boolean) {
        viewModelScope.launch { store.saveNotif(enabled) }
    }

    fun changePassword(old: String, new: String, confirm: String) {
        val err = when {
            old.isEmpty() -> "Password lama wajib diisi"
            Validators.passwordError(new) != null -> Validators.passwordError(new)
            new == old -> "Password baru harus berbeda dari password lama"
            new != confirm -> "Konfirmasi password tidak sama"
            else -> null
        }
        if (err != null) {
            _password.value = PasswordUiState(error = err)
            return
        }
        viewModelScope.launch {
            _password.value = PasswordUiState(saving = true)
            _password.value = repo.changePassword(old, new).fold(
                onSuccess = { PasswordUiState(saved = true) },
                onFailure = { PasswordUiState(error = it.message) }
            )
        }
    }

    fun clearError() {
        _password.value = PasswordUiState()
    }
}
// ===== AKHIR FILE =====