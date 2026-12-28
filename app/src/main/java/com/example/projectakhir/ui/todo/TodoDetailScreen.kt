/*
 * File    : TodoDetailScreen.kt
 * Package : com.example.projectakhir.ui.todo
 * Fungsi  : Halaman Detail Tugas. Tugas tidak langsung terbuka dalam mode ubah;
 *           perubahan hanya lewat tombol Update dan Delete.
 * Isi     : Judul, status (Aktif/Terlambat/Selesai), mata kuliah, tenggat,
 *           deskripsi, tombol "Tandai selesai / belum", tombol Update (buka
 *           form ubah), tombol Delete (dengan dialog konfirmasi).
 */
package com.example.projectakhir.ui.todo

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.outlined.Circle
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodoDetailScreen(
    todoId: Int,
    onBack: () -> Unit,
    onUpdate: (Int) -> Unit,      // buka form ubah tugas
    vm: TodoViewModel = viewModel()
) {
    val state by vm.state.collectAsStateWithLifecycle()
    var confirmDelete by remember { mutableStateOf(false) }

    // Muat ulang setiap halaman tampil (juga setelah kembali dari form Update)
    LaunchedEffect(todoId) { vm.loadForEdit(todoId) }
    val todo = state.editing?.takeIf { it.id == todoId }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detail Tugas") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        }
    ) { pad ->
        if (todo == null) {
            Box(Modifier.fillMaxSize().padding(pad), contentAlignment = Alignment.Center) {
                val err = state.formError ?: state.error
                if (err != null) Text(err, color = MaterialTheme.colorScheme.error)
                else CircularProgressIndicator()
            }
            return@Scaffold
        }

        val late = todo.urgency == Urgency.TERLAMBAT
        val (statusText, statusColor) = when {
            todo.isDone -> "Selesai" to MaterialTheme.colorScheme.tertiaryContainer
            late -> "Terlambat" to MaterialTheme.colorScheme.errorContainer
            todo.urgency == Urgency.SEGERA -> "Mendekati tenggat" to MaterialTheme.colorScheme.errorContainer
            else -> "Belum selesai" to MaterialTheme.colorScheme.primaryContainer
        }

        Column(
            Modifier.padding(pad).fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Status
            Surface(shape = RoundedCornerShape(50), color = statusColor) {
                Text(
                    statusText,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                )
            }

            todo.course?.let {
                Text(it, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            }

            // Judul
            Text(
                todo.title,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                textDecoration = if (todo.isDone) TextDecoration.LineThrough else null
            )

            // Tenggat
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Outlined.Schedule,
                    contentDescription = null,
                    tint = if (late) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    "Tenggat: ${todo.dueText}",
                    color = if (late) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                )
            }

            // Deskripsi
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(14.dp)) {
                    Text("Deskripsi", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        todo.description.ifBlank { "Tidak ada deskripsi." },
                        color = if (todo.description.isBlank()) MaterialTheme.colorScheme.onSurfaceVariant
                        else MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            state.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }

            // Tandai selesai / belum
            OutlinedButton(
                onClick = { vm.toggleDone(todo) },
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Icon(if (todo.isDone) Icons.Outlined.Circle else Icons.Filled.CheckCircle, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(if (todo.isDone) "Tandai belum selesai" else "Tandai selesai")
            }

            // Tombol Update dan Delete
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(
                    onClick = { onUpdate(todo.id) },
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Icon(Icons.Filled.Edit, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Update")
                }
                Button(
                    onClick = { confirmDelete = true },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    ),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Icon(Icons.Filled.Delete, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Delete")
                }
            }
        }

        // Dialog konfirmasi hapus
        if (confirmDelete) {
            AlertDialog(
                onDismissRequest = { confirmDelete = false },
                title = { Text("Hapus tugas?") },
                text = { Text("\"${todo.title}\" akan dihapus permanen.") },
                confirmButton = {
                    TextButton(onClick = {
                        confirmDelete = false
                        vm.delete(todo.id) { onBack() }
                    }) { Text("Hapus", color = MaterialTheme.colorScheme.error) }
                },
                dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text("Batal") } }
            )
        }
    }
}
// ===== AKHIR FILE =====