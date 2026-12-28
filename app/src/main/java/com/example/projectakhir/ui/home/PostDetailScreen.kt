/*
 * File    : PostDetailScreen.kt
 * Package : com.example.projectakhir.ui.home
 * Fungsi  : Detail satu post beserta komentarnya (CRUDS Komentar, REQ-POST-6).
 * Isi     : Post dari server (bisa di-like), tombol cari komentar,
 *           daftar komentar (CommentItem): ketuk foto/nama -> buka profil
 *           penulis, tombol Balas (mengisi @nickname), menu Ubah (pemilik) /
 *           Hapus (pemilik atau admin) / Laporkan, dialog hapus, dan kolom
 *           tulis komentar (mode tambah, balas, atau ubah).
 *           Admin dapat menghapus post yang melanggar dari halaman ini.
 */
package com.example.projectakhir.ui.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.projectakhir.ui.components.InfoToast
import com.example.projectakhir.ui.components.ReportDialog
import kotlinx.coroutines.delay

// Pola sebutan nama, contoh @safira.dwi.ft24
private val MENTION = Regex("@[a-z0-9]+(\\.[a-z0-9]+)*")

// Mewarnai @nickname di dalam teks komentar
private fun highlightMentions(text: String, color: Color): AnnotatedString = buildAnnotatedString {
    var last = 0
    MENTION.findAll(text).forEach { m ->
        append(text.substring(last, m.range.first))
        withStyle(SpanStyle(color = color, fontWeight = FontWeight.SemiBold)) { append(m.value) }
        last = m.range.last + 1
    }
    append(text.substring(last))
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PostDetailScreen(
    postId: Int,
    onBack: () -> Unit,
    onUserClick: (Int) -> Unit = {},      // buka profil penulis komentar
    vm: PostViewModel = viewModel()
) {
    val state by vm.state.collectAsStateWithLifecycle()
    val post = state.detail

    var input by remember { mutableStateOf(TextFieldValue("")) }
    var editingId by remember { mutableStateOf<Int?>(null) }     // komentar yang sedang diubah
    var replyTo by remember { mutableStateOf<String?>(null) }    // @nickname yang sedang dibalas
    var deleteId by remember { mutableStateOf<Int?>(null) }      // komentar yang akan dihapus
    var deletePost by remember { mutableStateOf(false) }         // dialog hapus post
    var reportPost by remember { mutableStateOf(false) }         // dialog laporkan post
    var reportId by remember { mutableStateOf<Int?>(null) }      // komentar yang dilaporkan
    var searching by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    val inputFocus = remember { FocusRequester() }
    var focusTick by remember { mutableIntStateOf(0) }           // pemicu fokus ke kolom komentar

    InfoToast(state.info) { vm.clearInfo() }

    fun clearInput() {
        input = TextFieldValue("")
        editingId = null
        replyTo = null
        vm.clearCommentError()
    }

    // Muat post dan komentarnya
    LaunchedEffect(postId) {
        vm.loadDetail(postId)
        vm.loadComments(postId)
    }
    // Cari komentar (jeda 400 ms setelah berhenti mengetik)
    LaunchedEffect(query) {
        delay(400)
        vm.loadComments(postId, query.ifBlank { null })
    }
    // Pindahkan kursor ke kolom komentar saat Balas / Ubah ditekan
    LaunchedEffect(focusTick) {
        if (focusTick > 0) inputFocus.requestFocus()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    if (searching) {
                        TextField(
                            value = query,
                            onValueChange = { query = it },
                            placeholder = { Text("Cari komentar...") },
                            singleLine = true,
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = MaterialTheme.colorScheme.surface,
                                unfocusedContainerColor = MaterialTheme.colorScheme.surface
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    } else Text("Post")
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Kembali")
                    }
                },
                actions = {
                    IconButton(onClick = {
                        if (searching) query = ""
                        searching = !searching
                    }) {
                        Icon(
                            if (searching) Icons.Filled.Close else Icons.Filled.Search,
                            if (searching) "Tutup cari" else "Cari komentar"
                        )
                    }
                }
            )
        }
    ) { pad ->
        // Saat post belum termuat: tampilkan loading atau pesan error
        if (post == null || post.id != postId) {
            Box(Modifier.fillMaxSize().padding(pad), contentAlignment = Alignment.Center) {
                val err = state.error
                if (err != null) Text(err, color = MaterialTheme.colorScheme.error)
                else CircularProgressIndicator()
            }
            return@Scaffold
        }

        Column(Modifier.padding(pad).fillMaxSize().imePadding()) {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    val isOwner = post.userId == state.meId
                    PostCard(
                        post = post,
                        onClick = {},
                        onLike = { vm.toggleLike(post.id) },
                        canDelete = isOwner || state.isAdmin,
                        onDelete = { deletePost = true },
                        onReport = if (isOwner) null else ({ reportPost = true })
                    )
                }
                item {
                    Text(
                        if (query.isBlank()) "Komentar (${state.comments.size})"
                        else "Hasil cari \"$query\" (${state.comments.size})",
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(top = 8.dp, start = 4.dp)
                    )
                }
                if (state.comments.isEmpty()) {
                    item {
                        Text(
                            if (query.isBlank()) "Belum ada komentar. Jadilah yang pertama!"
                            else "Komentar tidak ditemukan",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(4.dp)
                        )
                    }
                }
                items(state.comments, key = { it.id }) { c ->
                    CommentItem(
                        comment = c,
                        canEdit = c.userId == state.meId,
                        canDelete = c.userId == state.meId || state.isAdmin,
                        onOpenProfile = { onUserClick(c.userId) },
                        onReply = {
                            val tag = "@" + c.nickname.ifBlank { c.author.replace(" ", "").lowercase() } + " "
                            editingId = null
                            replyTo = tag.trim()
                            input = TextFieldValue(tag, selection = TextRange(tag.length))
                            focusTick++
                        },
                        onEdit = {
                            replyTo = null
                            editingId = c.id
                            input = TextFieldValue(c.content, selection = TextRange(c.content.length))
                            focusTick++
                        },
                        onDelete = { deleteId = c.id },
                        onReport = { reportId = c.id }
                    )
                }
            }

            // Pesan error komentar
            state.commentError?.let {
                Text(
                    it,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            // Penanda mode balas / ubah komentar
            val modeText = when {
                editingId != null -> "Mengubah komentar"
                replyTo != null -> "Membalas $replyTo"
                else -> null
            }
            if (modeText != null) {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        modeText,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = { clearInput() }) { Text("Batal") }
                }
            }

            HorizontalDivider()

            // Kolom tulis komentar
            Row(
                Modifier.fillMaxWidth().padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                InitialAvatar(state.me?.nama ?: "?", size = 36, photoUrl = state.me?.photoUrl)
                Spacer(Modifier.width(8.dp))
                OutlinedTextField(
                    value = input,
                    onValueChange = {
                        input = it
                        if (state.commentError != null) vm.clearCommentError()
                    },
                    placeholder = { Text("Tulis komentar...") },
                    shape = RoundedCornerShape(24.dp),
                    maxLines = 4,
                    modifier = Modifier.weight(1f).focusRequester(inputFocus)
                )
                IconButton(
                    onClick = {
                        vm.sendComment(post.id, editingId, input.text) {
                            input = TextFieldValue("")
                            editingId = null
                            replyTo = null
                        }
                    },
                    enabled = input.text.isNotBlank() && !state.sendingComment
                ) {
                    if (state.sendingComment) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                    else Icon(
                        if (editingId != null) Icons.Filled.Check else Icons.AutoMirrored.Filled.Send,
                        if (editingId != null) "Simpan" else "Kirim",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }

    // Dialog konfirmasi hapus komentar
    deleteId?.let { id ->
        AlertDialog(
            onDismissRequest = { deleteId = null },
            title = { Text("Hapus komentar?") },
            text = { Text("Komentar yang dihapus tidak bisa dikembalikan.") },
            confirmButton = {
                TextButton(onClick = {
                    vm.deleteComment(postId, id)
                    if (editingId == id) clearInput()
                    deleteId = null
                }) { Text("Hapus", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { deleteId = null }) { Text("Batal") } }
        )
    }

    // Hapus post, lalu kembali ke halaman sebelumnya
    if (deletePost) DeletePostDialog(
        onConfirm = { deletePost = false; vm.delete(postId) { onBack() } },
        onDismiss = { deletePost = false }
    )

    // Laporkan post atau komentar ke admin
    if (reportPost) ReportDialog(
        target = "post",
        onSend = { reason -> vm.reportPost(postId, reason); reportPost = false },
        onDismiss = { reportPost = false }
    )
    reportId?.let { id ->
        ReportDialog(
            target = "komentar",
            onSend = { reason -> vm.reportComment(id, reason); reportId = null },
            onDismiss = { reportId = null }
        )
    }
}

// ===== Satu baris komentar =====
@Composable
private fun CommentItem(
    comment: CommentUi,
    canEdit: Boolean,
    canDelete: Boolean,
    onOpenProfile: () -> Unit,
    onReply: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onReport: () -> Unit
) {
    var menuOpen by remember { mutableStateOf(false) }
    val primary = MaterialTheme.colorScheme.primary

    Row(Modifier.fillMaxWidth().padding(top = 6.dp, start = 4.dp, end = 4.dp)) {
        // Foto penulis: ketuk untuk membuka profilnya
        Box(Modifier.clip(CircleShape).clickable { onOpenProfile() }) {
            InitialAvatar(comment.author, size = 36, photoUrl = comment.authorPhoto)
        }
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    comment.author,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.clickable { onOpenProfile() }
                )
                Spacer(Modifier.width(6.dp))
                RoleBadge(comment.role)
            }
            Text(
                buildString {
                    if (comment.nickname.isNotBlank()) append("@${comment.nickname} • ")
                    append(comment.time)
                    if (comment.edited) append(" • diubah")
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(4.dp))
            Text(highlightMentions(comment.content, primary))

            // Tombol Balas
            TextButton(
                onClick = onReply,
                contentPadding = PaddingValues(horizontal = 0.dp, vertical = 0.dp),
                modifier = Modifier.height(32.dp)
            ) {
                Text(
                    "Balas",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Box {
            IconButton(onClick = { menuOpen = true }, modifier = Modifier.size(32.dp)) {
                Icon(Icons.Filled.MoreHoriz, "Menu komentar")
            }
            DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                if (canEdit) DropdownMenuItem(
                    text = { Text("Ubah") },
                    onClick = { menuOpen = false; onEdit() }
                )
                if (canDelete) DropdownMenuItem(
                    text = { Text("Hapus", color = MaterialTheme.colorScheme.error) },
                    onClick = { menuOpen = false; onDelete() }
                )
                if (!canEdit) DropdownMenuItem(
                    text = { Text("Laporkan") },
                    onClick = { menuOpen = false; onReport() }
                )
            }
        }
    }
    HorizontalDivider(Modifier.padding(start = 50.dp))
}
// ===== AKHIR FILE =====