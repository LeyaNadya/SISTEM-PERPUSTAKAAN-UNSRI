# Sistem Informasi Peminjaman Buku - UPT Perpustakaan UNSRI

Aplikasi desktop berbasis **Java Swing** dan **MySQL (XAMPP)** untuk layanan sirkulasi peminjaman buku pada **UPT Perpustakaan Universitas Sriwijaya Kampus Palembang**, disusun untuk **Project Akhir Pemrograman Berorientasi Objek (Kelompok 5 - D3 Komputerisasi Akuntansi KA3B, 2026)**.

- **Dosen Pengampu**: Dinda Lestarini, S.SI., M.T. (NIP: `198912222019032022`)
- **Narasumber / Petugas Sirkulasi**: Beta Ria Febrianti, S.Sos., M.Si. (NIP: `198502182009122007`)

## Fitur Utama

- **Autentikasi & Otorisasi 3 Peran**: Admin, Petugas Sirkulasi, dan Anggota (Mahasiswa, Dosen, Pegawai — mendukung login menggunakan seluruh NIM/NIP/KTP).
- **Katalog Buku & Sinopsis**: 5 kategori standar (`fantasy fiction`, `romance`, `horror`, `non fiction`, `historical fiction`), sampul resolusi tinggi, sinopsis berbahasa Indonesia, pengelompokan eksemplar, serta indikator stok **Tersedia** dan **Habis / Tidak Tersedia**.
- **Sirkulasi Lengkap**: Catat peminjaman (durasi 14 hari + dukungan penanda `is_susulan`), perpanjangan (+14 hari, maksimal total 28 hari), pengembalian, serta perhitungan denda keterlambatan otomatis (Rp500/hari).
- **Antrean Buku (FIFO)**: Anggota dapat mendaftar dan membatalkan antrean untuk buku yang sedang habis/dipinjam.
- **Laporan & Parameter Sistem**: Pengaturan durasi/tarif denda oleh Admin tanpa mengubah kode program, serta pratinjau, cetak, dan ekspor laporan ke CSV.

## Struktur Proyek & Konsep PBO

- `src/config/` — Koneksi JDBC MySQL, transaksi (`commit` / `rollback`), dan format tanggal/mata uang.
- `src/model/` — Kelas abstrak `Pengguna`, pewarisan (`Admin`, `PetugasSirkulasi`, `Anggota`), polimorfisme (`@Override`), antarmuka `DapatDivalidasi`, `Buku`, `Peminjaman`, `Perpanjangan`, `Denda`, `Antrean`, dan `ParameterSistem`.
- `src/dao/` — Akses data JDBC dengan `PreparedStatement`.
- `src/service/` — Logika bisnis, validasi aturan perpustakaan, autentikasi PBKDF2, dan inisialisasi data awal.
- `src/ui/` — Antarmuka Java Swing (`SplashFrame`, `LoginFrame`, `AdminFrame`, `PetugasFrame`, `AnggotaFrame`, dan panel fitur).
- `database/schema.sql` — Skema 8 tabel sesuai ERD dan Kamus Data.

## Cara Menjalankan (XAMPP + Maven / NetBeans / VS Code)

1. **Siapkan MySQL di XAMPP**:
   - Jalankan **Apache** dan **MySQL** di XAMPP Control Panel.
   - Buka `http://localhost/phpmyadmin`, buat database `perpustakaan_unsri`, lalu impor `database/schema.sql`.
2. **Konfigurasi Koneksi** (opsional):
   - Sesuaikan `koneksi.properties` bila *username* atau *password* MySQL berbeda dari bawaan XAMPP (`root` tanpa password).
3. **Jalankan Aplikasi**:
   - **Via Maven / VS Code**:
     ```bash
     mvn compile exec:java
     ```
   - **Via Apache NetBeans**: buka folder `SistemPerpustakaan` sebagai proyek Maven, klik **Clean and Build**, lalu **Run**.

## Akun Bawaan Pengujian

| Peran | Username / NIM / NIP | Kata Sandi |
|---|---|---|
| Admin | `admin01` | `admin123` |
| Petugas Sirkulasi | `petugas01` | `petugas123` |
| Anggota (Mahasiswa/Dosen/Pegawai) | `2021041001` / `2021082014` / NIM atau NIP lain | `anggota123` |

---
`sylafianslibrary@gmail.com` | UPT Perpustakaan Universitas Sriwijaya Kampus Palembang | © 2026 Sylafians Library
