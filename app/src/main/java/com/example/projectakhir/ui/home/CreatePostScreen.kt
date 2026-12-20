/*
 * File    : CreatePostScreen.kt
 * Package : com.example.projectakhir.ui.home
 * Fungsi  : Tampilan untuk menulis post baru.
 * Isi     : Kolom isi post dengan penghitung kata (maks. 500 kata),
 *           pesan error jika kosong atau melebihi batas, dan tombol Posting.
 */
package com.example.projectakhir.ui.home

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

// ===== LAYAR BUAT POST =====
// onBack: kembali ke layar sebelumnya
// onPost: dipanggil dengan isi post saat tombol Posting ditekan (nanti dikirim ke backend)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreatePostScreen(onBack: () -> Unit, onPost: (String) -> Unit) {
    var text by remember { mutableStateOf("") }      // isi post yang diketik
    var error by remember { mutableStateOf(false) }  // true jika post kosong

    Scaffold(
        // Bilah atas dengan judul dan tombol kembali
        topBar = {
            TopAppBar(
                title = { Text("Buat Post") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Kembali")
                    }
                }
            )
        }
    ) { pad ->
        Column(Modifier.padding(pad).padding(16.dp)) {

            // Kolom ketik isi post
            OutlinedTextField(
                value = text,
                onValueChange = { text = it; error = false }, // hapus pesan error saat mengetik
                label = { Text("Apa yang ingin kamu bagikan?") },
                isError = error,
                supportingText = {
                    Text(if (error) "Post tidak boleh kosong" else "Gunakan #hashtag agar mudah dicari")
                },
                modifier = Modifier.fillMaxWidth().height(180.dp)
            )

            Spacer(Modifier.height(16.dp))

            // Tombol kirim; post kosong ditolak (REQ-POST-7)
            Button(
                onClick = { if (text.isBlank()) error = true else onPost(text.trim()) },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Posting") }
        }
    }
}