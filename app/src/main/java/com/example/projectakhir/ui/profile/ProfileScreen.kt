/*
 * File    : ProfileScreen.kt
 * Package : com.example.projectakhir.ui.profile
 * Fungsi  : Tab Profil: data pengguna yang login dan post miliknya.
 * Isi     : Titik tiga kiri atas -> menu Pengaturan (sesuai SRS);
 *           sampul, foto (inisial), nama, lencana peran, @nickname, email,
 *           bio, jumlah post, tombol Ubah Profil, dan daftar "Post Saya"
 *           (bisa diubah/dihapus).
 */
package com.example.projectakhir.ui.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.projectakhir.ui.home.DeletePostDialog
import com.example.projectakhir.ui.home.PostCard
import com.example.projectakhir.ui.home.PostUi
import com.example.projectakhir.ui.home.PostViewModel
import com.example.projectakhir.ui.home.RoleBadge
import com.example.projectakhir.ui.home.roleLabel

@Composable
fun ProfileScreen(
    onOpenSettings: () -> Unit,
    onPostClick: (Int) -> Unit = {},
    onEditClick: (Int) -> Unit = {},
    onEditProfile: () -> Unit = {},
    vm: PostViewModel = viewModel()
) {
    val state by vm.state.collectAsStateWithLifecycle()
    val me = state.me
    var menuOpen by remember { mutableStateOf(false) }
    var toDelete by remember { mutableStateOf<PostUi?>(null) }

    // Muat ulang data diri dan post milik sendiri setiap tab Profil dibuka
    LaunchedEffect(Unit) {
        vm.loadMe()
        vm.loadFeed(mine = true)
    }

    LazyColumn(
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // ----- Header profil -----
        item {
            Box(Modifier.fillMaxWidth()) {
                // Sampul
                Box(
                    Modifier.fillMaxWidth().height(120.dp).background(
                        Brush.horizontalGradient(
                            listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.tertiary)
                        )
                    )
                )
                // Titik tiga kiri atas -> Pengaturan
                Box(Modifier.padding(4.dp)) {
                    IconButton(onClick = { menuOpen = true }) {
                        Icon(
                            Icons.Filled.MoreVert,
                            contentDescription = "Menu",
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                    DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                        DropdownMenuItem(
                            text = { Text("Pengaturan") },
                            onClick = { menuOpen = false; onOpenSettings() }
                        )
                    }
                }
                // Foto profil (inisial) menumpuk di bawah sampul
                Box(
                    Modifier
                        .padding(start = 16.dp, top = 76.dp)
                        .size(88.dp)
                        .clip(CircleShape)
                        .border(4.dp, MaterialTheme.colorScheme.surface, CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        me?.nama?.firstOrNull()?.uppercase() ?: "?",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                // Tombol ubah profil di kanan
                OutlinedButton(
                    onClick = onEditProfile,
                    modifier = Modifier.align(Alignment.TopEnd).padding(top = 128.dp, end = 16.dp)
                ) { Text("Ubah Profil") }
            }
        }

        // ----- Biodata -----
        item {
            Column(Modifier.padding(horizontal = 16.dp)) {
                if (me == null) {
                    CircularProgressIndicator(Modifier.size(24.dp))
                    return@Column
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(me.nama, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.width(8.dp))
                    RoleBadge(roleLabel(me.role))
                }
                me.nickname?.let {
                    Text("@$it", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Outlined.Email,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(me.email, style = MaterialTheme.typography.bodySmall)
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    me.bio?.takeIf { it.isNotBlank() } ?: "Belum ada bio.",
                    color = if (me.bio.isNullOrBlank()) MaterialTheme.colorScheme.onSurfaceVariant
                    else MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "${state.posts.size} Post",
                    fontWeight = FontWeight.SemiBold
                )
                HorizontalDivider(Modifier.padding(top = 12.dp))
            }
        }

        // ----- Post Saya -----
        item {
            Text(
                "Post Saya",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }
        if (!state.loading && state.posts.isEmpty()) {
            item {
                Text(
                    "Kamu belum membuat post.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }
        items(state.posts, key = { it.id }) { post ->
            Box(Modifier.padding(horizontal = 12.dp)) {
                PostCard(
                    post = post,
                    onClick = { onPostClick(post.id) },
                    onLike = { vm.toggleLike(post.id) },
                    canEdit = true,
                    canDelete = true,
                    onEdit = { onEditClick(post.id) },
                    onDelete = { toDelete = post }
                )
            }
        }
    }

    toDelete?.let { post ->
        DeletePostDialog(
            onConfirm = { vm.delete(post.id); toDelete = null },
            onDismiss = { toDelete = null }
        )
    }
}