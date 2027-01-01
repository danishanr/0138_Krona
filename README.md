# Krona

Krona adalah aplikasi Android untuk membantu orang dewasa yang telah didiagnosis hipertensi mencatat dan memantau kesehatannya. Aplikasi ini hanya alat pencatatan, tidak mendiagnosis penyakit dan tidak menggantikan konsultasi dengan tenaga kesehatan.

Proyek akhir mata kuliah Pengembangan Aplikasi Mobile 2026.

- **Repositori backend:** https://github.com/danishanr/0138_API_Krona
- **Base URL API:** `https://0138-krona-pam.vercel.app/api/`
- **Dokumentasi API:** https://0138-krona-pam.vercel.app/api-docs

## Tampilan Aplikasi

| Masuk | Beranda | Tekanan Darah | Statistik | Form |
| --- | --- | --- | --- | --- |
| ![Masuk](docs/screenshots/masuk.png) | ![Beranda](docs/screenshots/beranda.png) | ![Tekanan Darah](docs/screenshots/tekanan-darah.png) | ![Statistik](docs/screenshots/statistik.png) | ![Form](docs/screenshots/form-tekanan-darah.png) |

| Gejala | Kontrol Dokter | Obat | Gaya Hidup | Laporan PDF |
| --- | --- | --- | --- | --- |
| ![Gejala](docs/screenshots/gejala.png) | ![Kontrol Dokter](docs/screenshots/kontrol-dokter.png) | ![Obat](docs/screenshots/obat.png) | ![Gaya Hidup](docs/screenshots/gaya-hidup.png) | ![Laporan PDF](docs/screenshots/laporan-pdf.png) |

## Status Fitur

| Fitur | Isi | Kebutuhan SRS | Status |
| --- | --- | --- | --- |
| Register dan Login | Registrasi, login, logout, access token, dan refresh token | REQ-REG, REQ-LG, REQ-SEC | Selesai |
| Tekanan Darah | CRUDS, pencarian tanggal, statistik, dan grafik garis | REQ-BPM-01 s.d. 04 | Selesai |
| Laporan PDF | Ekspor riwayat tekanan darah ke berkas PDF lokal | Bab 2.1 dan 2.3 | Selesai |
| Gejala | CRUDS dan pencarian nama | REQ-SM-01 s.d. 04 | Selesai |
| Kontrol Dokter | CRUDS, pencarian tanggal, dan target tekanan darah | REQ-DAM-01 s.d. 04 | Selesai |
| Obat | CRUDS, pencarian nama, dan terhubung ke kontrol dokter | REQ-MM-01 s.d. 04 | Selesai |
| Gaya Hidup | CRUDS dan pencarian nama atau kategori | REQ-LM-01 s.d. 04 | Selesai |

## Pemenuhan Ketentuan Teknis

| Ketentuan | Penerapan |
| --- | --- |
| Authentication | Login, register, access token (JWT), dan refresh token otomatis |
| Authorization | Satu peran, yaitu pengguna. Setiap akun hanya dapat mengakses datanya sendiri |
| Navigasi | Navigation Compose |
| State management | MVVM dengan ViewModel dan StateFlow |
| Entitas data | Enam tabel yang saling terhubung |
| Fitur CRUDS | Tekanan Darah, Gejala, Kontrol Dokter, Obat, dan Gaya Hidup |
| REST API | Backend buatan sendiri, diakses dengan Retrofit |
| Database | MySQL di server. Room tidak digunakan |
| File storage | Berkas PDF disimpan dan dibuka dari penyimpanan lokal aplikasi |
| UI | Sepenuhnya Jetpack Compose |

## Teknologi

| Bagian | Teknologi |
| --- | --- |
| Bahasa | Kotlin |
| UI | Jetpack Compose, Material 3 |
| Navigasi | Navigation Compose |
| Jaringan | Retrofit, OkHttp, kotlinx.serialization |
| Penyimpanan token | DataStore Preferences |
| Backend | Node.js, Express, Sequelize, MySQL |
| Versi Android minimum | Android 7.0 (API 24) |

## Arsitektur

Aplikasi memakai MVVM. Layar hanya menampilkan state, sedangkan pengambilan data dan validasi dikerjakan ViewModel.

```text
Screen (Compose)  ->  ViewModel  ->  Repository  ->  Retrofit API  ->  Backend  ->  MySQL
        ^                |
        +--- UiState ----+
```

```text
com.example.a0138_krona
├── data
│   ├── local         Penyimpanan token (DataStore) dan berkas PDF
│   ├── remote        Retrofit, DTO, interceptor, dan authenticator
│   └── repository    Penghubung ViewModel dengan sumber data
├── di                AppContainer untuk membuat dan membagikan dependency
├── ui
│   ├── auth          Login dan Register
│   ├── home          Beranda
│   ├── bloodpressure, symptom, doctorvisit, medicine, lifestyle
│   ├── report        Laporan PDF
│   ├── navigation    Rute dan NavHost
│   ├── session       Status login
│   ├── splash        Layar pembuka
│   ├── components    Komponen yang dipakai bersama
│   └── theme         Warna, font, dan bentuk
└── util              Format tanggal, aturan input, dan pembuat PDF
```

## Alur Aplikasi

1. Pengguna mendaftar, lalu login.
2. Beranda menampilkan enam menu.
3. Setiap menu fitur membuka halaman riwayat. Dari sana pengguna dapat mencari, menambah, atau memilih data.
4. Halaman detail menyediakan tombol Ubah dan Hapus. Khusus Obat, detail dan formulir ubah berada dalam satu halaman, sedangkan Hapus tersedia di riwayat.
5. Penghapusan selalu meminta konfirmasi.
6. Untuk menambah obat, pengguna memilih catatan kontrol dokter terlebih dahulu.

Riwayat menampilkan maksimal 20 data dalam satu halaman sesuai SRS 5.1.

## Validasi

| Data | Aturan |
| --- | --- |
| Password | 8 sampai 72 karakter, mengandung huruf dan angka |
| Tekanan darah | Sistolik 40 sampai 300, diastolik 30 sampai 200, dan diastolik lebih kecil dari sistolik. Di atas 180/120 atau di bawah 90/60 muncul pengingat untuk memeriksa kembali angka |
| Email | Format harus valid, maksimal 100 karakter, dan belum terdaftar |
| Nama | Wajib diisi, harus mengandung huruf, dan menolak karakter khusus seperti `@ # < >` |
| Waktu pencatatan | Tidak boleh di masa depan |
| Dosis, frekuensi, dan aturan obat | Wajib diisi dan harus mengandung huruf, misalnya `5 mg` atau `1x sehari` |
| Tanggal obat | Tanggal akhir tidak boleh sebelum tanggal mulai |
| Catatan | Opsional, maksimal 250 karakter |
| Data ganda | Ditolak oleh server dan pesannya ditampilkan di aplikasi |

Validasi dilakukan di aplikasi, lalu diperiksa kembali oleh backend.

## Keamanan

- Password disimpan di server dalam bentuk hash bcrypt.
- Access token dikirim melalui header `Authorization`. Jika kedaluwarsa, aplikasi memperbaruinya dengan refresh token.
- Token dan berkas PDF tidak ikut dalam cadangan otomatis Android.
- Komunikasi dengan server memakai HTTPS.
- Backend memeriksa pemilik data pada setiap permintaan.

## Menjalankan Aplikasi

1. Clone repositori ini dan buka di Android Studio.
2. Tunggu Gradle Sync selesai.
3. Jalankan pada emulator atau perangkat dengan Android 7.0 atau lebih baru yang terhubung ke internet.
4. Daftarkan akun baru, lalu login.

## Catatan Skema

Beberapa bagian SRS disesuaikan saat implementasi. Seluruh fitur tetap mengikuti kebutuhan fungsional pada SRS.

| Bagian SRS | Implementasi | Alasan |
| --- | --- | --- |
| Kamus Data 6.1 dan RAT Gambar 4.6 memakai beberapa nama kolom berbeda | Tabel database mengikuti RAT | RAT menggambarkan relasi antar tabel secara lengkap |
| `dosis` dan `frekuensi` pada obat serta `target` pada gaya hidup | Ditambahkan ke tabel | Diminta oleh kebutuhan fungsional |
| Diagram Login menyimpan sesi ke database | Token sesi disimpan di perangkat dengan DataStore | ERD dan RAT tidak memiliki tabel sesi |
| Pesan ketika email belum terdaftar | "Data login tidak sesuai" | Agar orang lain tidak dapat mengetahui email yang terdaftar |
| Versi minimum Android TBD (Bab 2.7) | Android 7.0 (API 24) | Ditentukan pada konfigurasi proyek |

Backend juga memiliki endpoint chat yang berada di luar SRS. Endpoint itu tidak digunakan oleh aplikasi ini.

## Progress Mingguan (Weekly Progress)

Pengelompokan pertemuan 15 dan 16 disusun dari riwayat commit. Klik kode commit untuk melihat perubahannya.

### Pertemuan 9

- **Brainstorming Awal**: Pencarian ide dan pembahasan awal konsep Krona. Progres ini dicatat belakangan karena belum diunggah ke repositori saat itu.

### Pertemuan 10 (22–23 November 2026)

- **Konsep Aplikasi**: Brainstorming kebutuhan, penentuan konsep yang berfokus pada pemantauan hipertensi, serta penentuan target pengguna dan ruang lingkup.
- **Fitur Utama**: Identifikasi dan pemilihan lima fitur utama Krona.
- **Awal Penyusunan SRS** ([`a5c5150`](https://github.com/danishanr/0138_Krona/commit/a5c5150), [`246c3a7`](https://github.com/danishanr/0138_Krona/commit/246c3a7)): Penulisan bagian Introduction (1.1 sampai 1.6).

### Pertemuan 11 (2 Desember 2026)

- **Perancangan Sistem** ([`a9032e5`](https://github.com/danishanr/0138_Krona/commit/a9032e5)): Use Case Diagram, ERD, dan RAT untuk menentukan interaksi pengguna, entitas, atribut, dan relasi basis data.
- **Alur Proses**: Flow Diagram dan Activity Diagram setiap fitur, dilanjutkan evaluasi konsistensi antar diagram.

### Pertemuan 12 (9 Desember 2026)

- **Finalisasi SRS** ([`e54d301`](https://github.com/danishanr/0138_Krona/commit/e54d301)): Penyusunan kebutuhan fungsional lima fitur utama, Performance Requirements, Security Requirements, dan Software Quality Attributes.
- **Kamus Data**: Penyusunan Kamus Data berdasarkan entitas dan atribut pada RAT.
- **Pemeriksaan Konsistensi**: Pencocokan SRS dengan ERD, RAT, Use Case Diagram, Flow Diagram, dan Activity Diagram.

### Pertemuan 13 (16 Desember 2026)

- **Persiapan Backend** ([`28a33d1`](https://github.com/danishanr/0138_Krona/commit/28a33d1)): Inisialisasi REST API dengan Node.js dan Express.js, serta koneksi MySQL memakai Sequelize ORM.
- **Model dan Relasi**: Pembuatan enam model (`pengguna`, `tekanan_darah`, `gejala`, `kontrol_dokter`, `obat`, dan `gaya_hidup`) beserta relasinya.
- **Sinkronisasi Database**: Sinkronisasi struktur tabel ke `krona_db` dan pengujian endpoint dasar server.

### Pertemuan 14 (23 Desember 2026)

- **Autentikasi REST API** ([`d6cd527`](https://github.com/danishanr/0138_Krona/commit/d6cd527)): Bearer JWT (`accessToken` dan `refreshToken`) untuk register, login, refresh, logout, dan profil.
- **Dokumentasi API**: Swagger UI (`/api-docs`) dan spesifikasi OpenAPI (`/openapi.json`).
- **Database Cloud**: Migrasi dari MySQL lokal ke Aiven dengan verifikasi sertifikat SSL CA, serta pengaturan `.gitignore`, `.env.example`, dan *environment variables* di Vercel.
- **Deployment**: Backend dipublikasikan ke Vercel di `https://0138-krona-api.vercel.app` sebagai acuan awal integrasi Retrofit.
- **Pengujian API**: Health check (`200`), registrasi (`201`), login (`200`), dan akses endpoint terproteksi (`200`) melalui Swagger UI.

### Pertemuan 15 (25–28 Desember 2026)

- **Inisialisasi Proyek Android** ([`00b2a2f`](https://github.com/danishanr/0138_Krona/commit/00b2a2f), [`3016d72`](https://github.com/danishanr/0138_Krona/commit/3016d72), [`4837649`](https://github.com/danishanr/0138_Krona/commit/4837649), [`6386c07`](https://github.com/danishanr/0138_Krona/commit/6386c07)): Proyek Jetpack Compose, dependency, izin internet, dan alamat API.
- **Jaringan dan Penyimpanan Token** ([`1f7f410`](https://github.com/danishanr/0138_Krona/commit/1f7f410), [`54b8847`](https://github.com/danishanr/0138_Krona/commit/54b8847), [`2e2880d`](https://github.com/danishanr/0138_Krona/commit/2e2880d), [`31811d3`](https://github.com/danishanr/0138_Krona/commit/31811d3), [`b18fc7e`](https://github.com/danishanr/0138_Krona/commit/b18fc7e), [`dfd0c62`](https://github.com/danishanr/0138_Krona/commit/dfd0c62), [`1330fd9`](https://github.com/danishanr/0138_Krona/commit/1330fd9), [`24119a7`](https://github.com/danishanr/0138_Krona/commit/24119a7), [`5cda195`](https://github.com/danishanr/0138_Krona/commit/5cda195), [`3bb46e6`](https://github.com/danishanr/0138_Krona/commit/3bb46e6), [`679f75e`](https://github.com/danishanr/0138_Krona/commit/679f75e)): Retrofit, penanganan error, token di DataStore, pembaruan token otomatis, dan AppContainer.
- **Komponen dan Tema** ([`900fd7e`](https://github.com/danishanr/0138_Krona/commit/900fd7e), [`d332d55`](https://github.com/danishanr/0138_Krona/commit/d332d55), [`f767af7`](https://github.com/danishanr/0138_Krona/commit/f767af7), [`1d00523`](https://github.com/danishanr/0138_Krona/commit/1d00523), [`2d5a32f`](https://github.com/danishanr/0138_Krona/commit/2d5a32f), [`f99255c`](https://github.com/danishanr/0138_Krona/commit/f99255c), [`9567094`](https://github.com/danishanr/0138_Krona/commit/9567094), [`e1872cb`](https://github.com/danishanr/0138_Krona/commit/e1872cb), [`5de1d24`](https://github.com/danishanr/0138_Krona/commit/5de1d24), [`cb118c7`](https://github.com/danishanr/0138_Krona/commit/cb118c7)): Tema awal, komponen formulir, serta tampilan loading, error, dan data kosong.
- **Autentikasi dan Beranda** ([`f265304`](https://github.com/danishanr/0138_Krona/commit/f265304), [`e77800f`](https://github.com/danishanr/0138_Krona/commit/e77800f), [`d9b46d2`](https://github.com/danishanr/0138_Krona/commit/d9b46d2), [`5107c58`](https://github.com/danishanr/0138_Krona/commit/5107c58), [`397f12b`](https://github.com/danishanr/0138_Krona/commit/397f12b), [`a39ac44`](https://github.com/danishanr/0138_Krona/commit/a39ac44), [`b159a18`](https://github.com/danishanr/0138_Krona/commit/b159a18)): Halaman Login, Register, Beranda, logout, dan navigasi berdasarkan status login.
- **CRUDS Tekanan Darah** ([`b631172`](https://github.com/danishanr/0138_Krona/commit/b631172), [`d4a9072`](https://github.com/danishanr/0138_Krona/commit/d4a9072), [`3ffa05a`](https://github.com/danishanr/0138_Krona/commit/3ffa05a), [`e83d05b`](https://github.com/danishanr/0138_Krona/commit/e83d05b), [`dfc1673`](https://github.com/danishanr/0138_Krona/commit/dfc1673), [`9ab6cd9`](https://github.com/danishanr/0138_Krona/commit/9ab6cd9), [`0bb55db`](https://github.com/danishanr/0138_Krona/commit/0bb55db), [`1298819`](https://github.com/danishanr/0138_Krona/commit/1298819), [`d75e434`](https://github.com/danishanr/0138_Krona/commit/d75e434), [`d82ba78`](https://github.com/danishanr/0138_Krona/commit/d82ba78), [`9db274d`](https://github.com/danishanr/0138_Krona/commit/9db274d), [`22c4c4f`](https://github.com/danishanr/0138_Krona/commit/22c4c4f), [`56267b4`](https://github.com/danishanr/0138_Krona/commit/56267b4), [`a471630`](https://github.com/danishanr/0138_Krona/commit/a471630)): Riwayat, pencarian tanggal, tambah, detail, ubah, dan hapus.
- **Statistik dan Grafik** ([`4668fad`](https://github.com/danishanr/0138_Krona/commit/4668fad), [`b64f9dc`](https://github.com/danishanr/0138_Krona/commit/b64f9dc), [`6b1e669`](https://github.com/danishanr/0138_Krona/commit/6b1e669), [`43ced96`](https://github.com/danishanr/0138_Krona/commit/43ced96), [`e91733f`](https://github.com/danishanr/0138_Krona/commit/e91733f)): Rata-rata, nilai terendah dan tertinggi, serta grafik garis tekanan darah.
- **Laporan PDF** ([`0c81ade`](https://github.com/danishanr/0138_Krona/commit/0c81ade), [`5a407c7`](https://github.com/danishanr/0138_Krona/commit/5a407c7), [`5b5284d`](https://github.com/danishanr/0138_Krona/commit/5b5284d), [`c6e7e18`](https://github.com/danishanr/0138_Krona/commit/c6e7e18), [`afebc7f`](https://github.com/danishanr/0138_Krona/commit/afebc7f), [`6da6d42`](https://github.com/danishanr/0138_Krona/commit/6da6d42), [`87ca2ed`](https://github.com/danishanr/0138_Krona/commit/87ca2ed)): Ekspor riwayat tekanan darah ke berkas PDF di penyimpanan lokal.
- **CRUDS Gejala** ([`b7242fb`](https://github.com/danishanr/0138_Krona/commit/b7242fb), [`7770d7f`](https://github.com/danishanr/0138_Krona/commit/7770d7f), [`1410374`](https://github.com/danishanr/0138_Krona/commit/1410374), [`82e7cbe`](https://github.com/danishanr/0138_Krona/commit/82e7cbe), [`dd1a083`](https://github.com/danishanr/0138_Krona/commit/dd1a083), [`1d69dd8`](https://github.com/danishanr/0138_Krona/commit/1d69dd8), [`df8208d`](https://github.com/danishanr/0138_Krona/commit/df8208d)): Riwayat, pencarian nama, tambah, detail, ubah, dan hapus.
- **CRUDS Kontrol Dokter** ([`db97862`](https://github.com/danishanr/0138_Krona/commit/db97862), [`8054d5c`](https://github.com/danishanr/0138_Krona/commit/8054d5c), [`ca91eec`](https://github.com/danishanr/0138_Krona/commit/ca91eec), [`0891505`](https://github.com/danishanr/0138_Krona/commit/0891505), [`e079261`](https://github.com/danishanr/0138_Krona/commit/e079261), [`f0a3039`](https://github.com/danishanr/0138_Krona/commit/f0a3039), [`bd56fd8`](https://github.com/danishanr/0138_Krona/commit/bd56fd8)): Riwayat, pencarian tanggal, target tekanan darah, dan daftar obat terkait.
- **CRUDS Obat** ([`93bb98a`](https://github.com/danishanr/0138_Krona/commit/93bb98a), [`0ae83ef`](https://github.com/danishanr/0138_Krona/commit/0ae83ef), [`25085df`](https://github.com/danishanr/0138_Krona/commit/25085df), [`01e9640`](https://github.com/danishanr/0138_Krona/commit/01e9640), [`a4857d6`](https://github.com/danishanr/0138_Krona/commit/a4857d6), [`38fc7e7`](https://github.com/danishanr/0138_Krona/commit/38fc7e7), [`e8fee67`](https://github.com/danishanr/0138_Krona/commit/e8fee67), [`26351f4`](https://github.com/danishanr/0138_Krona/commit/26351f4)): Obat terhubung ke catatan kontrol dokter yang dipilih.
- **CRUDS Gaya Hidup** ([`eccaef3`](https://github.com/danishanr/0138_Krona/commit/eccaef3), [`023d0df`](https://github.com/danishanr/0138_Krona/commit/023d0df), [`7b86afd`](https://github.com/danishanr/0138_Krona/commit/7b86afd), [`f499d40`](https://github.com/danishanr/0138_Krona/commit/f499d40), [`b0d0ac5`](https://github.com/danishanr/0138_Krona/commit/b0d0ac5), [`3071d3a`](https://github.com/danishanr/0138_Krona/commit/3071d3a), [`2739e0c`](https://github.com/danishanr/0138_Krona/commit/2739e0c)): Riwayat, pencarian nama atau kategori, tambah, detail, ubah, dan hapus.
- **Penyelarasan dengan Backend** ([`7b86b94`](https://github.com/danishanr/0138_Krona/commit/7b86b94), [`5ff4941`](https://github.com/danishanr/0138_Krona/commit/5ff4941), [`c394870`](https://github.com/danishanr/0138_Krona/commit/c394870), [`5aaf503`](https://github.com/danishanr/0138_Krona/commit/5aaf503), [`e7e20c9`](https://github.com/danishanr/0138_Krona/commit/e7e20c9)): Pemindahan alamat API ke `https://0138-krona-pam.vercel.app/api/`, penyamaan aturan validasi, dan penanda gulir pada riwayat.

### Pertemuan 16 (29–30 Desember 2026)

- **Penyempurnaan Tampilan** ([`f0172a8`](https://github.com/danishanr/0138_Krona/commit/f0172a8), [`741f7bc`](https://github.com/danishanr/0138_Krona/commit/741f7bc), [`8b83750`](https://github.com/danishanr/0138_Krona/commit/8b83750), [`f0cef4f`](https://github.com/danishanr/0138_Krona/commit/f0cef4f), [`c0a457d`](https://github.com/danishanr/0138_Krona/commit/c0a457d), [`00eaeb1`](https://github.com/danishanr/0138_Krona/commit/00eaeb1), [`9b41d97`](https://github.com/danishanr/0138_Krona/commit/9b41d97), [`281df3c`](https://github.com/danishanr/0138_Krona/commit/281df3c), [`cebaea2`](https://github.com/danishanr/0138_Krona/commit/cebaea2), [`9e72f1f`](https://github.com/danishanr/0138_Krona/commit/9e72f1f), [`c87aaa0`](https://github.com/danishanr/0138_Krona/commit/c87aaa0)): Tema ungu, font Syne, ilustrasi, dan komponen yang konsisten di seluruh halaman.
- **Identitas Aplikasi** ([`96d00db`](https://github.com/danishanr/0138_Krona/commit/96d00db), [`6409572`](https://github.com/danishanr/0138_Krona/commit/6409572), [`e9ffeff`](https://github.com/danishanr/0138_Krona/commit/e9ffeff)): Nama, ikon, dan layar pembuka Krona.
- **Penyesuaian dengan SRS** ([`8ee7097`](https://github.com/danishanr/0138_Krona/commit/8ee7097), [`9b784fe`](https://github.com/danishanr/0138_Krona/commit/9b784fe)): Riwayat maksimal 20 data per halaman sesuai SRS 5.1 dan pembatasan catatan 250 karakter.
- **Pengujian dan Dokumentasi**: Pemeriksaan kesesuaian aplikasi dengan SRS, pengujian fitur, pengecualian berkas PDF dari cadangan otomatis, dan penyusunan README.

## Kredit

- Font [Syne](https://fonts.google.com/specimen/Syne), lisensi SIL Open Font License.
- Ilustrasi diadaptasi dari [Fluent Emoji](https://github.com/microsoft/fluentui-emoji) milik Microsoft, lisensi MIT, dengan warna yang disesuaikan. Ilustrasi hati dibuat khusus untuk Krona.
- Ikon dari Material Icons.
