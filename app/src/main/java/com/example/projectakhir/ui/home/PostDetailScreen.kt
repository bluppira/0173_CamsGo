package com.example.projectakhir.ui.home

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

// Bentuk data satu komentar (sementara data contoh)
data class CommentUi(val id: Int, val author: String, val time: String, val content: String)

// ===== LAYAR DETAIL POST =====
// postId: id post yang dibuka; onBack: kembali ke Beranda
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PostDetailScreen(postId: Int, onBack: () -> Unit) {
    // Cari post berdasarkan id; jika tidak ada, layar tidak ditampilkan
    val post = dummyPosts.firstOrNull { it.id == postId } ?: return

    // Daftar komentar yang bisa bertambah (data contoh awal)
    val comments = remember {
        mutableStateListOf(
            CommentUi(1, "Rina Aulia", "10 menit lalu", "Aku ada, nanti aku kirim ya."),
            CommentUi(2, "Dr. Budi", "5 menit lalu", "Silakan dibagikan ke teman-teman.")
        )
    }
    var input by remember { mutableStateOf("") } // isi komentar yang sedang diketik

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Post") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Kembali")
                    }
                }
            )
        }
    ) { pad ->
        // imePadding: kolom komentar naik saat keyboard muncul
        Column(Modifier.padding(pad).imePadding()) {

            // Bagian atas yang bisa di-scroll: post + daftar komentar
            LazyColumn(
                modifier = Modifier.weight(1f), // mengisi ruang di atas kolom input
                contentPadding = PaddingValues(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Post yang sedang dibuka
                item { PostCard(post = post, onClick = {}, onLike = {}) }

                // Judul bagian komentar beserta jumlahnya
                item {
                    Text(
                        "Komentar (${comments.size})",
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }

                // Satu baris untuk tiap komentar
                items(comments, key = { it.id }) { c ->
                    Column(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                        Text(c.author, fontWeight = FontWeight.SemiBold)
                        Text(
                            c.time,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(c.content)
                        HorizontalDivider(Modifier.padding(top = 8.dp)) // garis pemisah
                    }
                }
            }

            // Bagian bawah (tetap): kolom ketik komentar + tombol kirim
            Row(
                Modifier.fillMaxWidth().padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    placeholder = { Text("Tulis komentar...") },
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = {
                        // Komentar kosong diabaikan
                        if (input.isNotBlank()) {
                            comments.add(CommentUi(comments.size + 1, "Kamu", "Baru saja", input.trim()))
                            input = "" // kosongkan kolom setelah terkirim
                        }
                    }
                ) { Icon(Icons.AutoMirrored.Filled.Send, "Kirim") }
            }
        }
    }
}