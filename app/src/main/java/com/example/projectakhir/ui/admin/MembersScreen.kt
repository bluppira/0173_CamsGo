/*
 * File    : MembersScreen.kt
 * Package : com.example.projectakhir.ui.admin
 * Fungsi  : Daftar anggota satu channel. Semua anggota bisa melihat;
 *           hanya admin yang bisa menambah dan mengeluarkan anggota.
 * Isi     : Kolom cari pengguna (admin) -> saran nama muncul saat mengetik,
 *           tombol Tambah di tiap saran (langsung tersimpan), daftar anggota
 *           dengan tanda "Dosen pengampu", tombol keluarkan, dan tombol
 *           Selesai untuk kembali.
 */
package com.example.projectakhir.ui.admin

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.projectakhir.data.remote.MemberDto
import com.example.projectakhir.ui.components.InfoToast
import com.example.projectakhir.ui.home.InitialAvatar
import com.example.projectakhir.ui.home.roleLabel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MembersScreen(channelId: Int, onBack: () -> Unit, vm: AdminViewModel = viewModel()) {
    val state by vm.state.collectAsStateWithLifecycle()
    var query by remember { mutableStateOf("") }
    var toRemove by remember { mutableStateOf<MemberDto?>(null) }

    LaunchedEffect(channelId) { vm.loadMembers(channelId) }
    InfoToast(state.info) { vm.clearInfo() }

    // Saran: hanya akun aktif yang belum menjadi anggota
    val found = state.suggestions
        ?.filter { u -> u.isActive && state.members.none { it.userId == u.id } }
        ?.take(5)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Anggota ${state.channel?.courseCode.orEmpty()}") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                },
                actions = {
                    if (state.isAdmin) TextButton(onClick = onBack) { Text("Selesai") }
                }
            )
        }
    ) { pad ->
        LazyColumn(
            Modifier.padding(pad).fillMaxSize().imePadding(),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {

            // ----- Cari dan tambah anggota (admin) -----
            if (state.isAdmin) {
                item {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it; vm.searchUsers(it) },
                        label = { Text("Cari nama atau email") },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                        isError = state.formError != null,
                        supportingText = {
                            Text(state.formError ?: "Ketik minimal 2 huruf. Dosen otomatis menjadi dosen pengampu.")
                        },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().padding(16.dp)
                    )
                }
                if (found != null && found.isEmpty()) item {
                    Text(
                        if (state.suggestions.isNullOrEmpty())
                            "Pengguna tidak ditemukan. Akunnya harus sudah diaktivasi."
                        else "Pengguna yang cocok sudah menjadi anggota atau akunnya nonaktif.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }
                items(found.orEmpty(), key = { "u${it.id}" }) { u ->
                    ListItem(
                        headlineContent = { Text(u.nama) },
                        supportingContent = { Text("${roleLabel(u.role)} • ${u.email}") },
                        leadingContent = { InitialAvatar(u.nama, size = 40, photoUrl = u.photoUrl) },
                        trailingContent = {
                            Button(
                                onClick = { vm.addMember(channelId, u.email) { query = "" } },
                                enabled = !state.adding
                            ) { Text("Tambah") }
                        }
                    )
                }
                item { HorizontalDivider() }
            }

            state.error?.let { msg ->
                item { Text(msg, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(16.dp)) }
            }

            // ----- Daftar anggota -----
            item {
                Text(
                    "Anggota (${state.members.size})",
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(16.dp)
                )
            }
            if (!state.loading && state.error == null && state.members.isEmpty()) item {
                Text(
                    "Belum ada anggota.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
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