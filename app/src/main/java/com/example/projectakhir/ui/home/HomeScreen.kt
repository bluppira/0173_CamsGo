/*
 * File    : HomeScreen.kt
 * Package : com.example.projectakhir.ui.home
 * Fungsi  : Tampilan Beranda dengan dua tab: Post (feed) dan To Do List.
 * Isi     : HomeScreen -> tab Post dan To Do List
 *           FeedTab    -> kolom cari (kata kunci, #hashtag, nama; REQ-POST-5),
 *                         feed post (REQ-POST-2), dialog hapus dan laporkan
 *           PostCard   -> kartu satu post: avatar, nama, lencana peran
 *                         (Dosen/Admin), @nickname, waktu, isi, gambar,
 *                         hashtag, komentar, like, menu ubah/hapus/laporkan
 *           InitialAvatar -> foto profil, atau inisial jika belum ada foto
 */
package com.example.projectakhir.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.delay
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import com.example.projectakhir.ui.components.InfoToast
import com.example.projectakhir.ui.components.ReportDialog
import com.example.projectakhir.ui.todo.TodoScreen
import com.example.projectakhir.util.MediaUrl
import com.example.projectakhir.util.PhotoStore

@Composable
fun HomeScreen(
    onPostClick: (Int) -> Unit,
    onEditClick: (Int) -> Unit,
    onAddTodo: () -> Unit,
    onOpenTodo: (Int) -> Unit
) {
    var tab by rememberSaveable { mutableIntStateOf(0) }   // 0 = Post, 1 = To Do List
    Column(Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = tab) {
            Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("Post") })
            Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text("To Do List") })
        }
        if (tab == 0) FeedTab(onPostClick, onEditClick)
        else TodoScreen(onAdd = onAddTodo, onEdit = onOpenTodo)
    }
}

// ===== TAB POST: kolom cari + feed terbaru =====
@Composable
private fun FeedTab(
    onPostClick: (Int) -> Unit,
    onEditClick: (Int) -> Unit,
    vm: PostViewModel = viewModel()
) {
    val state by vm.state.collectAsStateWithLifecycle()
    var query by rememberSaveable { mutableStateOf("") }
    var toDelete by remember { mutableStateOf<PostUi?>(null) }
    var toReport by remember { mutableStateOf<PostUi?>(null) }
    InfoToast(state.info) { vm.clearInfo() }

    // Muat feed saat Beranda tampil; jika sedang mencari, tunggu 0,4 detik setelah berhenti mengetik
    LaunchedEffect(query) {
        if (query.isNotBlank()) delay(400)
        vm.loadFeed(query.trim().ifBlank { null })
    }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {

            // ----- Kolom pencarian -----
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Cari post, #hashtag, atau nama") },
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
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                    unfocusedBorderColor = MaterialTheme.colorScheme.surfaceVariant
                ),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp)
            )

            // ----- Isi: loading, error, kosong, atau daftar post -----
            Box(Modifier.fillMaxSize()) {
                when {
                    state.loading && state.posts.isEmpty() ->
                        CircularProgressIndicator(Modifier.align(Alignment.Center))

                    state.error != null && state.posts.isEmpty() ->
                        Column(
                            Modifier.align(Alignment.Center).padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(state.error ?: "", color = MaterialTheme.colorScheme.error)
                            TextButton(onClick = { vm.refresh() }) { Text("Coba lagi") }
                        }

                    state.posts.isEmpty() ->
                        Text(
                            if (query.isBlank()) "Belum ada post. Jadilah yang pertama!"
                            else "Tidak ada hasil untuk \"$query\"",
                            Modifier.align(Alignment.Center)
                        )

                    else -> LazyColumn(
                        contentPadding = PaddingValues(start = 12.dp, top = 4.dp, end = 12.dp, bottom = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        state.error?.let { msg ->
                            item { Text(msg, color = MaterialTheme.colorScheme.error) }
                        }
                        items(state.posts, key = { it.id }) { post ->
                            val isOwner = post.userId == state.meId
                            PostCard(
                                post = post,
                                onClick = { onPostClick(post.id) },
                                onLike = { vm.toggleLike(post.id) },
                                canEdit = isOwner,
                                canDelete = isOwner || state.isAdmin,
                                onEdit = { onEditClick(post.id) },
                                onDelete = { toDelete = post },
                                onReport = if (isOwner) null else ({ toReport = post })
                            )
                        }
                    }
                }
            }
        }
    }

    // Dialog konfirmasi hapus post
    toDelete?.let { post ->
        DeletePostDialog(
            onConfirm = { vm.delete(post.id); toDelete = null },
            onDismiss = { toDelete = null }
        )
    }
    // Dialog laporkan post
    toReport?.let { post ->
        ReportDialog(
            target = "post",
            onSend = { reason -> vm.reportPost(post.id, reason); toReport = null },
            onDismiss = { toReport = null }
        )
    }
}

// ===== Dialog konfirmasi hapus (dipakai di Beranda dan Profil) =====
@Composable
fun DeletePostDialog(onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Hapus post?") },
        text = { Text("Post beserta komentar dan like-nya akan dihapus permanen.") },
        confirmButton = { TextButton(onClick = onConfirm) { Text("Hapus") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}

// ===== Lencana kecil peran (Dosen / Admin) =====
@Composable
fun RoleBadge(role: String) {
    if (role == "Mahasiswa") return
    Surface(
        shape = RoundedCornerShape(50),
        color = if (role == "Admin") MaterialTheme.colorScheme.errorContainer
        else MaterialTheme.colorScheme.tertiaryContainer
    ) {
        Text(
            role,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
        )
    }
}

// ===== Avatar bulat: foto profil, atau huruf pertama nama =====
@Composable
fun InitialAvatar(name: String, size: Int = 44, photoUrl: String? = null) {
    val context = LocalContext.current
    Box(
        Modifier.size(size.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary),
        contentAlignment = Alignment.Center
    ) {
        Text(
            name.firstOrNull()?.uppercase() ?: "?",
            color = MaterialTheme.colorScheme.onPrimary,
            fontWeight = FontWeight.Bold
        )
        if (photoUrl != null) {
            AsyncImage(
                model = remember(photoUrl) { PhotoStore.model(context, photoUrl) },
                contentDescription = "Foto $name",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

// ===== KARTU SATU POST (Beranda, Profil, Detail Post) =====
@Composable
fun PostCard(
    post: PostUi,
    onClick: () -> Unit,
    onLike: () -> Unit,
    canEdit: Boolean = false,
    canDelete: Boolean = false,
    onEdit: () -> Unit = {},
    onDelete: () -> Unit = {},
    onReport: (() -> Unit)? = null      // null = menu Laporkan tidak tampil
) {
    var menuOpen by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth().clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(Modifier.padding(16.dp)) {

            // Baris atas: avatar, nama + lencana, @nickname • waktu, menu
            Row(verticalAlignment = Alignment.CenterVertically) {
                InitialAvatar(post.author, photoUrl = post.authorPhoto)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            post.author,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Spacer(Modifier.width(6.dp))
                        RoleBadge(post.role)
                    }
                    Text(
                        (if (post.nickname.isNotBlank()) "@${post.nickname} • " else "") +
                                post.time + if (post.edited) " • diubah" else "",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (canEdit || canDelete || onReport != null) {
                    Box {
                        IconButton(onClick = { menuOpen = true }) {
                            Icon(Icons.Filled.MoreHoriz, contentDescription = "Opsi post")
                        }
                        DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                            if (canEdit) DropdownMenuItem(
                                text = { Text("Ubah") },
                                onClick = { menuOpen = false; onEdit() }
                            )
                            if (canDelete) DropdownMenuItem(
                                text = { Text("Hapus") },
                                onClick = { menuOpen = false; onDelete() }
                            )
                            if (onReport != null) DropdownMenuItem(
                                text = { Text("Laporkan") },
                                onClick = { menuOpen = false; onReport() }
                            )
                        }
                    }
                }
            }

            // Isi post
            Spacer(Modifier.height(10.dp))
            Text(post.content, style = MaterialTheme.typography.bodyLarge)

            // Gambar lampiran (jika ada)
            post.imageUrl?.let { url ->
                Spacer(Modifier.height(10.dp))
                AsyncImage(
                    model = MediaUrl.of(url),
                    contentDescription = "Gambar post",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxWidth().heightIn(max = 320.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                )
            }

            // Hashtag
            if (post.hashtags.isNotEmpty()) {
                Spacer(Modifier.height(6.dp))
                Text(
                    post.hashtags.joinToString(" ") { "#$it" },
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.labelLarge
                )
            }

            // Komentar dan like
            Spacer(Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Outlined.ChatBubbleOutline,
                    contentDescription = "Komentar",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text("${post.comments}", style = MaterialTheme.typography.bodySmall)
                Spacer(Modifier.width(20.dp))
                IconButton(onClick = onLike, modifier = Modifier.size(36.dp)) {
                    Icon(
                        if (post.liked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = "Suka",
                        tint = if (post.liked) MaterialTheme.colorScheme.error
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Text("${post.likes}", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
// ===== AKHIR FILE =====