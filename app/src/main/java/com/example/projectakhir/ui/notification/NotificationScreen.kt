/*
 * File    : NotificationScreen.kt
 * Package : com.example.projectakhir.ui.notification
 * Fungsi  : Halaman daftar notifikasi (CRUDS Notifikasi, REQ-NOTIF-1 s.d. 4).
 * Isi     : Bilah atas: ikon cari (kolom cari muncul di bilah atas),
 *           ikon filter tipe (Semua/Komentar/Pengumuman/Pesan), dan ikon
 *           tandai semua dibaca. Daftar notifikasi (belum dibaca diberi latar
 *           dan titik), menu ⋯ (Tandai dibaca / Hapus).
 *           Ketuk notifikasi -> ditandai terbaca dan membuka post atau channel.
 *           Jika notifikasi dimatikan di Pengaturan, daftar tidak ditampilkan.
 */
package com.example.projectakhir.ui.notification

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.projectakhir.ui.settings.SettingsViewModel
import kotlinx.coroutines.delay

private fun iconFor(type: String): ImageVector = when (type) {
    "COMMENT" -> Icons.Outlined.ChatBubbleOutline
    "ANNOUNCEMENT" -> Icons.Filled.Campaign
    "MESSAGE" -> Icons.Filled.Email
    else -> Icons.Filled.Notifications
}

private fun labelFor(type: String): String = when (type) {
    "COMMENT" -> "Komentar"
    "ANNOUNCEMENT" -> "Pengumuman"
    "MESSAGE" -> "Pesan"
    else -> "Info"
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationScreen(
    onBack: () -> Unit,
    onOpenPost: (Int) -> Unit = {},
    onOpenChannel: (Int) -> Unit = {},
    vm: NotificationViewModel = viewModel(),
    settingsVm: SettingsViewModel = viewModel()
) {
    val enabled by settingsVm.notifEnabled.collectAsStateWithLifecycle()
    val state by vm.state.collectAsStateWithLifecycle()
    var query by rememberSaveable { mutableStateOf("") }
    var searching by rememberSaveable { mutableStateOf(false) }
    var filterMenu by remember { mutableStateOf(false) }

    // Muat daftar; saat mencari, tunggu 0,4 detik setelah berhenti mengetik
    LaunchedEffect(query) {
        if (query.isNotBlank()) delay(400)
        vm.load(query.trim().ifBlank { null })
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    if (searching) {
                        TextField(
                            value = query,
                            onValueChange = { query = it },
                            placeholder = { Text("Cari notifikasi...") },
                            singleLine = true,
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = MaterialTheme.colorScheme.surface,
                                unfocusedContainerColor = MaterialTheme.colorScheme.surface
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    } else {
                        Text(
                            if (state.filter == NotifFilter.SEMUA) "Notifikasi"
                            else "Notifikasi • ${state.filter.label}"
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                },
                actions = {
                    // Cari (REQ-NOTIF-4: kata kunci)
                    IconButton(onClick = {
                        if (searching) query = ""
                        searching = !searching
                    }) {
                        Icon(
                            if (searching) Icons.Filled.Close else Icons.Filled.Search,
                            contentDescription = if (searching) "Tutup cari" else "Cari notifikasi"
                        )
                    }
                    // Filter tipe (REQ-NOTIF-4: tipe)
                    Box {
                        IconButton(onClick = { filterMenu = true }) {
                            BadgedBox(badge = { if (state.filter != NotifFilter.SEMUA) Badge() }) {
                                Icon(Icons.Filled.FilterList, contentDescription = "Filter tipe")
                            }
                        }
                        DropdownMenu(expanded = filterMenu, onDismissRequest = { filterMenu = false }) {
                            NotifFilter.entries.forEach { f ->
                                DropdownMenuItem(
                                    text = { Text(f.label) },
                                    trailingIcon = {
                                        if (state.filter == f) Icon(Icons.Filled.Check, contentDescription = null)
                                    },
                                    onClick = {
                                        filterMenu = false
                                        vm.setFilter(f)
                                    }
                                )
                            }
                        }
                    }
                    // Tandai semua dibaca (REQ-NOTIF-2)
                    if (state.unread > 0 && !searching) {
                        IconButton(onClick = { vm.markAllRead() }) {
                            Icon(Icons.Filled.DoneAll, contentDescription = "Tandai semua dibaca")
                        }
                    }
                }
            )
        }
    ) { pad ->
        Box(Modifier.padding(pad).fillMaxSize()) {
            when {
                !enabled -> Text(
                    "Notifikasi dimatikan. Aktifkan lagi di Profile, titik tiga, Pengaturan.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.align(Alignment.Center).padding(32.dp)
                )

                state.loading && state.items.isEmpty() ->
                    CircularProgressIndicator(Modifier.align(Alignment.Center))

                state.error != null && state.items.isEmpty() ->
                    Column(
                        Modifier.align(Alignment.Center).padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(state.error ?: "", color = MaterialTheme.colorScheme.error)
                        TextButton(onClick = { vm.load() }) { Text("Coba lagi") }
                    }

                state.items.isEmpty() ->
                    Text(
                        if (query.isBlank() && state.filter == NotifFilter.SEMUA) "Belum ada notifikasi"
                        else "Notifikasi tidak ditemukan",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.align(Alignment.Center)
                    )

                else -> LazyColumn(Modifier.fillMaxSize()) {
                    items(state.items, key = { it.id }) { n ->
                        NotifItem(
                            n = n,
                            onClick = {
                                vm.open(n) { item ->
                                    if (item.postId != null) onOpenPost(item.postId)
                                    else if (item.channelId != null) onOpenChannel(item.channelId)
                                }
                            },
                            onMarkRead = { vm.markRead(n.id) },
                            onDelete = { vm.delete(n.id) }
                        )
                    }
                }
            }
        }
    }
}

// ===== Satu baris notifikasi =====
@Composable
private fun NotifItem(
    n: NotifUi,
    onClick: () -> Unit,
    onMarkRead: () -> Unit,
    onDelete: () -> Unit
) {
    var menuOpen by remember { mutableStateOf(false) }

    Row(
        Modifier
            .fillMaxWidth()
            .background(
                if (!n.isRead) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                else Color.Transparent
            )
            .clickable { onClick() }
            .padding(start = 16.dp, end = 4.dp, top = 12.dp, bottom = 12.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            Modifier.size(40.dp).clip(CircleShape).background(MaterialTheme.colorScheme.secondaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                iconFor(n.type),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                n.content,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (!n.isRead) FontWeight.SemiBold else FontWeight.Normal
            )
            Spacer(Modifier.height(2.dp))
            Text(
                "${if (n.content.startsWith("Laporan:")) "Laporan" else labelFor(n.type)} • ${n.time}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        if (!n.isRead) {
            Box(
                Modifier.padding(top = 14.dp, start = 4.dp).size(8.dp).clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary)
            )
        }
        Box {
            IconButton(onClick = { menuOpen = true }) {
                Icon(Icons.Filled.MoreHoriz, contentDescription = "Menu notifikasi")
            }
            DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                if (!n.isRead) DropdownMenuItem(
                    text = { Text("Tandai dibaca") },
                    onClick = { menuOpen = false; onMarkRead() }
                )
                DropdownMenuItem(
                    text = { Text("Hapus", color = MaterialTheme.colorScheme.error) },
                    onClick = { menuOpen = false; onDelete() }
                )
            }
        }
    }
    HorizontalDivider()
}
// ===== AKHIR FILE =====