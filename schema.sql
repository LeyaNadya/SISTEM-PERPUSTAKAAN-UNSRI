-- Sistem Informasi Peminjaman Buku - UPT Perpustakaan Universitas Sriwijaya
-- Skema MySQL (InnoDB) sesuai Kamus Data (Tabel 5.2) dan ERD

CREATE DATABASE IF NOT EXISTS perpustakaan_unsri CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE perpustakaan_unsri;

CREATE TABLE IF NOT EXISTS users (
  id_user         INT AUTO_INCREMENT PRIMARY KEY,
  username        VARCHAR(50)  NOT NULL UNIQUE,
  password_hash   VARCHAR(255) NOT NULL,
  nama_lengkap    VARCHAR(100) NOT NULL,
  role            VARCHAR(20)  NOT NULL,
  bagian_layanan  VARCHAR(50)  NULL,
  status_aktif    TINYINT(1)   NOT NULL DEFAULT 1
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS anggota (
  id_anggota      INT AUTO_INCREMENT PRIMARY KEY,
  id_user         INT NOT NULL UNIQUE,
  nomor_identitas VARCHAR(30) NOT NULL UNIQUE,
  jenis_anggota   VARCHAR(20) NOT NULL,
  nomor_kpm       VARCHAR(30) NULL,
  alamat          VARCHAR(255) NULL,
  telepon         VARCHAR(20) NULL,
  FOREIGN KEY (id_user) REFERENCES users(id_user) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS buku (
  id_buku      INT AUTO_INCREMENT PRIMARY KEY,
  judul        VARCHAR(200) NOT NULL,
  penulis      VARCHAR(100) NOT NULL,
  penerbit     VARCHAR(100) NULL,
  tahun_terbit INT NULL,
  isbn         VARCHAR(20)  NOT NULL,
  kategori     VARCHAR(50)  NOT NULL,
  status_buku  VARCHAR(15)  NOT NULL DEFAULT 'Tersedia',
  INDEX idx_buku_isbn (isbn)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS peminjaman (
  id_pinjam           INT AUTO_INCREMENT PRIMARY KEY,
  id_anggota          INT NOT NULL,
  id_buku             INT NOT NULL,
  id_petugas          INT NOT NULL,
  tanggal_pinjam      DATE NOT NULL,
  tanggal_jatuh_tempo DATE NOT NULL,
  tanggal_kembali     DATE NULL,
  is_susulan          TINYINT(1) NOT NULL DEFAULT 0,
  catatan_susulan     VARCHAR(255) NULL,
  kondisi_buku        VARCHAR(10) NULL,
  status_pinjam       VARCHAR(15) NOT NULL DEFAULT 'Dipinjam',
  FOREIGN KEY (id_anggota) REFERENCES anggota(id_anggota) ON DELETE RESTRICT ON UPDATE CASCADE,
  FOREIGN KEY (id_buku)    REFERENCES buku(id_buku)       ON DELETE RESTRICT ON UPDATE CASCADE,
  FOREIGN KEY (id_petugas) REFERENCES users(id_user)      ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS perpanjangan (
  id_perpanjangan      INT AUTO_INCREMENT PRIMARY KEY,
  id_pinjam            INT NOT NULL,
  id_petugas           INT NOT NULL,
  tanggal_perpanjangan DATE NOT NULL,
  jatuh_tempo_baru     DATE NOT NULL,
  FOREIGN KEY (id_pinjam)  REFERENCES peminjaman(id_pinjam) ON DELETE RESTRICT ON UPDATE CASCADE,
  FOREIGN KEY (id_petugas) REFERENCES users(id_user)        ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS denda (
  id_denda              INT AUTO_INCREMENT PRIMARY KEY,
  id_pinjam             INT NOT NULL UNIQUE,
  jumlah_hari_terlambat INT NOT NULL,
  tarif_harian          DECIMAL(10,2) NOT NULL,
  total_denda           DECIMAL(10,2) NOT NULL,
  status_bayar          VARCHAR(15) NOT NULL DEFAULT 'Belum Lunas',
  tanggal_bayar         DATE NULL,
  id_petugas_bayar      INT NULL,
  FOREIGN KEY (id_pinjam)        REFERENCES peminjaman(id_pinjam) ON DELETE RESTRICT ON UPDATE CASCADE,
  FOREIGN KEY (id_petugas_bayar) REFERENCES users(id_user)        ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS antrean (
  id_antrean     INT AUTO_INCREMENT PRIMARY KEY,
  id_anggota     INT NOT NULL,
  id_buku        INT NOT NULL,
  waktu_daftar   DATETIME NOT NULL,
  nomor_urut     INT NOT NULL,
  status_antrean VARCHAR(15) NOT NULL DEFAULT 'Menunggu',
  batas_ambil    DATE NULL,
  UNIQUE KEY uq_antrean_urut (id_buku, nomor_urut),
  FOREIGN KEY (id_anggota) REFERENCES anggota(id_anggota) ON DELETE RESTRICT ON UPDATE CASCADE,
  FOREIGN KEY (id_buku)    REFERENCES buku(id_buku)       ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS parameter_sistem (
  id_parameter             INT AUTO_INCREMENT PRIMARY KEY,
  id_user                  INT NOT NULL,
  durasi_pinjam_hari       INT NOT NULL DEFAULT 14,
  durasi_perpanjangan_hari INT NOT NULL DEFAULT 14,
  batas_total_hari         INT NOT NULL DEFAULT 30,
  tarif_denda_harian       DECIMAL(10,2) NOT NULL DEFAULT 500.00,
  batas_maks_buku          INT NOT NULL DEFAULT 3,
  batas_ambil_antrean_hari INT NOT NULL DEFAULT 2,
  tanggal_berlaku          DATETIME NOT NULL,
  status_aktif             TINYINT(1) NOT NULL DEFAULT 1,
  FOREIGN KEY (id_user) REFERENCES users(id_user) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB;
