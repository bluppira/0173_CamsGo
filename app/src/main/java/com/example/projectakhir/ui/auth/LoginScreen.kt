/*
 * File    : LoginScreen.kt
 * Package : com.example.projectakhir.ui.auth
 * Fungsi  : Tampilan login dan aktivasi akun (login pertama).
 * Isi     : Dua tab (Masuk dan Aktivasi Akun), kolom email, password,
 *           konfirmasi password, pesan error langsung di bawah kolom,
 *           dan tombol aksi. State diambil dari AuthViewModel.
 */
package com.example.projectakhir.ui.auth

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.projectakhir.util.Validators

@Composable
fun LoginScreen(
    onLoginSuccess: () -> Unit,
    vm: AuthViewModel = viewModel()
) {
    val state by vm.state.collectAsStateWithLifecycle()
    var tab by remember { mutableIntStateOf(0) } // 0 = Masuk, 1 = Aktivasi
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }

    // Setelah berhasil, pindah ke layar utama
    LaunchedEffect(state.success) {
        if (state.success) onLoginSuccess()
    }

    // Pesan error langsung (hanya tampil jika kolom sudah diisi)
    val emailErr = if (email.isNotEmpty()) Validators.emailError(email) else null
    val passErr = if (tab == 1 && password.isNotEmpty()) Validators.passwordError(password) else null
    val confirmErr = if (tab == 1 && confirm.isNotEmpty() && confirm != password)
        "Konfirmasi password tidak sama" else null

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("CamsGo", style = MaterialTheme.typography.headlineLarge)
        Text(
            if (tab == 0) "Masuk dengan email kampus" else "Aktifkan akun dengan email kampus",
            style = MaterialTheme.typography.bodyMedium
        )
        Spacer(Modifier.height(16.dp))

        TabRow(selectedTabIndex = tab) {
            Tab(selected = tab == 0, onClick = { tab = 0; vm.clearError() }, text = { Text("Masuk") })
            Tab(selected = tab == 1, onClick = { tab = 1; vm.clearError() }, text = { Text("Aktivasi Akun") })
        }
        Spacer(Modifier.height(16.dp))

        // Email kampus
        OutlinedTextField(
            value = email,
            onValueChange = { email = it.trim() },
            label = { Text("Email kampus") },
            placeholder = { Text("nama.nim@mail.umy.ac.id") },
            isError = emailErr != null,
            supportingText = { emailErr?.let { Text(it) } },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            modifier = Modifier.fillMaxWidth()
        )

        // Password
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text(if (tab == 1) "Buat password (huruf dan angka, min. 6)" else "Password") },
            isError = passErr != null,
            supportingText = { passErr?.let { Text(it) } },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            modifier = Modifier.fillMaxWidth()
        )

        // Konfirmasi password + keterangan, hanya untuk aktivasi
        if (tab == 1) {
            OutlinedTextField(
                value = confirm,
                onValueChange = { confirm = it },
                label = { Text("Konfirmasi password") },
                isError = confirmErr != null,
                supportingText = { confirmErr?.let { Text(it) } },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                modifier = Modifier.fillMaxWidth()
            )
            Text(
                "Nama diambil otomatis dari email kampus dan tidak dapat diubah.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Error dari ViewModel atau server
        state.error?.let {
            Spacer(Modifier.height(8.dp))
            Text(it, color = MaterialTheme.colorScheme.error)
        }

        Spacer(Modifier.height(16.dp))
        Button(
            onClick = {
                if (tab == 0) vm.login(email, password) else vm.activate(email, password, confirm)
            },
            enabled = !state.loading,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (state.loading) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
            else Text(if (tab == 0) "Masuk" else "Aktivasi")
        }
    }
}