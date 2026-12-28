/*
 * ============================================================
 *  File    : Validators.kt
 *  Package : com.example.projectakhir.util
 *  Fungsi  : Kumpulan aturan validasi input yang dipakai bersama
 *            oleh beberapa layar (login, aktivasi akun, buat post,
 *            dan to do list), supaya aturannya hanya ditulis sekali.
 *
 *  Isi:
 *   - emailError()    : cek email kampus (@umy.ac.id sesuai SRS, termasuk
 *                       email mahasiswa @mail.umy.ac.id), tanpa simbol selain
 *                       titik sebelum @
 *   - passwordError() : cek password hanya huruf dan angka, 6–64 karakter
 *   - wordCount()     : menghitung jumlah kata dalam teks
 *   - postError()     : cek isi post tidak kosong dan maksimal 500 kata
 *   - dueError()      : cek tenggat to do tidak boleh waktu yang sudah lewat
 *   - todoTitleError(): cek judul to do wajib, maks. 100 karakter, tanpa simbol
 *                       (hanya huruf, angka, spasi, dan tanda . , - ( ))
 *
 *  Semua fungsi mengembalikan pesan error (String) jika tidak valid,
 *  atau null jika valid.
 *
 *  Dipakai oleh: AuthViewModel, LoginScreen, CreatePostScreen,
 *                TodoViewModel, TodoFormScreen
 * ============================================================
 */
package com.example.projectakhir.util

object Validators {

    // ----- Konstanta -----
    const val DOMAIN = "umy.ac.id"        // domain email kampus yang diizinkan
    const val MAX_POST_WORDS = 500        // batas jumlah kata dalam satu post

    // ----- Pola (regex) -----
    // Email: sebelum @ hanya huruf kecil/angka, boleh dipisah titik
    // (titik tidak boleh di awal, di akhir, atau dobel)
    private val EMAIL = Regex("^[a-z0-9]+(\\.[a-z0-9]+)*@(mail\\.)?umy\\.ac\\.id$")

    // Password: hanya huruf (besar/kecil) dan angka
    private val PASSWORD = Regex("^[A-Za-z0-9]+$")

    // Judul to do: huruf, angka, spasi, dan tanda baca dasar . , - ( )
    private val TODO_TITLE = Regex("^[\\p{L}\\p{N} .,()\\-]+$")
    private val HAS_LETTER_OR_DIGIT = Regex("[\\p{L}\\p{N}]")
    const val MAX_TODO_TITLE = 100

    // ----- Validasi email -----
    fun emailError(input: String): String? {
        val e = input.trim().lowercase()
        return when {
            e.isEmpty() -> "Email wajib diisi"
            !e.endsWith("@$DOMAIN") && !e.endsWith("@mail.$DOMAIN") -> "Gunakan email kampus (@$DOMAIN)"
            !EMAIL.matches(e) -> "Sebelum @ hanya boleh huruf, angka, dan titik"
            else -> null
        }
    }

    // ----- Validasi password -----
    fun passwordError(p: String): String? = when {
        p.isEmpty() -> "Password wajib diisi"
        !PASSWORD.matches(p) -> "Password hanya boleh huruf dan angka"
        p.length < 6 -> "Password minimal 6 karakter"
        p.length > 64 -> "Password maksimal 64 karakter"
        else -> null
    }

    // ----- Hitung kata (dipisah spasi atau baris baru) -----
    fun wordCount(text: String): Int =
        text.trim().split(Regex("\\s+")).count { it.isNotEmpty() }

    // ----- Validasi isi post -----
    fun postError(text: String): String? {
        val words = wordCount(text)
        return when {
            words == 0 -> "Post tidak boleh kosong"
            words > MAX_POST_WORDS -> "Post maksimal $MAX_POST_WORDS kata (sekarang $words)"
            else -> null
        }
    }

    // ----- Validasi tenggat to do (harus di masa depan, real time) -----
    // dueMillis : waktu tenggat dalam milidetik
    // now       : waktu sekarang (default jam perangkat saat ini)
    fun dueError(dueMillis: Long?, now: Long = System.currentTimeMillis()): String? = when {
        dueMillis == null -> "Tenggat wajib diisi"
        dueMillis <= now -> "Tenggat tidak boleh waktu yang sudah lewat"
        else -> null
    }

    // ----- Validasi judul to do (tanpa simbol) -----
    fun todoTitleError(title: String): String? {
        val t = title.trim()
        return when {
            t.isEmpty() -> "Judul tugas wajib diisi"
            t.length > MAX_TODO_TITLE -> "Judul maksimal $MAX_TODO_TITLE karakter"
            !TODO_TITLE.matches(t) -> "Judul hanya boleh huruf, angka, spasi, dan tanda . , - ( )"
            !HAS_LETTER_OR_DIGIT.containsMatchIn(t) -> "Judul harus berisi huruf atau angka"
            else -> null
        }
    }
}
// ===== AKHIR FILE =====