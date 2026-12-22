/*
 * File    : TimeFormat.kt
 * Package : com.example.projectakhir.util
 * Fungsi  : Mengubah waktu dari/ke server (format ISO, UTC) dan menampilkannya.
 * Isi     : parse()    -> teks ISO dari server menjadi milidetik
 *           toIso()    -> milidetik menjadi teks ISO untuk dikirim ke server
 *           relative() -> "Baru saja", "5 menit lalu", ... (post, komentar)
 *           due()      -> "Hari ini, 23:59", "Besok, 10:00", ... (tenggat tugas)
 */
package com.example.projectakhir.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

object TimeFormat {

    // Format waktu server, contoh: 2026-12-20T08:34:53.562Z
    private val iso = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }
    private val indo = Locale("id", "ID")
    private val dateOnly = SimpleDateFormat("d MMM yyyy", indo)
    private val timeOnly = SimpleDateFormat("HH:mm", indo)
    private val dayDateTime = SimpleDateFormat("EEE, d MMM yyyy • HH:mm", indo)

    fun parse(text: String): Long? = try { iso.parse(text)?.time } catch (e: Exception) { null }

    fun toIso(millis: Long): String = iso.format(Date(millis))

    fun relative(text: String, now: Long = System.currentTimeMillis()): String {
        val time = parse(text) ?: return ""
        val seconds = (now - time) / 1000
        return when {
            seconds < 60 -> "Baru saja"
            seconds < 3600 -> "${seconds / 60} menit lalu"
            seconds < 86400 -> "${seconds / 3600} jam lalu"
            seconds < 7 * 86400 -> "${seconds / 86400} hari lalu"
            else -> dateOnly.format(Date(time))
        }
    }

    // Awal hari (00:00 jam lokal) untuk menghitung selisih hari
    private fun startOfDay(millis: Long): Long = Calendar.getInstance().apply {
        timeInMillis = millis
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis

    fun due(millis: Long, now: Long = System.currentTimeMillis()): String {
        val days = ((startOfDay(millis) - startOfDay(now)) / 86_400_000L).toInt()
        val time = timeOnly.format(Date(millis))
        return when (days) {
            0 -> "Hari ini, $time"
            1 -> "Besok, $time"
            -1 -> "Kemarin, $time"
            else -> dayDateTime.format(Date(millis))
        }
    }
}