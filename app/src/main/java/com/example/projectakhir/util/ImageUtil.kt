/*
 * File    : ImageUtil.kt
 * Package : com.example.projectakhir.util
 * Fungsi  : Bantuan gambar lampiran post.
 * Isi     : MediaUrl.of()         -> ubah path dari server ("/uploads/...") menjadi
 *                                    alamat lengkap untuk ditampilkan
 *           ImageUtil.fromUri()    -> baca gambar dari galeri, lalu perkecil
 *           ImageUtil.fromBitmap() -> ubah foto kamera menjadi JPEG
 *           Semua gambar diperkecil (sisi terpanjang maks. 1280 px) dan
 *           dijadikan JPEG agar unggahan ringan.
 */
package com.example.projectakhir.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import java.io.ByteArrayOutputStream

object MediaUrl {
    // Sama dengan BASE_URL di ApiClient, tanpa garis miring di akhir
    private const val SERVER = "http://127.0.0.1:3000"

    fun of(path: String): String =
        if (path.startsWith("http")) path else SERVER + (if (path.startsWith("/")) path else "/$path")
}

object ImageUtil {
    private const val MAX_SIDE = 1280
    private const val QUALITY = 85

    // Gambar dari galeri (content://...)
    fun fromUri(context: Context, uri: Uri): ByteArray? = try {
        val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
        bytes?.let { BitmapFactory.decodeByteArray(it, 0, it.size) }?.let { fromBitmap(it) }
    } catch (e: Exception) {
        null
    }

    // Foto dari kamera atau bitmap lain
    fun fromBitmap(bitmap: Bitmap): ByteArray {
        val scale = minOf(1f, MAX_SIDE.toFloat() / maxOf(bitmap.width, bitmap.height))
        val resized = if (scale < 1f)
            Bitmap.createScaledBitmap(bitmap, (bitmap.width * scale).toInt(), (bitmap.height * scale).toInt(), true)
        else bitmap
        return ByteArrayOutputStream().use { out ->
            resized.compress(Bitmap.CompressFormat.JPEG, QUALITY, out)
            out.toByteArray()
        }
    }
}
// ===== AKHIR FILE =====