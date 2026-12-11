package service;

import config.KoneksiDatabase;
import config.Waktu;
import dao.AnggotaDao;
import dao.BukuDao;
import dao.ParameterDao;
import dao.PeminjamanDao;
import dao.UserDao;
import model.Admin;
import model.Anggota;
import model.Buku;
import model.ParameterSistem;
import model.Peminjaman;
import model.PetugasSirkulasi;

import java.time.LocalDate;
import java.time.LocalDateTime;

/** Menyiapkan akun awal, parameter bawaan, dan data contoh sesuai laporan pada basis data kosong. */
public class DataAwalService {
    private final UserDao userDao = new UserDao();
    private final ParameterDao parameterDao = new ParameterDao();
    private final BukuDao bukuDao = new BukuDao();
    private final AnggotaDao anggotaDao = new AnggotaDao();
    private final PeminjamanDao peminjamanDao = new PeminjamanDao();

    /** Membuat admin01, petugas01, dan parameter bawaan bila belum ada. */
    public void pastikanDataAwal() {
        KoneksiDatabase.dalamTransaksi(() -> {
            int idAdmin;
            if (userDao.hitung() == 0) {
                Admin a = new Admin();
                a.setUsername("admin01");
                a.setNamaLengkap("Administrator Sistem");
                a.setStatusAktif(true);
                a.setPasswordHash(HashSandi.buat("admin123"));
                idAdmin = userDao.tambah(a);

                PetugasSirkulasi p = new PetugasSirkulasi();
                p.setUsername("petugas01");
                p.setNamaLengkap("Beta Ria Febrianti, S.Sos., M.Si.");
                p.setBagianLayanan("Sirkulasi (ID: 7700003456)");
                p.setStatusAktif(true);
                p.setPasswordHash(HashSandi.buat("petugas123"));
                userDao.tambah(p);
            } else {
                idAdmin = userDao.cariByUsername("admin01") != null ? userDao.cariByUsername("admin01").getIdUser() : 0;
            }
            if (parameterDao.aktif() == null && idAdmin != 0) {
                ParameterSistem p = ParameterSistem.bawaan();
                p.setIdUser(idAdmin);
                p.setTanggalBerlaku(LocalDateTime.now());
                parameterDao.tambah(p);
            }
            return null;
        });
    }

    /** Mengisi koleksi buku (jumlah 1-10 per judul, 5 kategori), daftar anggota resmi, dan 1 peminjaman aktif. */
    public void isiDataContoh() {
        pastikanDataAwal();
        KoneksiDatabase.dalamTransaksi(() -> {
            if (bukuDao.hitungCari(null, null, null) > 0) {
                return null;
            }
            // Format: {judul, penulis, penerbit, tahun, isbn, kategori, jumlahEksemplar (1-10)}
            String[][] koleksi = {
                {"Akuntansi Keuangan Menengah Vol. 1 Edisi IFRS", "Kieso, Weygandt, Warfield", "Salemba Empat", "2018", "9789790617636", "non fiction", "5"},
                {"Kursus Mandiri Python", "Budi Raharjo", "Informatika", "2020", "9786237131281", "non fiction", "6"},
                {"5 Kisah Menerbitkan Buku", "Benbasyar Elfiyanoor", "Stiletto Book", "2021", "9786237480112", "non fiction", "3"},
                {"Sejarah Peradaban Kota, Arsitektur dan Seni Dunia Islam: Daulah Abbasiyah", "Ashadi", "Arsitektur UMJ Press", "2018", "9786025428159", "non fiction", "4"},

                {"Harry Potter and the Philosopher's Stone", "J.K. Rowling", "Bloomsbury", "1997", "9780747532699", "fantasy fiction", "4"},
                {"Harry Potter and the Chamber of Secrets", "J.K. Rowling", "Bloomsbury", "1998", "9780747538493", "fantasy fiction", "3"},
                {"Harry Potter and the Prisoner of Azkaban", "J.K. Rowling", "Bloomsbury", "1999", "9780747542155", "fantasy fiction", "3"},
                {"Harry Potter and the Goblet of Fire", "J.K. Rowling", "Bloomsbury", "2000", "9780747546245", "fantasy fiction", "2"},
                {"Harry Potter and the Order of the Phoenix", "J.K. Rowling", "Bloomsbury", "2003", "9780747551003", "fantasy fiction", "2"},
                {"Harry Potter and the Half-Blood Prince", "J.K. Rowling", "Bloomsbury", "2005", "9780747581086", "fantasy fiction", "2"},
                {"Harry Potter and the Deathly Hallows", "J.K. Rowling", "Bloomsbury", "2007", "9780747591054", "fantasy fiction", "4"},
                {"Fantastic Beasts and Where to Find Them", "J.K. Rowling", "Bloomsbury", "2001", "9780747554660", "fantasy fiction", "3"},
                {"The Hobbit, or There and Back Again", "J.R.R. Tolkien", "HarperCollins", "1937", "9780261103344", "fantasy fiction", "3"},
                {"A Split Second (Sekejap)", "Janae Marks", "Gramedia Pustaka Utama", "2024", "9786020678122", "fantasy fiction", "2"},

                {"Amicella", "Yusa Atmaja", "Stiletto Book", "2022", "9786237480457", "romance", "4"},
                {"Fate Took the Long Way Home", "Indah Aini", "Cloud Books", "2026", "9786230054321", "romance", "3"},
                {"Malioboro at Midnight", "Skysphire", "Bukune", "2023", "9786022204893", "romance", "5"},
                {"Dear Nathan", "Erisca Febriani", "Best Media", "2016", "9786026940148", "romance", "4"},

                {"The Ritual", "Adam Nevill", "Pan Macmillan", "2011", "9780330519038", "horror", "1"},
                {"I Am Legend", "Richard Matheson", "Tor Books", "1954", "9780765357151", "horror", "2"},
                {"Night Shift", "Stephen King", "Signet", "1978", "9780451166357", "horror", "2"},
                {"Danur: Gerbang Dialog", "Risa Saraswati", "Bukune", "2011", "9786022200420", "horror", "3"},

                {"Senandung Gunung Lumbung", "Adhyatnika Geusan Ulun", "Mandatrama Grafika", "2024", "9786230981122", "historical fiction", "3"},
                {"Laut Bercerita", "Leila S. Chudori", "Kepustakaan Populer Gramedia", "2017", "9786024246945", "historical fiction", "5"},
                {"Muhammad: Lelaki Penggenggam Hujan", "Tasaro G.K.", "Bentang Pustaka", "2010", "9789791227926", "historical fiction", "2"},
                {"Max Havelaar", "Multatuli (Eduard Douwes Dekker)", "Djambatan", "1972", "9789794284025", "historical fiction", "2"}
            };

            int idBukuDipinjamContoh = 0;
            for (String[] j : koleksi) {
                int jumlah = Integer.parseInt(j[6]);
                for (int i = 0; i < jumlah; i++) {
                    Buku b = new Buku();
                    b.setJudul(j[0]);
                    b.setPenulis(j[1]);
                    b.setPenerbit(j[2]);
                    b.setTahunTerbit(Integer.valueOf(j[3]));
                    b.setIsbn(j[4]);
                    b.setKategori(j[5]);
                    int idBaru = bukuDao.tambah(b);
                    if ("The Ritual".equals(j[0])) {
                        idBukuDipinjamContoh = idBaru;
                    }
                }
            }

            // Data anggota rapi sesuai profil_kampus_aespa.txt + Dosen & Pegawai UNSRI
            // Format: {namaLengkap, nomorIdentitas (NIM/NIP), jenisAnggota, nomorKpm, fakultas/unit}
            String[][] anggota = {
                {"Karina Larasati", "2021041001", Anggota.MAHASISWA, "KPM-2021-001", "Fakultas Hukum (FH) - Ilmu Hukum"},
                {"Gisella Aerin Putri", "2021082014", Anggota.MAHASISWA, "KPM-2021-002", "FISIP - Hubungan Internasional"},
                {"Winda Melinda Putri", "2022021009", Anggota.MAHASISWA, "KPM-2022-003", "Fakultas Seni Rupa dan Desain (FSRD) - DKV"},
                {"Ningsih Yuliana", "2023053022", Anggota.MAHASISWA, "KPM-2023-004", "Fakultas Ekonomi dan Bisnis (FEB) - Manajemen"},
                {"Dinda Lestarini, S.SI., M.T.", "198912222019032022", Anggota.DOSEN, null, "Fakultas Ilmu Komputer - Universitas Sriwijaya"},
                {"Beta Ria Febrianti, S.Sos., M.Si.", "198502182009122007", Anggota.PEGAWAI, null, "UPT Perpustakaan UNSRI (ID Internal: 7700003456)"}
            };
            int idPeminjamContoh = 0;
            for (String[] r : anggota) {
                Anggota a = new Anggota();
                a.setNamaLengkap(r[0]);
                a.setNomorIdentitas(r[1]);
                a.setUsername(r[1]);
                a.setJenisAnggota(r[2]);
                a.setNomorKpm(r[3]);
                a.setAlamat(r[4]);
                a.setStatusAktif(true);
                a.setPasswordHash(HashSandi.buat("anggota123"));
                a.setIdUser(userDao.tambah(a));
                int idA = anggotaDao.tambah(a);
                if ("2021082014".equals(r[1])) {
                    idPeminjamContoh = idA;
                }
            }

            // 1 contoh peminjaman aktif ("The Ritual" stok 1 dipinjam Gisella Aerin Putri)
            // agar status "Habis / Tidak Tersedia" & fitur antrean langsung terlihat dan bisa diuji.
            int idPetugas = userDao.cariByUsername("petugas01") != null
                    ? userDao.cariByUsername("petugas01").getIdUser() : 0;
            if (idBukuDipinjamContoh != 0 && idPeminjamContoh != 0 && idPetugas != 0) {
                LocalDate hariIni = Waktu.hariIni();
                Peminjaman p = new Peminjaman();
                p.setIdAnggota(idPeminjamContoh);
                p.setIdBuku(idBukuDipinjamContoh);
                p.setIdPetugas(idPetugas);
                p.setTanggalPinjam(hariIni);
                p.setTanggalJatuhTempo(hariIni.plusDays(14));
                p.setStatusPinjam(Peminjaman.DIPINJAM);
                peminjamanDao.tambah(p);
                bukuDao.ubahStatus(idBukuDipinjamContoh, Buku.DIPINJAM);
            }
            return null;
        });
    }
}
