/*
 * File    : PhotoStore.kt
 * Package : com.example.projectakhir.util
 * Fungsi  : Menyimpan dan membaca foto profil sendiri sebagai file lokal
 *           di penyimpanan internal aplikasi (folder files/photos).
 * Isi     : save()  -> tulis file JPEG, file lama dihapus
 *           model() -> sumber gambar untuk AsyncImage: file lokal jika ada,
 *                      jika tidak ada diambil dari server
 */
package com.example.projectakhir.util

import android.content.Context
import java.io.File

object PhotoStore {

    private fun folder(context: Context) = File(context.filesDir, "photos").apply { mkdirs() }

    // Nama file lokal sama dengan nama file di server
    private fun fileOf(context: Context, photoUrl: String) =
        File(folder(context), photoUrl.substringAfterLast('/'))

    fun save(context: Context, photoUrl: String, jpeg: ByteArray) {
        folder(context).listFiles()?.forEach { it.delete() }
        fileOf(context, photoUrl).writeBytes(jpeg)
    }

    fun model(context: Context, photoUrl: String): Any {
        val file = fileOf(context, photoUrl)
        return if (file.exists()) file else MediaUrl.of(photoUrl)
    }
}
// ===== AKHIR FILE =====