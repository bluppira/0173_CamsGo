/*
 * File    : WelcomeScreen.kt
 * Package : com.example.projectakhir.ui.welcome
 * Fungsi  : Welcome Screen, tampil saat aplikasi dibuka dan pengguna belum login.
 * Isi     : Logo, nama aplikasi, penjelasan singkat, dan tombol ke Login.
 */
package com.example.projectakhir.ui.welcome

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

@Composable
fun WelcomeScreen(onLogin: () -> Unit) {
    Column(
        Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.weight(1f))
        Box(
            Modifier.size(112.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Filled.School,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.size(56.dp)
            )
        }
        Spacer(Modifier.height(24.dp))
        Text(
            "CamsGo",
            style = MaterialTheme.typography.displaySmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(Modifier.height(8.dp))
        Text(
            "Media sosial khusus masyarakat kampus UMY. Berbagi post, mengobrol di channel mata kuliah, dan mencatat tugas.",
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.weight(1f))
        Button(onClick = onLogin, modifier = Modifier.fillMaxWidth().height(50.dp)) { Text("Login") }
        Spacer(Modifier.height(12.dp))
        Text("Gunakan email kampus UMY", style = MaterialTheme.typography.bodySmall)
    }
}
// ===== AKHIR FILE =====