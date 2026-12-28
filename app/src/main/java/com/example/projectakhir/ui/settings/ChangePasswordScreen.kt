/*
 * File    : ChangePasswordScreen.kt
 * Package : com.example.projectakhir.ui.settings
 * Fungsi  : Halaman Ganti Password (REQ-PROF-1 dan 3).
 * Isi     : Kolom password lama, password baru, konfirmasi, tombol lihat
 *           password, pesan error, dan tombol Simpan.
 */
package com.example.projectakhir.ui.settings

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.projectakhir.ui.components.InfoToast
import com.example.projectakhir.util.Validators

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChangePasswordScreen(onBack: () -> Unit, vm: SettingsViewModel = viewModel()) {
    val state by vm.password.collectAsStateWithLifecycle()
    var old by remember { mutableStateOf("") }
    var new by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }

    // Berhasil: tampilkan pesan lalu kembali ke Pengaturan
    InfoToast(if (state.saved) "Password berhasil diganti" else null) { onBack() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Ganti Password") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        }
    ) { pad ->
        Column(
            Modifier.padding(pad).padding(16.dp).fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            PasswordField("Password lama", old, null) { old = it; vm.clearError() }
            PasswordField(
                "Password baru (huruf dan angka, min. 6)", new,
                if (new.isEmpty()) null else Validators.passwordError(new)
            ) { new = it; vm.clearError() }
            PasswordField(
                "Konfirmasi password baru", confirm,
                if (confirm.isNotEmpty() && confirm != new) "Konfirmasi password tidak sama" else null
            ) { confirm = it; vm.clearError() }

            state.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }

            Button(
                onClick = { vm.changePassword(old, new, confirm) },
                enabled = !state.saving,
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                if (state.saving) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                else Text("Simpan")
            }
        }
    }
}

// Kolom password dengan ikon mata untuk melihat isinya
@Composable
private fun PasswordField(label: String, value: String, error: String?, onChange: (String) -> Unit) {
    var visible by remember { mutableStateOf(false) }
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        isError = error != null,
        supportingText = { error?.let { Text(it) } },
        singleLine = true,
        visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
        trailingIcon = {
            IconButton(onClick = { visible = !visible }) {
                Icon(
                    if (visible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                    contentDescription = if (visible) "Sembunyikan" else "Lihat"
                )
            }
        },
        modifier = Modifier.fillMaxWidth()
    )
}
// ===== AKHIR FILE =====