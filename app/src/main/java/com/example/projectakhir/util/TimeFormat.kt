/*
 * File    : TimeFormat.kt
 * Package : com.example.projectakhir.util
 * Fungsi  : Mengubah waktu dari server (format ISO, UTC) menjadi teks
 *           yang mudah dibaca, misalnya "5 menit lalu".
 * Isi     : relative() -> "Baru saja", "x menit lalu", "x jam lalu",
 *           "x hari lalu", atau tanggal ("20 Des 2026") jika lebih dari seminggu.
 */
package com.example.projectakhir.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

object TimeFormat {

    // Format waktu dari server, contoh: 2026-12-20T08:34:53.562Z
    private val parser = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }
    private val dateOnly = SimpleDateFormat("d MMM yyyy", Locale("id", "ID"))

    fun relative(iso: String, now: Long = System.currentTimeMillis()): String {
        val time = try { parser.parse(iso)?.time } catch (e: Exception) { null } ?: return ""
        val seconds = (now - time) / 1000
        return when {
            seconds < 60 -> "Baru saja"
            seconds < 3600 -> "${seconds / 60} menit lalu"
            seconds < 86400 -> "${seconds / 3600} jam lalu"
            seconds < 7 * 86400 -> "${seconds / 86400} hari lalu"
            else -> dateOnly.format(Date(time))
        }
    }
}