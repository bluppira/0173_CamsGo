/*
 * File    : SettingsScreen.kt
 * Package : com.example.projectakhir.ui.settings
 * Fungsi  : Tampilan menu Pengaturan (dibuka dari titik tiga kiri atas).
 * Isi     : Menu Ganti password (menyusul) dan tombol Keluar dengan
 *           dialog konfirmasi Ya/Batal sesuai SRS.
 */
package com.example.projectakhir.ui.settings

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.projectakhir.ui.auth.AuthViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    onLogout: () -> Unit,
    vm: AuthViewModel = viewModel()
) {
    var showDialog by remember { mutableStateOf(false) } // status dialog konfirmasi

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Pengaturan") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(Modifier.fillMaxSize().padding(innerPadding)) {

            // Ganti password (dibuat bersama fitur Profil)
            ListItem(
                headlineContent = { Text("Ganti password") },
                supportingContent = { Text("Memerlukan password lama") }
            )
            HorizontalDivider()

            Spacer(Modifier.height(24.dp))

            // Tombol Keluar: membuka dialog konfirmasi dulu
            Button(
                onClick = { showDialog = true },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
            ) { Text("Keluar") }
        }
    }

    // Dialog konfirmasi logout: Ya -> logout, Batal -> tetap di halaman
    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Keluar dari CamsGo?") },
            text = { Text("Kamu perlu masuk lagi dengan email kampus untuk memakai aplikasi.") },
            confirmButton = {
                TextButton(onClick = {
                    showDialog = false
                    vm.logout(onLogout)
                }) { Text("Ya") }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) { Text("Batal") }
            }
        )
    }
}