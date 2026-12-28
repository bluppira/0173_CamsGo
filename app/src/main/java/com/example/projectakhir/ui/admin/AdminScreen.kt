/*
 * File    : AdminScreen.kt
 * Package : com.example.projectakhir.ui.admin
 * Fungsi  : Panel Admin, hanya tampil untuk peran ADMIN (REQ-ROLE-2 dan 3).
 * Isi     : Tab Pengguna -> cari, filter peran, sakelar aktif/nonaktif
 *           Tab Channel  -> cari, tambah, ubah, hapus, dan atur anggota
 */
package com.example.projectakhir.ui.admin

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.projectakhir.data.remote.AdminUserDto
import com.example.projectakhir.data.remote.ChannelDto
import com.example.projectakhir.ui.components.InfoToast
import com.example.projectakhir.ui.home.InitialAvatar
import com.example.projectakhir.ui.home.RoleBadge
import com.example.projectakhir.ui.home.roleLabel
import kotlinx.coroutines.delay

// Pilihan filter peran: label dan nilai di database
private val roleFilters = listOf("Semua" to null, "Mahasiswa" to "MAHASISWA", "Dosen" to "DOSEN", "Admin" to "ADMIN")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminScreen(
    onBack: () -> Unit,
    onOpenMembers: (Int) -> Unit,
    vm: AdminViewModel = viewModel()
) {
    val state by vm.state.collectAsStateWithLifecycle()
    var tab by rememberSaveable { mutableIntStateOf(0) }          // 0 = Pengguna, 1 = Channel
    var query by rememberSaveable { mutableStateOf("") }
    var role by rememberSaveable { mutableStateOf<String?>(null) }
    var reload by remember { mutableIntStateOf(0) }               // muat ulang setelah simpan
    var formOpen by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<ChannelDto?>(null) }
    var toDelete by remember { mutableStateOf<ChannelDto?>(null) }
    var toDeactivate by remember { mutableStateOf<AdminUserDto?>(null) }

    LaunchedEffect(tab, query, role, reload) {
        if (query.isNotBlank()) delay(400)
        if (tab == 0) vm.loadUsers(query, role) else vm.loadChannels(query)
    }
    InfoToast(state.info) { vm.clearInfo() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Panel Admin") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        },
        floatingActionButton = {
            if (tab == 1) ExtendedFloatingActionButton(
                onClick = { editing = null; vm.clearFormError(); formOpen = true },
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text("Tambah Channel") }
            )
        }
    ) { pad ->
        Column(Modifier.padding(pad).fillMaxSize()) {
            TabRow(selectedTabIndex = tab) {
                Tab(selected = tab == 0, onClick = { tab = 0; query = "" }, text = { Text("Pengguna") })
                Tab(selected = tab == 1, onClick = { tab = 1; query = "" }, text = { Text("Channel") })
            }
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text(if (tab == 0) "Cari nama atau email" else "Cari kode atau mata kuliah") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(28.dp),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp)
            )
            if (tab == 0) {
                Row(
                    Modifier.padding(horizontal = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    roleFilters.forEach { (label, value) ->
                        FilterChip(selected = role == value, onClick = { role = value }, label = { Text(label) })
                    }
                }
            }
            state.error?.let {
                Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(16.dp))
            }
            if (state.loading) LinearProgressIndicator(Modifier.fillMaxWidth())

            LazyColumn(
                contentPadding = PaddingValues(start = 12.dp, top = 8.dp, end = 12.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                if (tab == 0) {
                    items(state.users, key = { it.id }) { u ->
                        UserCard(u, isMe = u.id == state.me?.id) { active ->
                            if (active) vm.setActive(u, true) else toDeactivate = u
                        }
                    }
                } else {
                    items(state.channels, key = { it.id }) { ch ->
                        ChannelCard(
                            ch,
                            onMembers = { onOpenMembers(ch.id) },
                            onEdit = { editing = ch; vm.clearFormError(); formOpen = true },
                            onDelete = { toDelete = ch }
                        )
                    }
                }
            }
        }
    }

    // ----- Form tambah / ubah channel -----
    if (formOpen) {
        ChannelForm(
            old = editing,
            error = state.formError,
            onSave = { code, name, description ->
                vm.saveChannel(editing?.id, code, name, description) { formOpen = false; reload++ }
            },
            onDismiss = { formOpen = false }
        )
    }

    // ----- Konfirmasi nonaktifkan pengguna -----
    toDeactivate?.let { u ->
        ConfirmDialog(
            title = "Nonaktifkan ${u.nama}?",
            text = "Pengguna akan keluar otomatis dan tidak bisa login sampai diaktifkan lagi.",
            action = "Nonaktifkan",
            onConfirm = { vm.setActive(u, false); toDeactivate = null },
            onDismiss = { toDeactivate = null }
        )
    }

    // ----- Konfirmasi hapus channel -----
    toDelete?.let { ch ->
        ConfirmDialog(
            title = "Hapus channel ${ch.courseCode}?",
            text = "Semua pesan dan anggota di channel ini ikut terhapus permanen.",
            action = "Hapus",
            onConfirm = { vm.deleteChannel(ch.id); toDelete = null },
            onDismiss = { toDelete = null }
        )
    }
}

// ===== Kartu satu pengguna dengan sakelar aktif =====
@Composable
private fun UserCard(u: AdminUserDto, isMe: Boolean, onActive: (Boolean) -> Unit) {
    Card(Modifier.fillMaxWidth()) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            InitialAvatar(u.nama, size = 40, photoUrl = u.photoUrl)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        u.nama,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Spacer(Modifier.width(6.dp))
                    RoleBadge(roleLabel(u.role))
                }
                Text(u.email, style = MaterialTheme.typography.bodySmall)
                Text(
                    if (u.isActive) "Aktif" else "Nonaktif",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (u.isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                )
            }
            Switch(checked = u.isActive, onCheckedChange = onActive, enabled = !isMe)
        }
    }
}

// ===== Kartu satu channel =====
@Composable
private fun ChannelCard(ch: ChannelDto, onMembers: () -> Unit, onEdit: () -> Unit, onDelete: () -> Unit) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(start = 16.dp, top = 12.dp, end = 8.dp)) {
            Text(ch.name, fontWeight = FontWeight.SemiBold)
            Text(
                "${ch.courseCode} • ${ch.memberCount} anggota",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary
            )
            ch.description?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
            Row {
                TextButton(onClick = onMembers) { Text("Anggota") }
                TextButton(onClick = onEdit) { Text("Ubah") }
                TextButton(onClick = onDelete) { Text("Hapus", color = MaterialTheme.colorScheme.error) }
            }
        }
    }
}

// ===== Dialog form channel =====
@Composable
private fun ChannelForm(
    old: ChannelDto?,
    error: String?,
    onSave: (String, String, String) -> Unit,
    onDismiss: () -> Unit
) {
    var code by remember { mutableStateOf(old?.courseCode.orEmpty()) }
    var name by remember { mutableStateOf(old?.name.orEmpty()) }
    var description by remember { mutableStateOf(old?.description.orEmpty()) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (old == null) "Tambah Channel" else "Ubah Channel") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = code,
                    onValueChange = { if (it.length <= 20) code = it.uppercase() },
                    label = { Text("Kode mata kuliah *") },
                    placeholder = { Text("PAM-C") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = name,
                    onValueChange = { if (it.length <= 100) name = it },
                    label = { Text("Nama mata kuliah *") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { if (it.length <= 255) description = it },
                    label = { Text("Deskripsi (opsional)") },
                    maxLines = 3
                )
                error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            }
        },
        confirmButton = { TextButton(onClick = { onSave(code, name, description) }) { Text("Simpan") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}

// ===== Dialog konfirmasi (dipakai juga di halaman Anggota) =====
@Composable
fun ConfirmDialog(title: String, text: String, action: String, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { Text(text) },
        confirmButton = {
            TextButton(onClick = onConfirm) { Text(action, color = MaterialTheme.colorScheme.error) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}
// ===== AKHIR FILE =====