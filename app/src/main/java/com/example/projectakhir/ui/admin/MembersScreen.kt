/*
 * File    : MembersScreen.kt
 * Package : com.example.projectakhir.ui.admin
 * Fungsi  : Daftar anggota satu channel. Semua anggota bisa melihat;
 *           hanya admin yang bisa menambah dan mengeluarkan anggota.
 * Isi     : Kolom email + tombol Tambah (admin), daftar anggota dengan
 *           tanda "Dosen pengampu", dan tombol keluarkan (admin).
 */
package com.example.projectakhir.ui.admin

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.projectakhir.data.remote.MemberDto
import com.example.projectakhir.ui.components.InfoToast
import com.example.projectakhir.ui.home.InitialAvatar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MembersScreen(channelId: Int, onBack: () -> Unit, vm: AdminViewModel = viewModel()) {
    val state by vm.state.collectAsStateWithLifecycle()
    var email by remember { mutableStateOf("") }
    var toRemove by remember { mutableStateOf<MemberDto?>(null) }

    LaunchedEffect(channelId) { vm.loadMembers(channelId) }
    InfoToast(state.info) { vm.clearInfo() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Anggota ${state.channel?.courseCode.orEmpty()}") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        }
    ) { pad ->
        LazyColumn(Modifier.padding(pad).fillMaxSize(), contentPadding = PaddingValues(bottom = 24.dp)) {

            // ----- Tambah anggota (admin) -----
            if (state.isAdmin) item {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it.trim(); vm.clearFormError() },
                        label = { Text("Email kampus anggota") },
                        isError = state.formError != null,
                        supportingText = {
                            Text(state.formError ?: "Dosen otomatis menjadi dosen pengampu")
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(8.dp))
                    Button(onClick = { vm.addMember(channelId, email) { email = "" } }) { Text("Tambah") }
                }
            }

            state.error?.let { msg ->
                item { Text(msg, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(16.dp)) }
            }
            if (!state.loading && state.error == null && state.members.isEmpty()) item {
                Text("Belum ada anggota.", modifier = Modifier.padding(16.dp))
            }

            // ----- Daftar anggota -----
            items(state.members, key = { it.userId }) { m ->
                ListItem(
                    headlineContent = { Text(m.nama) },
                    supportingContent = {
                        Text(if (m.memberRole == "LECTURER") "Dosen pengampu • ${m.email}" else m.email)
                    },
                    leadingContent = { InitialAvatar(m.nama, size = 40, photoUrl = m.photoUrl) },
                    trailingContent = {
                        if (state.isAdmin) IconButton(onClick = { toRemove = m }) {
                            Icon(Icons.Filled.Close, contentDescription = "Keluarkan anggota")
                        }
                    }
                )
                HorizontalDivider()
            }
        }
    }

    toRemove?.let { m ->
        ConfirmDialog(
            title = "Keluarkan ${m.nama}?",
            text = "Anggota tidak bisa lagi membuka channel ini.",
            action = "Keluarkan",
            onConfirm = { vm.removeMember(channelId, m.userId); toRemove = null },
            onDismiss = { toRemove = null }
        )
    }
}
// ===== AKHIR FILE =====