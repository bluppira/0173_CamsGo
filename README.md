# CamsGo (CampusGo)

Aplikasi Android media sosial khusus masyarakat kampus UMY. Pengguna masuk dengan email kampus (@mail.umy.ac.id), membuat post dengan hashtag, berkomentar, mengobrol di channel mata kuliah, menerima notifikasi, dan mencatat tugas pribadi di To Do List.

Project Akhir Pengembangan Aplikasi Mobile 2026, Kelas C
Safira Dwi Khairunisa (20240140173)

- Repository mobile: https://github.com/bluppira/0173_CamsGo
- Repository API: https://github.com/bluppira/0173_API_CamsGo

## 1. Teknologi

| Bagian | Teknologi |
|---|---|
| Bahasa | Kotlin |
| UI | Jetpack Compose, Material 3 |
| Navigasi | Navigation Compose (bottom navigation 4 tab + layar detail) |
| Arsitektur | MVVM (ViewModel + StateFlow + Repository) |
| Jaringan | Retrofit, OkHttp, Gson |
| Penyimpanan lokal | DataStore (access token dan refresh token). Room tidak digunakan |
| Backend | Node.js + Express (repository terpisah) |
| Database | PostgreSQL (Neon Cloud) |

## 2. Struktur Folder

```
app/src/main/java/com/example/projectakhir
├── data
│   ├── local          # TokenStore (DataStore)
│   ├── remote         # ApiClient, ApiService, model JSON (Auth, Post, Todo, Notification, Profile)
│   └── repository     # BaseRepository (refresh token otomatis), Auth, Post, Todo, Notification, User
├── navigation         # AppNavigation (Navigation Compose)
├── ui
│   ├── auth           # LoginScreen (Masuk + Aktivasi Akun), AuthViewModel
│   ├── components     # komponen bersama
│   ├── home           # Beranda + cari, Buat/Ubah Post, Detail Post + komentar
│   ├── main           # MainScreen (top bar + lencana notifikasi + bottom navigation)
│   ├── message        # Channel mata kuliah
│   ├── notification   # Daftar notifikasi
│   ├── profile        # Profil sendiri, Ubah Profil, profil pengguna lain
│   ├── settings       # Pengaturan dan logout
│   ├── todo           # To Do List dan form tugas
│   └── theme
├── util               # Validators, TimeFormat
└── MainActivity.kt
```

## 3. Status Fitur

| No | Fitur | Status |
|---|---|---|
| 1 | Aktivasi akun dan login email kampus (JWT + refresh token otomatis) | ✅ Selesai |
| 2 | Logout dengan dialog konfirmasi (refresh token dicabut di server) | ✅ Selesai |
| 3 | Otorisasi peran: mahasiswa, dosen, admin | 🟡 Lencana peran, admin dapat menghapus post/komentar. Panel admin dan pengumuman dosen belum |
| 4 | Post (CRUDS) + pencarian kata kunci, #hashtag, dan nama + like | 🟡 Post teks selesai, lampiran gambar belum |
| 5 | Komentar (CRUDS) + balas dengan @nickname | ✅ Selesai |
| 6 | Message channel mata kuliah (CRUDS, polling 3–5 detik) | ⬜ Belum |
| 7 | Notifikasi (CRUDS): lencana belum dibaca, cari, filter tipe, tandai terbaca, hapus | 🟡 Selesai, pengaturan izinkan notifikasi belum |
| 8 | To Do List (CRUDS): cari, filter, tandai selesai, tenggat tidak boleh lewat | ✅ Selesai |
| 9 | Profil: lihat, ubah nama panggilan dan bio, lihat profil pengguna lain | 🟡 Ganti password dan foto profil belum |
| 10 | Panel admin (pengguna dan channel) | ⬜ Belum |

Keterangan: ✅ selesai, 🟡 sebagian, ⬜ belum.

## 4. Validasi Input

- Email: hanya `@mail.umy.ac.id`, sebelum @ hanya huruf kecil, angka, dan titik.
- Password: hanya huruf dan angka, 6–64 karakter.
- Nama lengkap diambil otomatis dari email kampus dan tidak dapat diubah.
- Post dan komentar: tidak boleh kosong, maksimal 500 kata.
- To Do: judul wajib (maks. 100 karakter), tenggat tidak boleh waktu yang sudah lewat.
- Nama panggilan: 3–30 karakter, huruf kecil/angka/titik, tidak boleh sama dengan pengguna lain. Bio maksimal 160 karakter.

## 5. Cara Menjalankan

1. Jalankan backend dari repository API (lihat README di https://github.com/bluppira/0173_API_CamsGo).
2. Nyalakan emulator, lalu jalankan `adb reverse tcp:3000 tcp:3000` (ulangi setiap emulator dinyalakan ulang).
3. Buka proyek ini di Android Studio, lalu Run. Aplikasi memanggil API di `http://127.0.0.1:3000/`.

## 6. Progress Mingguan

Linimasa berikut disusun dari riwayat git commit.

### Pertemuan … (20 November 2026)
- **Inisialisasi proyek** (`ef35256`): proyek Android Jetpack Compose.
- **Setup dependensi** (`82eeb2d`): Retrofit, DataStore, dan Navigation Compose.
- **Lapisan data autentikasi** (`9d68a31`, `50f97f3`, `17f9769`, `05baa81`): model DTO, ApiService, ApiClient, dan AuthRepository.
- **Navigasi dan state** (`03a3916`, `02288a2`): AppNavigation dan AuthViewModel.
- **Layar awal** (`8c3cbda`, `c671dea`): HomeScreen dan LoginScreen.

### Pertemuan … (17 Desember 2026)
- **Aktivasi akun menggantikan register dan OTP** (`481bc60`, `5520ed1`, `4173672`, `46eefeb`, `40bb3fc`, `83a8401`, `0014af3`, `b09219d`): endpoint aktivasi, lalu ApiService, model, AuthViewModel, AuthRepository, dan LoginScreen dua tab (Masuk dan Aktivasi Akun).
- **Navigasi dan Beranda** (`8111b25`, `ca473a4`, `19a4dd9`): rute buat post dan detail post, integrasi AppNavigation di MainActivity, HomeScreen dengan PostCard.
- **Konfigurasi** (`e590746`): izin internet dan dependensi material icons.

### Pertemuan … (20 Desember 2026)
- **Validasi** (`5e08d3f`, `901d0c2`): email kampus tanpa simbol, password huruf dan angka, nama diambil dari email.
- **Pemisahan repository** (`7b01685`): backend dipindahkan ke repository 0173_API_CamsGo.
- **Kerangka layar utama** (`69af810`, `9941c83`, `483f0fe`, `7d39545`, `975ae28`): TokenStore, MainScreen dengan bottom navigation, layar Buat Post, Detail Post, Pengaturan, Notifikasi, Message, dan Profil.
- **Logout** (`701f500`, `b55e85a`): refresh token dicabut di server dan dialog konfirmasi logout.
- **README dan utilitas** (`56473f9`, `a489efb`, `fc1d254`): README awal, Validators dan TimeFormat di package util.
- **Koneksi emulator** (`d2ae18a`): BASE_URL `127.0.0.1` dengan adb reverse.

### Pertemuan … (22 Desember 2026)
- **Perbaikan aktivasi akun** (`5eba61f`): form email, password, dan konfirmasi password.
- **Post tersambung API** (`319657f`): model dan endpoint post, data pengguna, refresh token otomatis, filter post milik sendiri.
- **Desain ulang Beranda** (`905ca44`): kolom cari di atas feed, kartu post dengan lencana peran, menu ubah/hapus.
- **Profil** (`789dedd`): data diri, menu Pengaturan di titik tiga, dan daftar Post Saya.

### Pertemuan … (23 Desember 2026)
- **Komentar** (`816bab0`): tambah, ubah, hapus, cari, dan balas komentar dengan @nickname.
- **Form post** (`f010423`): tombol Posting berbentuk kapsul, pilih hashtag, dan penghitung kata lingkaran.
- **To Do List** (`8f48027`): daftar, cari, filter, tambah, ubah, hapus, tandai selesai, dan validasi tenggat.
- **Notifikasi** (`2d012fd`): daftar, cari, filter tipe, tandai terbaca, dan hapus.
- **Profil** (`37c31d7`): halaman profil pengguna lain dan ubah nama panggilan/bio.
- **Integrasi** (`84450f4`): endpoint baru, lencana jumlah notifikasi di ikon lonceng, dan navigasi fitur baru.
