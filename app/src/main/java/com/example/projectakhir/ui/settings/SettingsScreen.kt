/*
 * File    : SettingsScreen.kt
 * Package : com.example.projectakhir.ui.settings
 * Fungsi  : Halaman Pengaturan (dibuka dari titik tiga di Profile).
 * Isi     : Sakelar izinkan notifikasi, menu Ganti password, dan tombol
 *           Logout dengan dialog konfirmasi Yes/Cancel sesuai SRS.
 */
package com.example.projectakhir.ui.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.projectakhir.ui.auth.AuthViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    onChangePassword: () -> Unit,
    onLogout: () -> Unit,
    vm: SettingsViewModel = viewModel(),
    authVm: AuthViewModel = viewModel()
) {
    val notifEnabled by vm.notifEnabled.collectAsStateWithLifecycle()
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

            // Izinkan notifikasi atau tidak
            ListItem(
                headlineContent = { Text("Izinkan notifikasi") },
                supportingContent = { Text("Komentar, pengumuman dosen, dan pesan baru") },
                leadingContent = { Icon(Icons.Filled.Notifications, contentDescription = null) },
                trailingContent = { Switch(checked = notifEnabled, onCheckedChange = { vm.setNotif(it) }) }
            )
            HorizontalDivider()

            // Ganti password
            ListItem(
                headlineContent = { Text("Ganti password") },
                supportingContent = { Text("Memerlukan password lama") },
                leadingContent = { Icon(Icons.Filled.Lock, contentDescription = null) },
                modifier = Modifier.clickable { onChangePassword() }
            )
            HorizontalDivider()

            Spacer(Modifier.height(24.dp))

            // Logout: membuka dialog konfirmasi dulu
            Button(
                onClick = { showDialog = true },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
            ) { Text("Logout") }
        }
    }

    // Yes -> logout, Cancel -> tetap di halaman ini
    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Logout dari CamsGo?") },
            text = { Text("Kamu perlu login lagi dengan email kampus untuk memakai aplikasi.") },
            confirmButton = {
                TextButton(onClick = {
                    showDialog = false
                    authVm.logout(onLogout)
                }) { Text("Yes") }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) { Text("Cancel") }
            }
        )
    }
}
// ===== AKHIR FILE =====