/*
 * File    : ReportDialog.kt
 * Package : com.example.projectakhir.ui.components
 * Fungsi  : Komponen bersama untuk melaporkan konten dan pesan singkat.
 * Isi     : ReportDialog -> pilih alasan laporan, lalu kirim ke admin
 *           InfoToast    -> menampilkan pesan berhasil/gagal sekali saja
 */
package com.example.projectakhir.ui.components

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext

private val reasons = listOf("Spam", "Kasar atau ujaran kebencian", "Informasi palsu", "Konten tidak pantas")

@Composable
fun ReportDialog(target: String, onSend: (String) -> Unit, onDismiss: () -> Unit) {
    var selected by remember { mutableStateOf(reasons.first()) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Laporkan $target?") },
        text = {
            Column {
                Text("Laporan akan dikirim ke admin.")
                reasons.forEach { reason ->
                    Row(
                        Modifier.fillMaxWidth().clickable { selected = reason },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = selected == reason, onClick = { selected = reason })
                        Text(reason)
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = { onSend(selected) }) { Text("Laporkan") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}

@Composable
fun InfoToast(message: String?, onShown: () -> Unit) {
    val context = LocalContext.current
    LaunchedEffect(message) {
        if (message != null) {
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
            onShown()
        }
    }
}
// ===== AKHIR FILE =====