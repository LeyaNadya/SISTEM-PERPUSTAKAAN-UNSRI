PANDUAN MENJALANKAN DI XAMPP & APACHE NETBEANS
==============================================

1. JALANKAN XAMPP & IMPOR DATABASE
   - Buka XAMPP Control Panel, klik Start pada "Apache" dan "MySQL".
   - Buka browser ke: http://localhost/phpmyadmin
   - Buat database atau langsung klik tab "Import", pilih file:
     database/schema.sql
   - Klik "Go" / "Import".
   - Pengaturan default di file koneksi.properties sudah sesuai XAMPP:
     url = jdbc:mysql://localhost:3306/perpustakaan_unsri?...
     user = root
     password = (kosong)

2. BUKA PROYEK DI APACHE NETBEANS
   - Buka Apache NetBeans -> File -> Open Project...
   - Pilih folder "SistemPerpustakaan".
   - Jika muncul peringatan library MySQL belum ada:
     Klik kanan "Libraries" pada project -> "Add JAR/Folder..." ->
     pilih file mysql-connector-j-8.x.x.jar (atau letakkan di folder lib/).

3. JALANKAN APLIKASI
   - Klik tombol Run (ikon Play hijau) atau tekan F6.
   - Saat pertama kali dijalankan pada database kosong, sistem otomatis mengisi
     data buku (5 genre + sampul + sinopsis) dan akun contoh:
     * Admin   : admin01   / admin123
     * Petugas : petugas01 / petugas123
     * Anggota : 2021041001 / anggota123
