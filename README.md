# 🌿 EcoRent

**Aplikasi Persewaan Alat Outdoor Komunitas Ramah Lingkungan**

| | |
|---|---|
| Nama | Andhika Rizky Sapitra |
| NIM | 20240140070 |
| Program Studi | Teknologi Informasi, Universitas Muhammadiyah Yogyakarta |
| Mata Kuliah | Pengembangan Aplikasi Mobile 2026 |

## 📖 Deskripsi

EcoRent adalah aplikasi Android untuk menyewa peralatan luar ruangan, seperti tenda, carrier, dan alat konservasi. Tujuannya mendorong pemakaian bersama dan mengurangi pembelian barang sekali pakai.

## ✨ Fitur

| Fitur | Admin | Anggota |
|---|:---:|:---:|
| Registrasi, login, logout (JWT) | ✅ | ✅ |
| Melihat, mencari, dan memfilter alat | ✅ | ✅ |
| Menambah, mengubah, menghapus alat | ✅ | ❌ |
| Melihat dan mencari kategori | ✅ | ✅ |
| Mengelola kategori | ✅ | ❌ |
| Mengajukan sewa dan mengubah tanggal | ❌ | ✅ |
| Menyetujui dan menyelesaikan sewa | ✅ | ❌ |
| Membatalkan atau menghapus pesanan yang belum aktif | ✅ | ✅ |
| Menulis ulasan untuk sewa yang selesai | ✅ | ✅ |
| Menghapus ulasan | Semua | Milik sendiri |
| Mengubah profil dan menyimpan foto KTP/KTM | ✅ | ✅ |
| Menyimpan foto serah terima | ✅ | ✅ |
| Mencari dan menghapus anggota | ✅ | ❌ |

## 🛠️ Teknologi

| Bagian | Teknologi |
|---|---|
| Bahasa | Kotlin 2.2.10 |
| Antarmuka | Jetpack Compose, Material 3 (tanpa XML layout) |
| Arsitektur | MVVM |
| Navigasi | Navigation Compose |
| Jaringan | Retrofit, OkHttp, Kotlinx Serialization |
| Gambar | Coil |
| Penyimpanan lokal | `context.filesDir` (tanpa Room) |
| Backend | Node.js, Express, Sequelize, PostgreSQL |
| Minimum Android | API 26 (Android 8.0) |

## 🗂️ Struktur Folder

```text
com/example/ecorent/
├── MainActivity.kt
├── apiservice/      # Daftar endpoint Retrofit
├── modeldata/       # Data class
├── repositori/      # Repository, ContainerApp, sesi, penyimpanan lokal
├── uicontroller/    # Peta navigasi
│   └── route/       # Destinasi tiap halaman
├── view/            # Halaman Compose
├── viewmodel/       # State dan logika tiap halaman
└── ui/theme/        # Warna, tipografi, ukuran
```

**Alur data**

```text
View  ⇄  ViewModel  ⇄  Repository  ⇄  ApiService (Retrofit)  ⇄  Backend
                            ⇅
                    Penyimpanan lokal
```

## 🚀 Instalasi

1. Clone repositori, lalu buka di Android Studio.

   ```bash
   git clone https://github.com/Dhika270/EcoRent.git
   ```

2. Tunggu **Gradle Sync** selesai.
3. Jalankan server backend.

   ```bash
   npm install
   npm run seed
   npm start
   ```

4. Klik **Run** pada emulator atau HP.

## 🔌 Konfigurasi Endpoint API

Alamat server diatur di `repositori/ContainerApp.kt`.

```kotlin
const val SERVER_URL = "http://10.0.2.2:3000/"
```

| Perangkat | Nilai `SERVER_URL` |
|---|---|
| Emulator | `http://10.0.2.2:3000/` |
| HP asli (satu Wi-Fi) | `http://IP-LAPTOP:3000/` |

## 👤 Akun Demo

| Peran | Email | Password |
|---|---|---|
| Admin | `admin@ecorent.local` | `admin123` |
| Anggota | `member@ecorent.local` | `member123` |

Akun dibuat oleh perintah `npm run seed` di backend.

## 📅 Progres Mingguan

| Periode | Fokus | Commit |
|---|---|:---:|
| Minggu 1 (26 November 2026) | Inisialisasi proyek | 1 |
| Minggu 2 (25–27 Desember 2026) | Konfigurasi, data, API, repository | 11 |
| Minggu 3 (28–30 Desember 2026) | Tampilan, navigasi, ViewModel | 33 |
| **Total** | | **45** |

### Minggu 1 · Inisialisasi

- [x] Membuat folder proyek EcoRent

### Minggu 2 · Fondasi aplikasi

**25 Desember**
- [x] Mengatur Gradle dan `libs.versions.toml`
- [x] Memperbarui `AndroidManifest.xml` dan `MainActivity`

**26 Desember**
- [x] Menambahkan API service
- [x] Menambahkan data alat, booking, kategori, dan ulasan

**27 Desember**
- [x] Membuat repository alat, ulasan, booking, dan pengguna

### Minggu 3 · Antarmuka dan logika

**28 Desember**
- [x] Halaman login, profil, home, dan kategori
- [x] Halaman tambah, ubah, registrasi, dan ulasan
- [x] Halaman anggota, detail, dan booking

**29 Desember**
- [x] Model data autentikasi, profil, dan sesi

**30 Desember**
- [x] Halaman detail booking dan pengajuan sewa
- [x] Tema, top bar, dan komponen umum
- [x] Peta navigasi dan destinasi tiap halaman
- [x] Container, repository, dan konfigurasi Gradle
- [x] ViewModel tiap halaman dan `PenyediaViewModel`

## 📝 Catatan

- Foto KTP/KTM dan foto serah terima disimpan di perangkat. Server hanya menyimpan lokasi filenya, sehingga foto tidak terlihat di perangkat lain.
- Koneksi HTTP biasa (`usesCleartextTraffic`) hanya untuk pengembangan.
