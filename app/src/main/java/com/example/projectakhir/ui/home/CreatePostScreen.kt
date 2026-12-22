/*
 * File    : CreatePostScreen.kt
 * Package : com.example.projectakhir.ui.home
 * Fungsi  : Form buat post baru (postId = null) atau ubah post (postId ada).
 * Isi     : Bilah atas (Batalkan dan Posting/Simpan), avatar penulis, kolom
 *           isi tanpa garis, penghitung kata (maks. 500), dan pesan error.
 *           Data disimpan lewat PostViewModel.save().
 */
package com.example.projectakhir.ui.home

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.projectakhir.util.Validators

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreatePostScreen(
    postId: Int? = null,
    onBack: () -> Unit,
    onDone: () -> Unit,
    vm: PostViewModel = viewModel()
) {
    val state by vm.state.collectAsStateWithLifecycle()
    val isEdit = postId != null
    var text by rememberSaveable { mutableStateOf("") }
    var loaded by rememberSaveable { mutableStateOf(!isEdit) } // mode ubah: tunggu isi lama

    // Mode ubah: ambil isi post lama
    LaunchedEffect(postId) {
        vm.resetForm()
        if (postId != null) vm.loadDetail(postId)
    }
    LaunchedEffect(state.detail) {
        val d = state.detail
        if (!loaded && d != null && d.id == postId) {
            text = d.content
            loaded = true
        }
    }
    // Setelah tersimpan, kembali
    LaunchedEffect(state.saved) {
        if (state.saved) {
            vm.resetForm()
            onDone()
        }
    }

    val words = Validators.wordCount(text)
    val overLimit = words > Validators.MAX_POST_WORDS
    val error = state.formError ?: if (overLimit) Validators.postError(text) else null
    val canPost = loaded && words > 0 && !overLimit && !state.saving

    Scaffold(
        topBar = {
            TopAppBar(
                title = {},
                navigationIcon = {
                    TextButton(onClick = onBack) { Text("Batalkan") }
                },
                actions = {
                    Button(
                        onClick = { vm.save(postId, text) },
                        enabled = canPost,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.padding(end = 8.dp)
                    ) {
                        if (state.saving) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                        else Text(if (isEdit) "Simpan" else "Posting")
                    }
                }
            )
        }
    ) { pad ->
        Column(Modifier.padding(pad).padding(horizontal = 16.dp).fillMaxSize()) {

            // Avatar penulis + kolom isi tanpa garis
            Row(verticalAlignment = Alignment.Top) {
                InitialAvatar(state.me?.nama ?: "?", size = 40)
                TextField(
                    value = text,
                    onValueChange = {
                        text = it
                        if (state.formError != null) vm.resetForm()
                    },
                    enabled = loaded,
                    placeholder = { Text("Apa yang sedang terjadi di kampus?") },
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        disabledContainerColor = Color.Transparent,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        disabledIndicatorColor = Color.Transparent
                    ),
                    modifier = Modifier.weight(1f).heightIn(min = 200.dp)
                )
            }

            Spacer(Modifier.weight(1f))
            HorizontalDivider()

            // Penghitung kata dan pesan error
            Row(
                Modifier.fillMaxWidth().padding(vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    error ?: "Gunakan #hashtag agar mudah dicari",
                    color = if (error != null) MaterialTheme.colorScheme.error
                    else MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    "$words/${Validators.MAX_POST_WORDS}",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (overLimit) MaterialTheme.colorScheme.error
                    else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}