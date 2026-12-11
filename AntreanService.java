package service;

import config.KoneksiDatabase;
import config.Waktu;
import dao.AnggotaDao;
import dao.AntreanDao;
import dao.BukuDao;
import dao.ParameterDao;
import dao.PeminjamanDao;
import model.Anggota;
import model.Antrean;
import model.AturanException;
import model.Buku;
import model.ParameterSistem;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/** Pendaftaran, pembatalan, dan pemrosesan antrean buku yang sedang dipinjam. */
public class AntreanService {
    private final AntreanDao antreanDao = new AntreanDao();
    private final BukuDao bukuDao = new BukuDao();
    private final AnggotaDao anggotaDao = new AnggotaDao();
    private final PeminjamanDao peminjamanDao = new PeminjamanDao();
    private final ParameterDao parameterDao = new ParameterDao();

    /** Ringkasan hasil pemrosesan antrean untuk satu buku. */
    public static class HasilProses {
        public int kedaluwarsa;
        public Antrean diaktifkan;
        public boolean bukuTersedia;

        public boolean adaPerubahan() {
            return kedaluwarsa > 0 || diaktifkan != null || bukuTersedia;
        }

        public String ringkasan() {
            StringBuilder sb = new StringBuilder();
            if (kedaluwarsa > 0) {
                sb.append(kedaluwarsa).append(" antrean ditandai Kedaluwarsa. ");
            }
            if (diaktifkan != null) {
                sb.append("Antrean ").append(diaktifkan.getNamaAnggota()).append(" menjadi Siap Diambil. ");
            }
            if (bukuTersedia) {
                sb.append("Buku kembali Tersedia. ");
            }
            return sb.length() == 0 ? "Tidak ada antrean yang perlu diproses." : sb.toString().trim();
        }
    }

    private ParameterSistem parameter() {
        ParameterSistem p = parameterDao.aktif();
        return p != null ? p : ParameterSistem.bawaan();
    }

    public List<Antrean> cari(String kata, String status) {
        return antreanDao.cari(kata, status);
    }

    public List<Antrean> byAnggota(int idAnggota) {
        return antreanDao.byAnggota(idAnggota);
    }

    public List<Buku> bukuUntukAntrean(int idAnggota) {
        return bukuDao.dipinjamUntukAntrean(idAnggota);
    }

    public int hitungAntreanAktif(int idBuku) {
        return antreanDao.hitungAktifByBuku(idBuku);
    }

    /** Mendaftarkan anggota ke antrean sesuai aturan 4.4.4. */
    public Antrean daftar(int idAnggota, int idBuku) {
        return KoneksiDatabase.dalamTransaksi(() -> {
            Anggota a = anggotaDao.cariById(idAnggota);
            if (a == null || !a.isStatusAktif()) {
                throw new AturanException("Akun anggota tidak aktif.");
            }
            Buku b = bukuDao.kunci(idBuku);
            if (b == null) {
                throw new AturanException("Buku tidak ditemukan.");
            }
            if (!b.isDipinjam()) {
                throw new AturanException(b.isTersedia()
                        ? "Buku berstatus Tersedia. Pinjam langsung di meja sirkulasi."
                        : "Antrean hanya untuk buku berstatus Dipinjam. Status buku saat ini: " + b.getStatusBuku() + ".");
            }
            if (peminjamanDao.adaPinjamAktif(idAnggota, idBuku)) {
                throw new AturanException("Anggota yang sedang meminjam buku ini tidak dapat mengantre.");
            }
            if (antreanDao.aktifByAnggotaBuku(idAnggota, idBuku) != null) {
                throw new AturanException("Anggota sudah memiliki antrean aktif untuk buku ini.");
            }
            Antrean q = new Antrean();
            q.setIdAnggota(idAnggota);
            q.setIdBuku(idBuku);
            q.setWaktuDaftar(LocalDateTime.now());
            q.setNomorUrut(antreanDao.nomorUrutBerikut(idBuku));
            q.setIdAntrean(antreanDao.tambah(q));
            return q;
        });
    }

    /**
     * Membatalkan antrean. idAnggotaPemilik bernilai 0 untuk petugas, atau ID anggota yang hanya boleh
     * membatalkan antrean miliknya sendiri.
     */
    public void batalkan(int idAntrean, int idAnggotaPemilik) {
        KoneksiDatabase.dalamTransaksi(() -> {
            Antrean q = antreanDao.cariById(idAntrean);
            if (q == null) {
                throw new AturanException("Antrean tidak ditemukan.");
            }
            if (idAnggotaPemilik != 0 && q.getIdAnggota() != idAnggotaPemilik) {
                throw new AturanException("Antrean ini bukan milik Anda.");
            }
            bukuDao.kunci(q.getIdBuku());
            boolean siapDiambil = Antrean.SIAP_DIAMBIL.equals(q.getStatusAntrean());
            q.batalkan();
            antreanDao.simpanStatus(q);
            if (siapDiambil) {
                prosesAntrean(q.getIdBuku(), Waktu.hariIni());
            }
            return null;
        });
    }

    /**
     * Menandai antrean Siap Diambil yang melewati batas ambil sebagai Kedaluwarsa, lalu mengaktifkan antrean
     * Menunggu berikutnya. Bila tidak ada antrean, buku yang Dicadangkan menjadi Tersedia. Buku Dipinjam dan
     * Rusak tidak diubah statusnya. tanggalAcuan dipakai untuk menghitung batas ambil antrean yang diaktifkan.
     */
    public HasilProses prosesAntrean(int idBuku, LocalDate tanggalAcuan) {
        return KoneksiDatabase.dalamTransaksi(() -> {
            HasilProses hasil = new HasilProses();
            Buku b = bukuDao.kunci(idBuku);
            if (b == null) {
                return hasil;
            }
            LocalDate hariIni = Waktu.hariIni();
            for (Antrean q : antreanDao.siapDiambilByBuku(idBuku)) {
                if (q.getBatasAmbil() != null && q.getBatasAmbil().isBefore(hariIni)) {
                    q.tandaiKedaluwarsa();
                    antreanDao.simpanStatus(q);
                    hasil.kedaluwarsa++;
                }
            }
            if (!b.isTersedia() && !b.isDicadangkan()) {
                return hasil;
            }
            if (!antreanDao.siapDiambilByBuku(idBuku).isEmpty()) {
                if (!b.isDicadangkan()) {
                    bukuDao.ubahStatus(idBuku, Buku.DICADANGKAN);
                }
                return hasil;
            }
            Antrean berikut = antreanDao.menungguPertama(idBuku);
            if (berikut != null) {
                berikut.tandaiSiapDiambil(tanggalAcuan.plusDays(parameter().getBatasAmbilAntreanHari()));
                antreanDao.simpanStatus(berikut);
                bukuDao.ubahStatus(idBuku, Buku.DICADANGKAN);
                hasil.diaktifkan = berikut;
            } else if (b.isDicadangkan()) {
                bukuDao.ubahStatus(idBuku, Buku.TERSEDIA);
                hasil.bukuTersedia = true;
            }
            return hasil;
        });
    }

    /** Memproses antrean satu buku atas permintaan petugas. */
    public String prosesBuku(int idBuku) {
        return prosesAntrean(idBuku, Waktu.hariIni()).ringkasan();
    }

    /** Memproses seluruh buku yang memiliki antrean. Mengembalikan jumlah buku yang berubah. */
    public int prosesSemua() {
        return KoneksiDatabase.dalamTransaksi(() -> {
            int berubah = 0;
            for (int idBuku : antreanDao.idBukuPerluProses()) {
                if (prosesAntrean(idBuku, Waktu.hariIni()).adaPerubahan()) {
                    berubah++;
                }
            }
            return berubah;
        });
    }

    /** Membatalkan seluruh antrean aktif pada buku yang Rusak. */
    public void batalkanSemuaUntukBuku(int idBuku) {
        for (Antrean q : antreanDao.aktifByBuku(idBuku)) {
            q.batalkan();
            antreanDao.simpanStatus(q);
        }
    }
}
