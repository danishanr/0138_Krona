## Weekly Progress

### Meeting 10
- [x] Brainstorming dan identifikasi kebutuhan aplikasi Krona.
- [x] Penentuan konsep aplikasi dengan fokus pada pemantauan hipertensi.
- [x] Penentuan target pengguna dan ruang lingkup aplikasi.
- [x] Identifikasi dan pemilihan lima fitur utama Krona.

### Meeting 11
- [x] Perancangan Use Case Diagram untuk menggambarkan interaksi pengguna dengan sistem.
- [x] Perancangan ERD dan RAT untuk menentukan entitas, atribut, serta relasi basis data.
- [x] Pembuatan Flow Diagram untuk menggambarkan alur proses setiap fitur.
- [x] Pembuatan Activity Diagram untuk menggambarkan interaksi aktor, aplikasi, dan database.
- [x] Evaluasi konsistensi antar diagram.

### Meeting 12
- [x] Finalisasi dokumen Software Requirements Specification (SRS) Krona.
- [x] Penyusunan dan penyesuaian kebutuhan fungsional untuk lima fitur utama Krona.
- [x] Penyusunan Performance Requirements dan Security Requirements.
- [x] Penyusunan Software Quality Attributes.
- [x] Penyusunan Kamus Data berdasarkan entitas dan atribut pada RAT.
- [x] Pemeriksaan konsistensi antara SRS, ERD, RAT, Use Case Diagram, Flow Diagram, dan Activity Diagram.

### Meeting 13
- [x] Inisialisasi proyek backend REST API menggunakan Node.js dan Express.js.
- [x] Konfigurasi koneksi basis data MySQL dengan Sequelize ORM sesuai skema pada SRS.
- [x] Pembuatan enam model entitas utama (`pengguna`, `tekanan_darah`, `gejala`, `kontrol_dokter`, `obat`, dan `gaya_hidup`) beserta relasi antar tabel.
- [x] Sinkronisasi struktur tabel ke database `krona_db` dan pengujian endpoint dasar server.

### Meeting 14
- [x] Implementasi autentikasi REST API berbasis Bearer JWT (`accessToken` dan `refreshToken`) mencakup endpoint `/api/auth/register`, `/api/auth/login`, `/api/auth/refresh`, `/api/auth/logout`, dan `/api/auth/me`.
- [x] Penyediaan dokumentasi interaktif REST API menggunakan Swagger UI (`/api-docs`) dan spesifikasi OpenAPI (`/openapi.json`).
- [x] Migrasi basis data dari lokal ke cloud Aiven MySQL dengan konfigurasi verifikasi sertifikat SSL CA (`DB_SSL_CA`) pada `src/config/database.js`.
- [x] Pengamanan konfigurasi proyek dengan mengabaikan file sertifikat (`*.pem`) pada `.gitignore`, memperbarui `.env.example`, dan mengatur *environment variables* produksi di Vercel.
- [x] Deployment backend REST API Krona (`0138_Krona_PWS`) ke Vercel pada URL produksi `https://0138-krona-api.vercel.app`.
- [x] Pengujian *end-to-end* API produksi melalui Swagger UI, meliputi *health check* (`GET /api/health`), registrasi akun (`201`), login dan penerbitan JWT (`200`), serta akses endpoint terproteksi `GET /api/auth/me` (`200`).
- [x] Finalisasi alamat *base URL* produksi (`https://0138-krona-api.vercel.app/api/`) sebagai acuan integrasi Retrofit pada aplikasi Android di repositori `0138_Krona`.
