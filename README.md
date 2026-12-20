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
| Navigasi | Navigation Compose |
| Arsitektur | MVVM (ViewModel + StateFlow + Repository) |
| Jaringan | Retrofit, OkHttp, Gson |
| Penyimpanan lokal | DataStore (access token dan refresh token) |
| Backend | Node.js + Express (repository terpisah) |
| Database | PostgreSQL (Neon Cloud) |

## 2. Struktur Folder

```
app/src/main/java/com/example/projectakhir
├── data
│   ├── local        # TokenStore (DataStore)
│   ├── remote       # ApiClient, ApiService, Models
│   └── repository   # AuthRepository
├── navigation       # AppNavigation (Navigation Compose)
├── ui
│   ├── auth         # LoginScreen, AuthViewModel
│   ├── components   # komponen bersama
│   ├── home         # Beranda, Buat Post, Detail Post
│   ├── main         # MainScreen (top bar + bottom navigation)
│   ├── message      # Channel mata kuliah
│   ├── notification # Notifikasi
│   ├── profile      # Profil dan To Do List
│   ├── search       # Pencarian
│   ├── settings     # Pengaturan dan logout
│   └── theme
└── MainActivity.kt
```

## 3. Status Fitur

| No | Fitur | Status |
|---|---|---|
| 1 | Aktivasi akun dan login email kampus (JWT + refresh token) | 🟡 Login dan aktivasi berjalan, refresh otomatis belum |
| 2 | Logout dengan dialog konfirmasi | 🟡 Logout ada, dialog belum |
| 3 | Otorisasi peran: mahasiswa, dosen, admin | ⬜ Belum |
| 4 | Post (CRUDS) + pencarian hashtag | 🟡 Tampilan selesai, belum tersambung API |
| 5 | Komentar (CRUDS) | 🟡 Tampilan selesai, belum tersambung API |
| 6 | Message channel mata kuliah (CRUDS) | ⬜ Belum |
| 7 | Notifikasi (CRUDS) | ⬜ Belum |
| 8 | To Do List (CRUDS) | ⬜ Belum |
| 9 | Profil, ganti password, foto profil (file lokal) | ⬜ Belum |
| 10 | Panel admin | ⬜ Belum |

Keterangan: ✅ selesai, 🟡 sebagian, ⬜ belum.

## 4. Cara Menjalankan

1. Jalankan backend dari repository API (lihat README di https://github.com/bluppira/0173_API_CamsGo).
2. Untuk emulator, jalankan `adb reverse tcp:3000 tcp:3000`.
3. Buka proyek ini di Android Studio, lalu Run.

## 5. Progress Mingguan

Linimasa berikut disusun dari riwayat git commit.

### 20 November 2026
- **Inisialisasi proyek** (`ef35256`): proyek Android Jetpack Compose.
- **Setup dependensi** (`82eeb2d`): Retrofit, DataStore, dan Navigation Compose.
- **Lapisan data autentikasi** (`9d68a31`, `50f97f3`, `17f9769`, `05baa81`): model DTO, ApiService, ApiClient, dan AuthRepository.
- **Navigasi dan state** (`03a3916`, `02288a2`): AppNavigation dan AuthViewModel.
- **Layar awal** (`8c3cbda`, `c671dea`): HomeScreen dan LoginScreen.

### 17 Desember 2026
- **Aktivasi akun menggantikan register dan OTP** (`481bc60`, `5520ed1`, `4173672`, `46eefeb`, `40bb3fc`, `83a8401`, `0014af3`, `b09219d`): endpoint dan route aktivasi di backend, lalu ApiService, model, AuthViewModel, AuthRepository, dan LoginScreen dua tab di Android.
- **Navigasi dan Beranda** (`8111b25`, `ca473a4`, `19a4dd9`): rute buat post dan detail post, integrasi AppNavigation di MainActivity, HomeScreen dengan PostCard.
- **Konfigurasi** (`e590746`): izin internet dan dependensi material icons.

### 20 Desember 2026
- **Validasi backend** (`5e08d3f`, `901d0c2`): email kampus tanpa simbol, password huruf dan angka, nama diambil dari email.
- **Pemisahan repository** (`7b01685`): backend dipindahkan ke repository 0173_API_CamsGo.
- **Kerangka layar utama** (`69af810`, `9941c83`, `483f0fe`, `7d39545`, `975ae28`): TokenStore, MainScreen dengan bottom navigation, Buat Post, Detail Post, Pengaturan, Notifikasi, Message, Profil, dan Cari.
