/*
 * File    : ChatScreen.kt
 * Package : com.example.projectakhir.ui.message
 * Fungsi  : Chat grup satu channel mata kuliah.
 * Isi     : Bilah atas (nama channel, cari pesan, anggota), daftar pesan
 *           (nama pengirim dan waktu), kartu pengumuman dosen, pesan gagal
 *           dengan "Kirim ulang", dan kolom tulis pesan.
 *           Ketuk pesan -> menu Ubah / Hapus / Laporkan.
 *           Tombol pengumuman hanya tampil untuk dosen pengampu.
 */
package com.example.projectakhir.ui.message

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.projectakhir.data.remote.MessageDto
import com.example.projectakhir.ui.components.InfoToast
import com.example.projectakhir.ui.components.ReportDialog
import com.example.projectakhir.ui.home.InitialAvatar
import com.example.projectakhir.ui.home.RoleBadge
import com.example.projectakhir.ui.home.roleLabel
import com.example.projectakhir.util.TimeFormat
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    channelId: Int,
    onBack: () -> Unit,
    onOpenMembers: () -> Unit,
    vm: ChatViewModel = viewModel()
) {
    val state by vm.state.collectAsStateWithLifecycle()
    var input by remember { mutableStateOf("") }
    var announcement by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<MessageDto?>(null) }
    var toDelete by remember { mutableStateOf<MessageDto?>(null) }
    var toReport by remember { mutableStateOf<MessageDto?>(null) }
    var searching by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }

    LaunchedEffect(channelId) { vm.open(channelId) }

    // Ambil pesan baru setiap 4 detik selama chat terbuka
    LaunchedEffect(channelId, query) {
        if (query.isNotBlank()) delay(400)
        while (true) {
            vm.refresh(query)
            delay(4_000)
        }
    }
    InfoToast(state.info) { vm.clearInfo() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    if (searching) TextField(
                        value = query,
                        onValueChange = { query = it },
                        placeholder = { Text("Cari pesan...") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    else Column {
                        Text(
                            state.channel?.name ?: "Channel",
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        state.channel?.let {
                            Text(
                                "${it.courseCode} • ${it.memberCount} anggota",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                },
                actions = {
                    IconButton(onClick = {
                        if (searching) query = ""
                        searching = !searching
                    }) {
                        Icon(
                            if (searching) Icons.Filled.Close else Icons.Filled.Search,
                            contentDescription = if (searching) "Tutup cari" else "Cari pesan"
                        )
                    }
                    IconButton(onClick = onOpenMembers) {
                        Icon(Icons.Filled.Group, contentDescription = "Anggota channel")
                    }
                }
            )
        }
    ) { pad ->
        Column(Modifier.padding(pad).fillMaxSize().imePadding()) {

            // ----- Daftar pesan (terbaru di bawah) -----
            Box(Modifier.weight(1f).fillMaxWidth()) {
                if (state.messages.isEmpty() && state.pending.isEmpty()) {
                    if (state.loading) CircularProgressIndicator(Modifier.align(Alignment.Center))
                    else Text(
                        state.error ?: if (query.isBlank()) "Belum ada pesan" else "Pesan tidak ditemukan",
                        color = if (state.error != null) MaterialTheme.colorScheme.error
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.align(Alignment.Center).padding(24.dp)
                    )
                }
                LazyColumn(
                    reverseLayout = true,
                    contentPadding = PaddingValues(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(state.pending.asReversed(), key = { "p${it.localId}" }) { p ->
                        PendingBubble(p, onRetry = { vm.retry(p) }, onCancel = { vm.cancelPending(p) })
                    }
                    items(state.messages.asReversed(), key = { it.id }) { m ->
                        val mine = m.senderId == state.me?.id
                        MessageBubble(
                            m = m,
                            mine = mine,
                            canDelete = mine || state.isAdmin,
                            onEdit = { editing = m; input = m.content; announcement = false },
                            onDelete = { toDelete = m },
                            onReport = { toReport = m }
                        )
                    }
                }
            }

            // Koneksi putus saat pesan lama masih tampil
            if (state.error != null && state.messages.isNotEmpty()) {
                Text(
                    state.error ?: "",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                )
            }
            HorizontalDivider()

            // ----- Kolom tulis pesan -----
            if (state.channel != null && !state.isMember) {
                Text(
                    "Kamu melihat channel ini sebagai admin. Hanya anggota yang dapat mengirim pesan.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(16.dp)
                )
            } else {
                if (editing != null) {
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Mengubah pesan",
                            color = MaterialTheme.colorScheme.primary,
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = { editing = null; input = "" }) { Text("Batal") }
                    }
                }
                Row(Modifier.fillMaxWidth().padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    // Pengumuman: hanya dosen pengampu (REQ-ROLE-2)
                    if (state.isLecturer && editing == null) {
                        IconToggleButton(checked = announcement, onCheckedChange = { announcement = it }) {
                            Icon(
                                Icons.Filled.Campaign,
                                contentDescription = "Kirim sebagai pengumuman",
                                tint = if (announcement) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    OutlinedTextField(
                        value = input,
                        onValueChange = { if (it.length <= 2000) input = it },
                        placeholder = { Text(if (announcement) "Tulis pengumuman..." else "Tulis pesan...") },
                        shape = RoundedCornerShape(24.dp),
                        maxLines = 4,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        enabled = input.isNotBlank() && state.channel != null,
                        onClick = {
                            val old = editing
                            if (old != null) vm.edit(old.id, input) else vm.send(input, announcement)
                            input = ""
                            editing = null
                            announcement = false
                        }
                    ) {
                        Icon(
                            if (editing != null) Icons.Filled.Check else Icons.AutoMirrored.Filled.Send,
                            contentDescription = if (editing != null) "Simpan" else "Kirim",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }

    toDelete?.let { m ->
        AlertDialog(
            onDismissRequest = { toDelete = null },
            title = { Text("Hapus pesan?") },
            text = { Text("Pesan akan terhapus untuk semua anggota.") },
            confirmButton = {
                TextButton(onClick = { vm.delete(m.id); toDelete = null }) {
                    Text("Hapus", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = { TextButton(onClick = { toDelete = null }) { Text("Batal") } }
        )
    }
    toReport?.let { m ->
        ReportDialog(
            target = "pesan",
            onSend = { reason -> vm.report(m.id, reason); toReport = null },
            onDismiss = { toReport = null }
        )
    }
}

// ===== Gelembung satu pesan =====
@Composable
private fun MessageBubble(
    m: MessageDto,
    mine: Boolean,
    canDelete: Boolean,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onReport: () -> Unit
) {
    var menuOpen by remember { mutableStateOf(false) }
    val colors = MaterialTheme.colorScheme
    val background = when {
        m.isAnnouncement -> colors.tertiaryContainer
        mine -> colors.primaryContainer
        else -> colors.surfaceVariant
    }

    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = if (mine) Arrangement.End else Arrangement.Start
    ) {
        if (!mine) {
            InitialAvatar(m.sender, size = 32, photoUrl = m.senderPhoto)
            Spacer(Modifier.width(8.dp))
        }
        Box {
            Column(
                Modifier.widthIn(max = 280.dp).clip(RoundedCornerShape(16.dp)).background(background)
                    .clickable { menuOpen = true }.padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                if (m.isAnnouncement) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Campaign, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(
                            "PENGUMUMAN",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        if (mine) "Kamu" else m.sender,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.primary
                    )
                    Spacer(Modifier.width(6.dp))
                    RoleBadge(roleLabel(m.role))
                }
                Text(m.content)
                Text(
                    TimeFormat.due(TimeFormat.parse(m.createdAt) ?: 0L),
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurfaceVariant,
                    modifier = Modifier.align(Alignment.End)
                )
            }
            DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                if (mine) DropdownMenuItem(
                    text = { Text("Ubah") },
                    onClick = { menuOpen = false; onEdit() }
                )
                if (canDelete) DropdownMenuItem(
                    text = { Text("Hapus", color = colors.error) },
                    onClick = { menuOpen = false; onDelete() }
                )
                if (!mine) DropdownMenuItem(
                    text = { Text("Laporkan") },
                    onClick = { menuOpen = false; onReport() }
                )
            }
        }
    }
}

// ===== Pesan yang sedang dikirim atau gagal =====
@Composable
private fun PendingBubble(p: PendingMessage, onRetry: () -> Unit, onCancel: () -> Unit) {
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.End) {
        Column(
            Modifier.widthIn(max = 280.dp).clip(RoundedCornerShape(16.dp))
                .background(
                    if (p.failed) MaterialTheme.colorScheme.errorContainer
                    else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                )
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) { Text(p.content) }
        if (p.failed) Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "Gagal terkirim",
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.labelSmall
            )
            TextButton(onClick = onRetry) { Text("Kirim ulang") }
            TextButton(onClick = onCancel) { Text("Hapus") }
        }
        else Text("Mengirim...", style = MaterialTheme.typography.labelSmall)
    }
}
// ===== AKHIR FILE =====