/*
 * File    : CreatePostScreen.kt
 * Package : com.example.projectakhir.ui.home
 * Fungsi  : Form buat post baru (postId = null) atau ubah post (postId ada),
 *           bergaya X: teks + gambar lampiran (SRS: post teks dan gambar).
 * Isi     : Bilah atas (Batalkan dan tombol kapsul Posting/Simpan), avatar,
 *           kolom isi tanpa garis (keyboard langsung muncul), pratinjau gambar
 *           dengan tombol hapus (X), baris "Semua orang dapat membalas",
 *           bilah alat: Galeri, Kamera, # (pilih topik/hashtag), dan
 *           lingkaran penghitung kata (maks. 500).
 */
package com.example.projectakhir.ui.home

import android.graphics.BitmapFactory
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Tag
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.projectakhir.util.ImageUtil
import com.example.projectakhir.util.MediaUrl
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
    val context = LocalContext.current
    val isEdit = postId != null
    var text by rememberSaveable { mutableStateOf("") }
    var loaded by rememberSaveable { mutableStateOf(!isEdit) }
    var topicMenu by remember { mutableStateOf(false) }
    val focus = remember { FocusRequester() }

    var newImage by remember { mutableStateOf<ByteArray?>(null) }   // gambar baru yang dipilih
    var removeOld by rememberSaveable { mutableStateOf(false) }     // gambar lama dihapus (mode ubah)
    var imageError by remember { mutableStateOf<String?>(null) }
    val oldImage = state.detail?.takeIf { isEdit && it.id == postId }?.imageUrl

    // Pilih dari galeri (Photo Picker, tanpa izin penyimpanan)
    val gallery = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            val bytes = ImageUtil.fromUri(context, uri)
            if (bytes != null) {
                newImage = bytes; removeOld = false; imageError = null
            } else imageError = "Gambar tidak dapat dibaca"
        }
    }
    // Ambil foto dari kamera
    val camera = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { bmp ->
        if (bmp != null) {
            newImage = ImageUtil.fromBitmap(bmp); removeOld = false; imageError = null
        }
    }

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
    val error = imageError ?: state.formError ?: if (overLimit) Validators.postError(text) else null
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
                        onClick = { vm.save(postId, text, newImage, removeOld && newImage == null) },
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
                        else Text(if (isEdit) "Simpan" else "Posting", fontWeight = FontWeight.SemiBold)
                    }
                }
            )
        }
    ) { pad ->
        Column(Modifier.padding(pad).fillMaxSize().imePadding()) {

            // ----- Avatar + isi + pratinjau gambar -----
            Row(
                Modifier.weight(1f).padding(horizontal = 16.dp),
                verticalAlignment = Alignment.Top
            ) {
                InitialAvatar(state.me?.nama ?: "?", size = 44, photoUrl = state.me?.photoUrl)
                Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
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
                        modifier = Modifier.fillMaxWidth().heightIn(min = 120.dp).focusRequester(focus)
                    )

                    // Pratinjau gambar: baru dipilih, atau gambar lama (mode ubah)
                    val previewBytes = newImage
                    if (previewBytes != null) {
                        val bitmap = remember(previewBytes) {
                            BitmapFactory.decodeByteArray(previewBytes, 0, previewBytes.size)?.asImageBitmap()
                        }
                        if (bitmap != null) {
                            ImagePreview(onRemove = { newImage = null }) {
                                Image(
                                    bitmap = bitmap,
                                    contentDescription = "Pratinjau gambar",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxWidth().heightIn(max = 320.dp)
                                )
                            }
                        }
                    } else if (oldImage != null && !removeOld) {
                        ImagePreview(onRemove = { removeOld = true }) {
                            AsyncImage(
                                model = MediaUrl.of(oldImage),
                                contentDescription = "Gambar post",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxWidth().heightIn(max = 320.dp)
                            )
                        }
                    }
                }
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

            // ----- Bilah alat: Galeri, Kamera, #, penghitung kata -----
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val tint = MaterialTheme.colorScheme.primary
                IconButton(
                    onClick = {
                        gallery.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    enabled = loaded
                ) { Icon(Icons.Outlined.Image, contentDescription = "Pilih gambar dari galeri", tint = tint) }

                IconButton(onClick = { camera.launch(null) }, enabled = loaded) {
                    Icon(Icons.Outlined.PhotoCamera, contentDescription = "Ambil foto", tint = tint)
                }

                // Tombol # : pilih topik untuk ditambahkan sebagai hashtag
                Box {
                    IconButton(onClick = { topicMenu = true }, enabled = loaded) {
                        Icon(Icons.Filled.Tag, contentDescription = "Tambah hashtag", tint = tint)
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

// ===== Bingkai pratinjau gambar dengan tombol X di pojok kanan atas =====
@Composable
private fun ImagePreview(onRemove: () -> Unit, content: @Composable () -> Unit) {
    Box(
        Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 8.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
    ) {
        content()
        IconButton(
            onClick = onRemove,
            modifier = Modifier.align(Alignment.TopEnd).padding(6.dp).size(32.dp)
                .clip(CircleShape).background(Color.Black.copy(alpha = 0.6f))
        ) {
            Icon(Icons.Filled.Close, contentDescription = "Hapus gambar", tint = Color.White, modifier = Modifier.size(18.dp))
        }
    }
}
// ===== AKHIR FILE =====