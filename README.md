# CamsGo (CampusGo)

Aplikasi Android media sosial khusus masyarakat kampus UMY. Pengguna masuk dengan email kampus, membuat post dengan gambar dan hashtag, berkomentar, mengobrol di channel mata kuliah, menerima notifikasi, dan mencatat tugas pribadi di To Do List.

**Project Akhir Pengembangan Aplikasi Mobile 2026, Kelas C**
Safira Dwi Khairunisa (20240140173)

- Repository Mobile: https://github.com/bluppira/0173_CamsGo
- Repository API: https://github.com/bluppira/0173_API_CamsGo

## 1. Teknologi

| Bagian | Teknologi |
|---|---|
| Bahasa | Kotlin |
| UI | Jetpack Compose, Material 3 |
| Navigasi | Navigation Compose |
| Arsitektur | MVVM (ViewModel + StateFlow + Repository) |
| Jaringan | Retrofit, OkHttp, Gson |
| Gambar | Coil |
| Penyimpanan lokal | DataStore (token dan pengaturan notifikasi) dan file internal (foto profil). Room tidak digunakan |
| Backend | Node.js + Express (repository terpisah) |
| Database | PostgreSQL (Neon Cloud) |
| Versi Android | Minimal Android 8.0 (API 26) |

## 2. Struktur Folder

```
app/src/main/java/com/example/projectakhir
├── data
│   ├── local          # TokenStore (DataStore)
│   ├── remote         # ApiClient, ApiService, dan model JSON
│   └── repository     # BaseRepository (refresh token otomatis), Auth, User, Post, Todo, Notification, Channel, Admin
├── navigation         # AppNavigation (Navigation Compose)
├── ui
│   ├── admin          # Panel Admin: pengguna, channel, dan anggota
│   ├── auth           # Login dan Aktivasi Akun
│   ├── components     # komponen bersama (dialog laporan, dll.)
│   ├── home           # Beranda, buat/ubah post, detail post + komentar
│   ├── main           # bilah atas, lencana notifikasi, dan menu bawah
│   ├── message        # daftar channel dan chat
│   ├── notification   # daftar notifikasi
│   ├── profile        # profil sendiri, Edit Profil, profil pengguna lain
│   ├── settings       # Pengaturan, ganti password, dan logout
│   ├── theme
│   ├── todo           # To Do List, detail, dan form tugas
│   └── welcome        # Welcome Screen
├── util               # Validators, TimeFormat, ImageUtil, PhotoStore
└── MainActivity.kt
```

## 3. Status Fitur

| No | Fitur | Status |
|---|---|---|
| 1 | Autentikasi: aktivasi akun (register), login, logout, access token dan refresh token (JWT) | ✅ Selesai |
| 2 | Otorisasi peran: mahasiswa, dosen, dan admin | ✅ Selesai |
| 3 | Post (CRUDS): teks, gambar, hashtag, like, cari kata kunci/#hashtag/nama | ✅ Selesai |
| 4 | Komentar (CRUDS): tambah, lihat, ubah, hapus, cari, dan balas | ✅ Selesai |
| 5 | To Do List (CRUDS): tenggat, mata kuliah, tandai selesai, filter, dan cari | ✅ Selesai |
| 6 | Channel mata kuliah (CRUDS) dan pengaturan anggota oleh admin | ✅ Selesai |
| 7 | Pesan channel (CRUDS): kirim, lihat, ubah, hapus, cari, dan kirim ulang saat gagal | ✅ Selesai |
| 8 | Pengumuman mata kuliah oleh dosen pengampu | ✅ Selesai |
| 9 | Notifikasi: lencana belum dibaca, tandai terbaca, cari, filter, hapus, dan izin notifikasi | ✅ Selesai |
| 10 | Profile: nama panggilan, bio, foto, ganti password, dan profil pengguna lain | ✅ Selesai |
| 11 | Panel Admin: lihat, cari, dan nonaktifkan pengguna; hapus konten yang melanggar | ✅ Selesai |
| 12 | Laporkan post, komentar, atau pesan ke admin | ✅ Selesai |
| 13 | Simpan dan baca file lokal (foto profil) | ✅ Selesai |

Keterangan: ✅ sudah diimplementasikan, 🟡 sebagian, ⬜ belum.

## 4. Progress Mingguan (Weekly Progress)

Berikut linimasa pengembangan CamsGo berdasarkan riwayat git commit. Hanya minggu yang memiliki commit yang dicantumkan.

### 📅 Minggu 1 (20 November 2026)

- **Inisialisasi & Setup Proyek** (`ef35256`, `82eeb2d`): Proyek Android Jetpack Compose serta dependensi Retrofit, DataStore, dan Navigation Compose.
- **Lapisan Data Autentikasi** (`9d68a31`, `50f97f3`, `17f9769`, `05baa81`): Model DTO, ApiService, ApiClient, dan AuthRepository.
- **Navigasi & State** (`03a3916`, `02288a2`): AppNavigation dan AuthViewModel.
- **Layar Awal** (`8c3cbda`, `c671dea`): HomeScreen dan LoginScreen.

### 📅 Minggu 2 (17 Desember 2026 - 20 Desember 2026)

- **Endpoint Aktivasi Akun** (`481bc60`, `5520ed1`, `4173672`): Aktivasi akun menggantikan alur register dan OTP, saat backend masih berada di repository ini.
- **Aktivasi Akun di Aplikasi** (`46eefeb`, `40bb3fc`, `83a8401`, `0014af3`, `b09219d`, `901d0c2`): ApiService, model, ViewModel, Repository, dan LoginScreen dua tab; nama diambil dari email kampus.
- **Navigasi & Beranda** (`8111b25`, `ca473a4`, `19a4dd9`): Rute buat post dan detail post, integrasi di MainActivity, serta kartu post.
- **Kerangka Layar Utama** (`69af810`, `9941c83`, `483f0fe`, `7d39545`, `975ae28`): TokenStore, MainScreen, serta layar Buat Post, Detail Post, Pengaturan, Notifikasi, Message, dan Profil.
- **Logout** (`701f500`, `b55e85a`): Refresh token dicabut di server dan dialog konfirmasi logout.
- **Validasi & Utilitas** (`5e08d3f`, `a489efb`, `fc1d254`): Validator email, password, jumlah kata, dan tanggal, serta format waktu.
- **Konfigurasi & Dokumentasi** (`e590746`, `7b01685`, `d2ae18a`, `56473f9`): Izin internet, pemisahan backend ke repository API, koneksi emulator, dan README awal.

### 📅 Minggu 3 (22 Desember 2026 - 27 Desember 2026)

- **Post** (`319657f`, `905ca44`, `f010423`): Post tersambung ke API, desain ulang Beranda, pencarian, serta form post dengan pilihan hashtag dan penghitung kata.
- **Gambar Post** (`3192047`, `cd975e2`): Lampiran gambar dari galeri atau kamera yang diperkecil sebelum diunggah.
- **Komentar** (`816bab0`): Tambah, ubah, hapus, cari, dan balas komentar.
- **To Do List** (`8f48027`, `16cf935`, `c407a46`): CRUDS tugas, filter, tandai selesai, validasi judul, dan halaman Detail Tugas.
- **Notifikasi** (`2d012fd`, `84450f4`): Daftar, cari, filter, tandai terbaca, hapus, dan lencana jumlah belum dibaca.
- **Profil & Akun** (`5eba61f`, `789dedd`, `37c31d7`): Perbaikan form aktivasi, halaman Profil, Post Saya, edit profil, dan profil pengguna lain.
- **Dokumentasi** (`ad87169`): Pembaruan README.

### 📅 Minggu 4 (28 Desember 2026 - 29 Desember 2026)

- **Lapisan Data Fitur Baru** (`85786f3`): Model dan repository untuk channel dan admin, serta penyimpanan foto profil sebagai file lokal.
- **Message** (`b026633`): Chat channel mata kuliah, pengumuman dosen, cari pesan, dan kirim ulang saat koneksi gagal.
- **Panel Admin** (`5310fc4`, `b06f936`, `4c37628`): Kelola pengguna, channel, dan anggota, pintasan di bilah atas, serta saran pengguna saat menambah anggota.
- **Laporan & Foto Profil** (`8d23654`): Laporkan konten ke admin, ganti foto profil, dan perbaikan post dobel.
- **To Do & Notifikasi Channel** (`2d1d810`): Pilihan mata kuliah pada tugas dan notifikasi yang membuka channel.
- **Welcome Screen & Pengaturan** (`35177ec`): Welcome Screen, login otomatis, ganti password, dan izin notifikasi.
- **Penyesuaian dengan SRS** (`6a37047`, `41955bb`): Minimal Android 8.0 serta teks Login dan status tugas.
- **Penyempurnaan Tampilan** (`743a7e5`, `3ed0320`, `8ae0b69`): Tampilan feed, tombol buat post, nama akun dari email kampus, serta tampilan chat dan Profile.

## 5. Validasi Input

- Email: hanya email kampus `@umy.ac.id` (termasuk `@mail.umy.ac.id`). Sebelum @ hanya huruf kecil, angka, dan titik.
- Password: hanya huruf dan angka, 6–64 karakter. Ganti password memerlukan password lama.
- Post dan komentar: tidak boleh kosong, maksimal 500 kata.
- To Do: judul wajib (maksimal 100 karakter, tanpa simbol), tenggat wajib dan tidak boleh waktu yang sudah lewat.
- Nama panggilan: 3–30 karakter, huruf kecil, angka, dan titik, serta tidak boleh sama dengan pengguna lain. Bio maksimal 160 karakter.

## 6. Cara Menjalankan

1. Jalankan backend dari repository API (lihat README di https://github.com/bluppira/0173_API_CamsGo).
2. Nyalakan emulator, lalu jalankan `adb reverse tcp:3000 tcp:3000`. Ulangi setiap emulator dinyalakan ulang.
3. Buka proyek ini di Android Studio, tunggu Gradle Sync selesai, lalu tekan Run. Aplikasi memanggil API di `http://127.0.0.1:3000/`.
4. Akun baru dibuat lewat tab **Aktivasi Akun** dan berperan sebagai mahasiswa. Peran dosen dan admin diatur di database.