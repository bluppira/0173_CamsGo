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

// Satu layar dengan dua tab: Masuk (sudah punya akun) dan Aktivasi Akun (login pertama)
@Composable
fun LoginScreen(
    onLoginSuccess: () -> Unit,
    vm: AuthViewModel = viewModel()
) {
    val state by vm.state.collectAsStateWithLifecycle()
    var tab by remember { mutableIntStateOf(0) } // 0 = Masuk, 1 = Aktivasi
    var nama by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    // Setelah berhasil, pindah ke layar utama
    LaunchedEffect(state.success) {
        if (state.success) onLoginSuccess()
    }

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

        // Pilihan tab
        TabRow(selectedTabIndex = tab) {
            Tab(selected = tab == 0, onClick = { tab = 0; vm.clearError() }, text = { Text("Masuk") })
            Tab(selected = tab == 1, onClick = { tab = 1; vm.clearError() }, text = { Text("Aktivasi Akun") })
        }
        Spacer(Modifier.height(16.dp))

        // Kolom nama hanya untuk aktivasi
        if (tab == 1) {
            OutlinedTextField(
                value = nama, onValueChange = { nama = it },
                label = { Text("Nama lengkap") }, singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(12.dp))
        }

        OutlinedTextField(
            value = email, onValueChange = { email = it },
            label = { Text("Email kampus") }, singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = password, onValueChange = { password = it },
            label = { Text(if (tab == 1) "Buat password (min. 6 karakter)" else "Password") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth()
        )

        // Pesan error dari validasi atau server
        state.error?.let {
            Spacer(Modifier.height(8.dp))
            Text(it, color = MaterialTheme.colorScheme.error)
        }

        Spacer(Modifier.height(16.dp))
        Button(
            onClick = {
                if (tab == 0) vm.login(email, password) else vm.activate(nama, email, password)
            },
            enabled = !state.loading,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (state.loading) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
            else Text(if (tab == 0) "Masuk" else "Aktifkan Akun")
        }
    }
}