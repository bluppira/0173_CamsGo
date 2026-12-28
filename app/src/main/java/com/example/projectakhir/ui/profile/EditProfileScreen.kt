/*
 * File    : EditProfileScreen.kt
 * Package : com.example.projectakhir.ui.profile
 * Fungsi  : Halaman Edit Profil (REQ-PROF-1).
 * Isi     : Foto profil (ketuk untuk memilih dari galeri), nama lengkap dan email (terkunci, dari email kampus),
 *           kolom nama panggilan (@), kolom bio dengan penghitung karakter,
 *           pesan error, dan tombol Simpan.
 */
package com.example.projectakhir.ui.profile

import android.graphics.BitmapFactory
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.projectakhir.ui.home.InitialAvatar
import com.example.projectakhir.util.ImageUtil

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileScreen(
    onBack: () -> Unit,
    onDone: () -> Unit,
    vm: EditProfileViewModel = viewModel()
) {
    val state by vm.state.collectAsStateWithLifecycle()
    val me = state.me

    var nickname by rememberSaveable { mutableStateOf("") }
    var bio by rememberSaveable { mutableStateOf("") }
    var filled by rememberSaveable { mutableStateOf(false) }

    // Foto baru dari galeri (diunggah saat Simpan ditekan)
    val context = LocalContext.current
    var photo by remember { mutableStateOf<ByteArray?>(null) }
    var photoError by remember { mutableStateOf<String?>(null) }
    val gallery = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            val bytes = ImageUtil.fromUri(context, uri)
            if (bytes != null) photo = bytes
            photoError = if (bytes == null) "Gambar tidak dapat dibaca" else null
        }
    }
    val pickPhoto = {
        gallery.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
    }

    // Isi kolom dengan data lama sekali saja
    LaunchedEffect(me) {
        if (!filled && me != null) {
            nickname = me.nickname.orEmpty()
            bio = me.bio.orEmpty()
            filled = true
        }
    }
    // Setelah tersimpan, kembali ke Profil
    LaunchedEffect(state.saved) { if (state.saved) onDone() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Edit Profil") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        }
    ) { pad ->
        if (me == null) {
            Box(Modifier.fillMaxSize().padding(pad), contentAlignment = Alignment.Center) {
                val err = state.error
                if (err != null) Text(err, color = MaterialTheme.colorScheme.error)
                else CircularProgressIndicator()
            }
            return@Scaffold
        }

        Column(
            Modifier.padding(pad).fillMaxSize().imePadding()
                .verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                val bitmap = remember(photo) {
                    photo?.let { BitmapFactory.decodeByteArray(it, 0, it.size)?.asImageBitmap() }
                }
                Box(Modifier.size(96.dp).clip(CircleShape).clickable { pickPhoto() }) {
                    if (bitmap != null) Image(
                        bitmap = bitmap,
                        contentDescription = "Foto baru",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    else InitialAvatar(me.nama, size = 96, photoUrl = me.photoUrl)
                }
                TextButton(onClick = { pickPhoto() }) { Text("Ganti foto") }
                photoError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            }

            // Terkunci: diambil dari email kampus
            OutlinedTextField(
                value = me.nama,
                onValueChange = {},
                label = { Text("Nama lengkap") },
                enabled = false,
                supportingText = { Text("Diambil dari email kampus, tidak dapat diubah") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = me.email,
                onValueChange = {},
                label = { Text("Email kampus") },
                enabled = false,
                modifier = Modifier.fillMaxWidth()
            )

            // Bisa diubah
            OutlinedTextField(
                value = nickname,
                onValueChange = {
                    nickname = it.lowercase().replace(" ", "")
                    vm.clearError()
                },
                label = { Text("Nama panggilan") },
                prefix = { Text("@") },
                singleLine = true,
                isError = nickname.isNotEmpty() && nicknameError(nickname) != null,
                supportingText = {
                    Text(nicknameError(nickname).takeIf { nickname.isNotEmpty() }
                        ?: "Huruf kecil, angka, dan titik. Dipakai untuk @sebut di komentar.")
                },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = bio,
                onValueChange = {
                    if (it.length <= MAX_BIO) bio = it
                    vm.clearError()
                },
                label = { Text("Bio") },
                placeholder = { Text("Ceritakan sedikit tentang dirimu") },
                minLines = 3,
                maxLines = 5,
                supportingText = { Text("${bio.length}/$MAX_BIO") },
                modifier = Modifier.fillMaxWidth()
            )

            state.error?.let {
                Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }

            Button(
                onClick = { vm.save(nickname, bio, photo) },
                enabled = !state.saving,
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                if (state.saving) CircularProgressIndicator(
                    Modifier.size(20.dp), strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.onPrimary
                )
                else Text("Simpan")
            }
        }
    }
}
// ===== AKHIR FILE =====