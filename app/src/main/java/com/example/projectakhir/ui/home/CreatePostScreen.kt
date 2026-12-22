/*
 * File    : CreatePostScreen.kt
 * Package : com.example.projectakhir.ui.home
 * Fungsi  : Form buat post baru (postId = null) atau ubah post (postId ada).
 * Isi     : Bilah atas (Batalkan dan tombol kapsul Posting/Simpan), avatar
 *           penulis, kolom isi tanpa garis (keyboard langsung muncul),
 *           baris "Semua orang dapat membalas", bilah alat dengan tombol #
 *           (pilih topik/hashtag), dan lingkaran penghitung kata (maks. 500).
 */
package com.example.projectakhir.ui.home

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Tag
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.projectakhir.util.Validators

// Topik siap pakai di tombol #
private val topics = listOf("SeputarKampus", "InfoKuliah", "CurhatKuliah", "Tugas", "Event", "Lowongan")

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
    var loaded by rememberSaveable { mutableStateOf(!isEdit) }
    var topicMenu by remember { mutableStateOf(false) }
    val focus = remember { FocusRequester() }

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
    // Keyboard langsung muncul setelah form siap
    LaunchedEffect(loaded) {
        if (loaded) focus.requestFocus()
    }
    // Setelah tersimpan, kembali
    LaunchedEffect(state.saved) {
        if (state.saved) {
            vm.resetForm()
            onDone()
        }
    }

    val max = Validators.MAX_POST_WORDS
    val words = Validators.wordCount(text)
    val overLimit = words > max
    val error = state.formError ?: if (overLimit) Validators.postError(text) else null
    val canPost = loaded && words > 0 && !overLimit && !state.saving
    val surface = MaterialTheme.colorScheme.surface

    Scaffold(
        containerColor = surface,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = surface),
                title = {},
                navigationIcon = {
                    TextButton(
                        onClick = onBack,
                        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.onSurface)
                    ) { Text("Batalkan", style = MaterialTheme.typography.titleMedium) }
                },
                actions = {
                    // Tombol kapsul: samar jika belum bisa diposting
                    Button(
                        onClick = { vm.save(postId, text) },
                        enabled = canPost,
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            disabledContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
                            disabledContentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier.padding(end = 12.dp)
                    ) {
                        if (state.saving) CircularProgressIndicator(
                            Modifier.size(18.dp), strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        else Text(
                            if (isEdit) "Simpan" else "Posting",
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            )
        }
    ) { pad ->
        Column(Modifier.padding(pad).fillMaxSize().imePadding()) {

            // ----- Avatar + kolom isi -----
            Row(
                Modifier.weight(1f).padding(horizontal = 16.dp),
                verticalAlignment = Alignment.Top
            ) {
                InitialAvatar(state.me?.nama ?: "?", size = 44)
                TextField(
                    value = text,
                    onValueChange = {
                        text = it
                        if (state.formError != null) vm.resetForm()
                    },
                    enabled = loaded,
                    placeholder = {
                        Text("Apa yang sedang terjadi di kampus?", style = MaterialTheme.typography.titleMedium)
                    },
                    textStyle = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Normal),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        disabledContainerColor = Color.Transparent,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        disabledIndicatorColor = Color.Transparent
                    ),
                    modifier = Modifier.weight(1f).fillMaxHeight().focusRequester(focus)
                )
            }

            // ----- Pesan error (jika ada) -----
            error?.let {
                Text(
                    it,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                )
            }

            // ----- Info siapa yang bisa membalas -----
            Row(
                Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Outlined.Public,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    "Semua orang dapat membalas",
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium
                )
            }

            HorizontalDivider()

            // ----- Bilah alat: tombol # dan penghitung kata -----
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Tombol # : pilih topik untuk ditambahkan sebagai hashtag
                Box {
                    IconButton(onClick = { topicMenu = true }, enabled = loaded) {
                        Icon(
                            Icons.Filled.Tag,
                            contentDescription = "Tambah hashtag",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    DropdownMenu(expanded = topicMenu, onDismissRequest = { topicMenu = false }) {
                        topics.forEach { topic ->
                            DropdownMenuItem(
                                text = { Text("#$topic") },
                                onClick = {
                                    if (!text.contains("#$topic", ignoreCase = true)) {
                                        text = (text.trimEnd() + " #$topic").trim()
                                    }
                                    topicMenu = false
                                }
                            )
                        }
                    }
                }

                Spacer(Modifier.weight(1f))

                // Lingkaran penghitung kata; angka sisa muncul saat mendekati batas
                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(end = 8.dp)) {
                    CircularProgressIndicator(
                        progress = { (words.toFloat() / max).coerceAtMost(1f) },
                        modifier = Modifier.size(30.dp),
                        strokeWidth = 3.dp,
                        color = when {
                            overLimit -> MaterialTheme.colorScheme.error
                            words > max - 50 -> MaterialTheme.colorScheme.tertiary
                            else -> MaterialTheme.colorScheme.primary
                        },
                        trackColor = MaterialTheme.colorScheme.outlineVariant
                    )
                    if (words > max - 50) {
                        Text(
                            "${max - words}",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (overLimit) MaterialTheme.colorScheme.error
                            else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}