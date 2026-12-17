package com.example.projectakhir.ui.home

// ===== IMPORT =====
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

// ===== MODEL DATA =====
// Bentuk data satu post yang ditampilkan di layar (sementara data contoh,
// nanti diganti data dari backend lewat PostDto)
data class PostUi(
    val id: Int,
    val author: String,       // nama penulis
    val role: String,         // Mahasiswa / Dosen / Admin
    val time: String,         // waktu tampil, misal "5 menit lalu"
    val content: String,      // isi post
    val hashtags: List<String>, // daftar hashtag tanpa tanda #
    val likes: Int,           // jumlah like
    val comments: Int,        // jumlah komentar
    val liked: Boolean = false // apakah user sudah like
)

// ===== DATA CONTOH =====
// Dibuat public (tanpa private) supaya bisa dipakai PostDetailScreen
val dummyPosts = listOf(
    PostUi(1, "Safira Dwi", "Mahasiswa", "5 menit lalu",
        "Ada yang punya catatan Pengembangan Aplikasi Mobile minggu ini?",
        listOf("mobile", "kuliah"), 12, 3),
    PostUi(2, "Dr. Budi", "Dosen", "1 jam lalu",
        "Kuis dimajukan ke hari Kamis, mohon dipersiapkan.",
        listOf("pengumuman"), 40, 8),
    PostUi(3, "Rina Aulia", "Mahasiswa", "Kemarin",
        "Open recruitment UKM fotografi sudah dibuka!",
        listOf("ukm", "foto"), 25, 5)
)

// ===== LAYAR BERANDA =====
// onPostClick  : dipanggil saat sebuah post diketuk (menuju detail post)
// onCreateClick: dipanggil saat tombol + diketuk (menuju buat post)
@Composable
fun HomeScreen(
    onPostClick: (Int) -> Unit = {},
    onCreateClick: () -> Unit = {}
) {
    // State daftar post; setiap kali berubah, tampilan otomatis diperbarui
    var posts by remember { mutableStateOf(dummyPosts) }

    // Box dipakai supaya tombol + bisa menumpuk di atas daftar post
    Box(Modifier.fillMaxSize()) {

        // Daftar post yang bisa di-scroll (feed)
        LazyColumn(
            contentPadding = PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp) // jarak antar post
        ) {
            items(posts, key = { it.id }) { post ->
                PostCard(
                    post = post,
                    onClick = { onPostClick(post.id) },
                    // Saat like ditekan: balik status liked dan ubah jumlah like
                    onLike = {
                        posts = posts.map {
                            if (it.id == post.id)
                                it.copy(
                                    liked = !it.liked,
                                    likes = if (it.liked) it.likes - 1 else it.likes + 1
                                )
                            else it
                        }
                    }
                )
            }
        }

        // Tombol + di pojok kanan bawah untuk membuat post baru
        FloatingActionButton(
            onClick = onCreateClick,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
        ) {
            Icon(Icons.Filled.Add, contentDescription = "Buat post")
        }
    }
}

// ===== KARTU SATU POST =====
// Dipakai juga di PostDetailScreen
@Composable
fun PostCard(post: PostUi, onClick: () -> Unit, onLike: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable { onClick() },
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(Modifier.padding(16.dp)) {

            // Baris atas: avatar bulat (huruf pertama nama), nama, peran, dan waktu
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        post.author.first().toString(),
                        color = MaterialTheme.colorScheme.onPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(post.author, fontWeight = FontWeight.SemiBold)
                    Text(
                        "${post.role} • ${post.time}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Isi post
            Spacer(Modifier.height(12.dp))
            Text(post.content, style = MaterialTheme.typography.bodyMedium)

            // Hashtag (hanya tampil jika ada)
            if (post.hashtags.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    post.hashtags.forEach {
                        Text(
                            "#$it",
                            color = MaterialTheme.colorScheme.primary,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }

            // Baris bawah: tombol like + jumlah, ikon komentar + jumlah
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onLike) {
                    Icon(
                        // hati penuh jika sudah like, hati kosong jika belum
                        if (post.liked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = "Suka",
                        tint = if (post.liked) MaterialTheme.colorScheme.error
                        else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text("${post.likes}")
                Spacer(Modifier.width(16.dp))
                Icon(
                    Icons.Outlined.ChatBubbleOutline,
                    contentDescription = "Komentar",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.width(6.dp))
                Text("${post.comments}")
            }
        }
    }
}