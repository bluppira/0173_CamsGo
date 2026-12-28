/*
 * File    : UserProfileScreen.kt
 * Package : com.example.projectakhir.ui.profile
 * Fungsi  : Halaman profil pengguna lain (hanya lihat, tidak bisa diubah).
 * Isi     : Sampul, avatar, nama + lencana peran, @nickname, bio,
 *           jumlah post, dan daftar post milik pengguna tersebut.
 *           Email tidak ditampilkan untuk menjaga privasi.
 */
package com.example.projectakhir.ui.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import com.example.projectakhir.ui.home.InitialAvatar
import com.example.projectakhir.ui.home.PostCard
import com.example.projectakhir.ui.home.RoleBadge
import com.example.projectakhir.ui.home.roleLabel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserProfileScreen(
    userId: Int,
    onBack: () -> Unit,
    onPostClick: (Int) -> Unit,
    vm: UserProfileViewModel = viewModel()
) {
    val state by vm.state.collectAsStateWithLifecycle()
    LaunchedEffect(userId) { vm.load(userId) }
    val p = state.profile

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(p?.nickname?.let { "@$it" } ?: "Profil") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        }
    ) { pad ->
        if (p == null) {
            Box(Modifier.fillMaxSize().padding(pad), contentAlignment = Alignment.Center) {
                val err = state.error
                if (err != null) Text(err, color = MaterialTheme.colorScheme.error)
                else CircularProgressIndicator()
            }
            return@Scaffold
        }

        LazyColumn(
            Modifier.padding(pad).fillMaxSize(),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            // ----- Sampul + avatar -----
            item {
                Box(Modifier.fillMaxWidth().height(150.dp)) {
                    Box(
                        Modifier.fillMaxWidth().height(110.dp).background(
                            Brush.horizontalGradient(
                                listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.tertiary)
                            )
                        )
                    )
                    Box(
                        Modifier.padding(start = 16.dp).align(Alignment.BottomStart)
                            .clip(CircleShape).background(MaterialTheme.colorScheme.surface).padding(4.dp)
                    ) {
                        InitialAvatar(p.nama, size = 80, photoUrl = p.photoUrl)
                    }
                }
            }

            // ----- Data profil -----
            item {
                Column(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(p.nama, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.width(8.dp))
                        RoleBadge(roleLabel(p.role))
                    }
                    p.nickname?.let {
                        Text(
                            "@$it",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(p.bio?.ifBlank { null } ?: "Belum ada bio.")
                    Spacer(Modifier.height(8.dp))
                    Text("${p.postCount} Post", fontWeight = FontWeight.SemiBold)
                    if (state.isMe) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Ini profil kamu. Ubah profil lewat tab Profil.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    HorizontalDivider(Modifier.padding(top = 12.dp))
                    Text(
                        "Post",
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(top = 12.dp)
                    )
                }
            }

            // ----- Daftar post -----
            if (state.posts.isEmpty()) {
                item {
                    Text(
                        "Belum ada post.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }
            items(state.posts, key = { it.id }) { post ->
                Box(Modifier.padding(horizontal = 12.dp, vertical = 5.dp)) {
                    PostCard(
                        post = post,
                        onClick = { onPostClick(post.id) },
                        onLike = { vm.toggleLike(post.id) }
                    )
                }
            }
        }
    }
}
// ===== AKHIR FILE =====