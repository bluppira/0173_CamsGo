/*
 * File    : PostDetailScreen.kt
 * Package : com.example.projectakhir.ui.home
 * Fungsi  : Tampilan detail satu post beserta komentarnya.
 * Isi     : Post diambil dari server (PostViewModel.loadDetail) dan bisa di-like.
 *           Daftar komentar dan kolom tulis komentar (sementara data contoh,
 *           disambungkan ke API pada fitur Komentar).
 */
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

// Data satu komentar (sementara data contoh)
data class CommentUi(val id: Int, val author: String, val time: String, val content: String)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PostDetailScreen(
    postId: Int,
    onBack: () -> Unit,
    vm: PostViewModel = viewModel()
) {
    val state by vm.state.collectAsStateWithLifecycle()
    LaunchedEffect(postId) { vm.loadDetail(postId) }
    val post = state.detail

    // Komentar contoh (diganti data server pada fitur Komentar)
    val comments = remember {
        mutableStateListOf(
            CommentUi(1, "Rina Aulia", "10 menit lalu", "Aku ada, nanti aku kirim ya."),
            CommentUi(2, "Budi Santoso", "5 menit lalu", "Silakan dibagikan ke teman-teman.")
        )
    }
    var input by remember { mutableStateOf("") }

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
        // Saat post belum termuat: tampilkan loading atau pesan error
        if (post == null) {
            Box(Modifier.fillMaxSize().padding(pad), contentAlignment = Alignment.Center) {
                val err = state.error
                if (err != null) Text(err, color = MaterialTheme.colorScheme.error)
                else CircularProgressIndicator()
            }
            return@Scaffold
        }

        Column(Modifier.padding(pad).imePadding()) {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item { PostCard(post = post, onClick = {}, onLike = { vm.toggleLike(post.id) }) }
                item {
                    Text(
                        "Komentar (${comments.size})",
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
                items(comments, key = { it.id }) { c ->
                    Column(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                        Text(c.author, fontWeight = FontWeight.SemiBold)
                        Text(
                            c.time,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(c.content)
                        HorizontalDivider(Modifier.padding(top = 8.dp))
                    }
                }
            }

            // Kolom tulis komentar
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
                IconButton(onClick = {
                    if (input.isNotBlank()) {
                        comments.add(CommentUi(comments.size + 1, "Kamu", "Baru saja", input.trim()))
                        input = ""
                    }
                }) { Icon(Icons.AutoMirrored.Filled.Send, "Kirim") }
            }
        }
    }
}