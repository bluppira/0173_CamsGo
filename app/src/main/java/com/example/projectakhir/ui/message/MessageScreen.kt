/*
 * File    : MessageScreen.kt
 * Package : com.example.projectakhir.ui.message
 * Fungsi  : Tab Message: daftar channel mata kuliah yang diikuti.
 * Isi     : Kolom cari channel, daftar channel (kode, nama, pesan terakhir,
 *           waktu), diperbarui otomatis setiap 5 detik. Ketuk -> buka chat.
 */
package com.example.projectakhir.ui.message

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.projectakhir.data.remote.ChannelDto
import com.example.projectakhir.util.TimeFormat
import kotlinx.coroutines.delay

@Composable
fun MessageScreen(onOpenChannel: (Int) -> Unit, vm: MessageViewModel = viewModel()) {
    val state by vm.state.collectAsStateWithLifecycle()
    var query by rememberSaveable { mutableStateOf("") }

    // Cari setelah berhenti mengetik, lalu perbarui setiap 5 detik
    LaunchedEffect(query) {
        if (query.isNotBlank()) delay(400)
        while (true) {
            vm.refresh(query)
            delay(5_000)
        }
    }

    Column(Modifier.fillMaxSize()) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("Cari channel mata kuliah") },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            singleLine = true,
            shape = RoundedCornerShape(28.dp),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp)
        )

        Box(Modifier.fillMaxSize()) {
            when {
                state.loading -> CircularProgressIndicator(Modifier.align(Alignment.Center))
                state.channels.isEmpty() -> Text(
                    state.error ?: if (query.isBlank())
                        "Kamu belum mengikuti channel. Anggota channel diatur oleh admin."
                    else "Channel tidak ditemukan",
                    color = if (state.error != null) MaterialTheme.colorScheme.error
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.align(Alignment.Center).padding(32.dp)
                )
                else -> LazyColumn(Modifier.fillMaxSize()) {
                    items(state.channels, key = { it.id }) { ch ->
                        ChannelRow(ch, onClick = { onOpenChannel(ch.id) })
                    }
                }
            }
        }
    }
}

// ===== Satu baris channel =====
@Composable
private fun ChannelRow(ch: ChannelDto, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable { onClick() }.padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.size(48.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Text(ch.courseCode.take(3), fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    ch.name,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                ch.lastAt?.let {
                    Text(
                        TimeFormat.relative(it),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Text(
                if (ch.lastMessage != null) "${ch.lastSender}: ${ch.lastMessage}"
                else "${ch.courseCode} • ${ch.memberCount} anggota • Belum ada pesan",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
    HorizontalDivider(Modifier.padding(start = 76.dp))
}
// ===== AKHIR FILE =====