/*
 * File    : TodoScreen.kt
 * Package : com.example.projectakhir.ui.todo
 * Fungsi  : Tab To Do List: daftar tugas pribadi.
 * Isi     : Kolom cari (judul/mata kuliah), ringkasan (mendekati tenggat,
 *           aktif, selesai), filter (Semua/Aktif/Selesai), kartu tugas
 *           berwarna sesuai kedesakan, bagian "Telah Diselesaikan",
 *           tombol "+ Tambah Tugas", dan dialog hapus.
 */
package com.example.projectakhir.ui.todo

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodoScreen(
    onAdd: () -> Unit,
    onEdit: (Int) -> Unit,
    vm: TodoViewModel = viewModel()
) {
    val state by vm.state.collectAsStateWithLifecycle()
    var query by rememberSaveable { mutableStateOf("") }
    var toDelete by remember { mutableStateOf<TodoUi?>(null) }

    // Muat daftar saat tab dibuka (dan setelah kembali dari form); cari 0,4 detik setelah berhenti mengetik
    LaunchedEffect(query) {
        if (query.isNotBlank()) delay(400)
        vm.load(query.trim().ifBlank { null })
    }

    val active = state.todos.filter { !it.isDone }
    val done = state.todos.filter { it.isDone }
    val urgent = active.count { it.urgency == Urgency.TERLAMBAT || it.urgency == Urgency.SEGERA }
    val shownActive = if (state.filter == TodoFilter.SELESAI) emptyList() else active
    val shownDone = if (state.filter == TodoFilter.AKTIF) emptyList() else done

    Box(Modifier.fillMaxSize()) {
        LazyColumn(
            contentPadding = PaddingValues(start = 12.dp, top = 8.dp, end = 12.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // ----- Kolom cari -----
            item {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Cari tugas atau mata kuliah") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    trailingIcon = if (query.isNotEmpty()) {
                        {
                            IconButton(onClick = { query = "" }) {
                                Icon(Icons.Filled.Close, contentDescription = "Hapus pencarian")
                            }
                        }
                    } else null,
                    singleLine = true,
                    shape = RoundedCornerShape(28.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // ----- Ringkasan -----
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SummaryBox("$urgent", "Mendekati tenggat", MaterialTheme.colorScheme.errorContainer, Modifier.weight(1f))
                    SummaryBox("${active.size}", "Aktif", MaterialTheme.colorScheme.primaryContainer, Modifier.weight(1f))
                    SummaryBox("${done.size}", "Selesai", MaterialTheme.colorScheme.tertiaryContainer, Modifier.weight(1f))
                }
            }

            // ----- Filter -----
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TodoFilter.entries.forEach { f ->
                        FilterChip(
                            selected = state.filter == f,
                            onClick = { vm.setFilter(f) },
                            label = { Text(f.label) }
                        )
                    }
                }
            }

            // ----- Loading / error / kosong -----
            when {
                state.loading && state.todos.isEmpty() -> item {
                    Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
                state.error != null -> item {
                    Text(state.error ?: "", color = MaterialTheme.colorScheme.error)
                }
                shownActive.isEmpty() && shownDone.isEmpty() -> item {
                    Text(
                        if (query.isBlank()) "Belum ada tugas. Tekan \"Tambah Tugas\" untuk mulai."
                        else "Tidak ada tugas untuk \"$query\"",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 24.dp)
                    )
                }
            }

            // ----- Tugas aktif -----
            items(shownActive, key = { it.id }) { t ->
                TodoCard(t, onToggle = { vm.toggleDone(t) }, onEdit = { onEdit(t.id) }, onDelete = { toDelete = t })
            }

            // ----- Telah diselesaikan -----
            if (shownDone.isNotEmpty()) {
                item {
                    Text(
                        "Telah Diselesaikan (${shownDone.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
                items(shownDone, key = { it.id }) { t ->
                    TodoCard(t, onToggle = { vm.toggleDone(t) }, onEdit = { onEdit(t.id) }, onDelete = { toDelete = t })
                }
            }
        }

        // ----- Tombol tambah tugas -----
        ExtendedFloatingActionButton(
            onClick = onAdd,
            icon = { Icon(Icons.Filled.Add, contentDescription = null) },
            text = { Text("Tambah Tugas") },
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp)
        )
    }

    // Dialog konfirmasi hapus
    toDelete?.let { t ->
        AlertDialog(
            onDismissRequest = { toDelete = null },
            title = { Text("Hapus tugas?") },
            text = { Text("\"${t.title}\" akan dihapus permanen.") },
            confirmButton = { TextButton(onClick = { vm.delete(t.id); toDelete = null }) { Text("Hapus") } },
            dismissButton = { TextButton(onClick = { toDelete = null }) { Text("Batal") } }
        )
    }
}

// ===== Kotak ringkasan angka =====
@Composable
private fun SummaryBox(value: String, label: String, color: Color, modifier: Modifier) {
    Surface(color = color, shape = RoundedCornerShape(12.dp), modifier = modifier) {
        Column(Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(label, style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

// ===== Kartu satu tugas =====
@Composable
private fun TodoCard(
    todo: TodoUi,
    onToggle: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    var menuOpen by remember { mutableStateOf(false) }

    // Warna garis kiri sesuai kedesakan
    val barColor = when (todo.urgency) {
        Urgency.TERLAMBAT, Urgency.SEGERA -> MaterialTheme.colorScheme.error
        Urgency.NORMAL -> MaterialTheme.colorScheme.primary
        Urgency.SELESAI -> MaterialTheme.colorScheme.outlineVariant
    }
    val dueColor = if (todo.urgency == Urgency.TERLAMBAT || todo.urgency == Urgency.SEGERA)
        MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant

    Card(
        modifier = Modifier.fillMaxWidth().clickable { onEdit() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(Modifier.height(IntrinsicSize.Min)) {
            Box(Modifier.width(5.dp).fillMaxHeight().background(barColor))
            Row(
                Modifier.weight(1f).padding(start = 4.dp, top = 8.dp, bottom = 8.dp),
                verticalAlignment = Alignment.Top
            ) {
                Checkbox(checked = todo.isDone, onCheckedChange = { onToggle() })
                Column(Modifier.weight(1f).padding(top = 10.dp)) {
                    todo.course?.let {
                        Text(it, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    }
                    Text(
                        todo.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        textDecoration = if (todo.isDone) TextDecoration.LineThrough else null
                    )
                    if (todo.description.isNotBlank()) {
                        Text(
                            todo.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.Schedule, contentDescription = null, tint = dueColor, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(
                            (if (todo.urgency == Urgency.TERLAMBAT) "Terlambat • " else "") + todo.dueText,
                            style = MaterialTheme.typography.labelMedium,
                            color = dueColor
                        )
                    }
                }
                Box {
                    IconButton(onClick = { menuOpen = true }) {
                        Icon(Icons.Filled.MoreHoriz, contentDescription = "Opsi tugas")
                    }
                    DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                        DropdownMenuItem(text = { Text("Ubah") }, onClick = { menuOpen = false; onEdit() })
                        DropdownMenuItem(text = { Text("Hapus") }, onClick = { menuOpen = false; onDelete() })
                    }
                }
            }
        }
    }
}