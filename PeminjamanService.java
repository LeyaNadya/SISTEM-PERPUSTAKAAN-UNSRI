package service;

import config.Format;
import config.KoneksiDatabase;
import config.Waktu;
import dao.AnggotaDao;
import dao.AntreanDao;
import dao.BukuDao;
import dao.DendaDao;
import dao.ParameterDao;
import dao.PeminjamanDao;
import model.Anggota;
import model.Antrean;
import model.AturanException;
import model.Buku;
import model.Denda;
import model.ParameterSistem;
import model.Peminjaman;

import java.time.LocalDate;
import java.util.List;

/** Transaksi peminjaman, pengembalian, dan transaksi susulan. */
public class PeminjamanService {
    private final PeminjamanDao peminjamanDao = new PeminjamanDao();
    private final BukuDao bukuDao = new BukuDao();
    private final AnggotaDao anggotaDao = new AnggotaDao();
    private final AntreanDao antreanDao = new AntreanDao();
    private final DendaDao dendaDao = new DendaDao();
    private final ParameterDao parameterDao = new ParameterDao();
    private final DendaService dendaService = new DendaService();
    private final AntreanService antreanService = new AntreanService();

    private ParameterSistem parameter() {
        ParameterSistem p = parameterDao.aktif();
        return p != null ? p : ParameterSistem.bawaan();
    }

    public ParameterSistem parameterAktif() {
        return parameter();
    }

    /** Menandai Terlambat pada peminjaman yang melewati jatuh tempo. */
    public void perbaruiStatusTerlambat() {
        peminjamanDao.perbaruiStatusTerlambat(Waktu.hariIni());
    }

    public Peminjaman cariById(int idPinjam) {
        return peminjamanDao.cariById(idPinjam);
    }

    /**
     * Mencari peminjaman yang belum kembali berdasarkan ID pinjam atau nomor identitas anggota.
     * Melempar AturanException dengan keterangan bila tidak ada hasil.
     */
    public List<Peminjaman> cariAktif(String kata) {
        if (kata == null || kata.isBlank()) {
            throw new AturanException("Masukkan ID pinjam atau nomor identitas anggota.");
        }
        perbaruiStatusTerlambat();
        List<Peminjaman> hasil = peminjamanDao.aktifByKata(kata);
        if (hasil.isEmpty()) {
            int id = Format.angkaDari(kata);
            Peminjaman p = id > 0 ? peminjamanDao.cariById(id) : null;
            if (p != null && !p.isAktif()) {
                throw new AturanException("Peminjaman " + Format.kodePinjam(p.getIdPinjam())
                        + " sudah dikembalikan pada " + Format.tanggal(p.getTanggalKembali()) + ".");
            }
            throw new AturanException("Tidak ada peminjaman aktif untuk \"" + kata.trim() + "\".");
        }
        return hasil;
    }

    private void cekAnggotaAktif(HasilValidasi h, Anggota a) {
        if (a == null) {
            h.tambah("Anggota: tidak ditemukan", false, "Anggota tidak ditemukan.");
            return;
        }
        h.tambah("Anggota: " + a.getNamaLengkap() + ", " + (a.isStatusAktif() ? "aktif" : "nonaktif"),
                a.isStatusAktif(), "Akun anggota nonaktif.");
    }

    private void cekBatasPinjaman(HasilValidasi h, Anggota a, ParameterSistem p) {
        if (a == null) {
            return;
        }
        int aktif = peminjamanDao.hitungAktifByAnggota(a.getIdAnggota());
        h.tambah("Pinjaman aktif: " + aktif + " dari " + p.getBatasMaksBuku(), aktif < p.getBatasMaksBuku(),
                "Pinjaman aktif sudah mencapai batas " + p.getBatasMaksBuku() + " buku.");
    }

    private void cekDenda(HasilValidasi h, Anggota a) {
        if (a == null) {
            return;
        }
        double total = dendaDao.totalBelumLunasByAnggota(a.getIdAnggota());
        boolean ada = dendaDao.hitungBelumLunasByAnggota(a.getIdAnggota()) > 0;
        h.tambah("Denda Belum Lunas: " + Format.rupiah(total), !ada,
                "Anggota memiliki denda Belum Lunas sebesar " + Format.rupiah(total) + ".");
    }

    private void cekJudulSama(HasilValidasi h, Anggota a, Buku b) {
        if (a == null || b == null) {
            return;
        }
        boolean sama = peminjamanDao.hitungIsbnAktifByAnggota(a.getIdAnggota(), b.getIsbn()) > 0;
        h.tambah("Judul sama sedang dipinjam: " + (sama ? "ya" : "tidak"), !sama,
                "Anggota sedang meminjam eksemplar lain dengan ISBN yang sama.");
    }

    /** Lima pemeriksaan aturan peminjaman pada Subbab 4.4.1 beserta kepemilikan antrean. */
    public HasilValidasi periksaPeminjaman(Anggota a, Buku b, ParameterSistem param, LocalDate hariIni) {
        HasilValidasi h = new HasilValidasi();
        cekAnggotaAktif(h, a);
        cekBatasPinjaman(h, a, param);
        cekDenda(h, a);
        cekJudulSama(h, a, b);
        if (b == null) {
            h.tambah("Status buku: tidak ditemukan", false, "Buku tidak ditemukan.");
            return h;
        }
        boolean pemilik = false;
        if (b.isDicadangkan() && a != null) {
            Antrean q = antreanDao.aktifByAnggotaBuku(a.getIdAnggota(), b.getIdBuku());
            pemilik = q != null && Antrean.SIAP_DIAMBIL.equals(q.getStatusAntrean())
                    && (q.getBatasAmbil() == null || !q.getBatasAmbil().isBefore(hariIni));
        }
        boolean bisa = b.isTersedia() || (b.isDicadangkan() && pemilik);
        String pesan = b.isDipinjam() ? "Buku sedang dipinjam."
                : b.isRusak() ? "Buku berstatus Rusak."
                : "Buku dicadangkan bagi anggota lain yang sedang mengantre.";
        h.tambah("Status buku: " + b.getStatusBuku(), bisa, pesan);
        if (b.isDicadangkan()) {
            h.tambah("Antrean Siap Diambil: " + (pemilik ? "milik anggota ini" : "bukan milik anggota ini"), pemilik, null);
        }
        return h;
    }

    public HasilValidasi periksaPeminjaman(Anggota a, Buku b) {
        return periksaPeminjaman(a, b, parameter(), Waktu.hariIni());
    }

    /** Mencatat peminjaman dengan tanggal hari itu. Seluruh langkah berjalan dalam satu transaksi. */
    public Peminjaman catatPeminjaman(int idAnggota, int idBuku, int idPetugas) {
        return KoneksiDatabase.dalamTransaksi(() -> {
            anggotaDao.kunci(idAnggota);
            Buku b = bukuDao.kunci(idBuku);
            if (b != null && b.isDicadangkan()) {
                antreanService.prosesAntrean(idBuku, Waktu.hariIni());
                b = bukuDao.cariById(idBuku);
            }
            Anggota a = anggotaDao.cariById(idAnggota);
            ParameterSistem param = parameter();
            LocalDate hariIni = Waktu.hariIni();
            periksaPeminjaman(a, b, param, hariIni).pastikanLolos("Peminjaman ditolak:");

            Peminjaman p = new Peminjaman();
            p.setIdAnggota(idAnggota);
            p.setIdBuku(idBuku);
            p.setIdPetugas(idPetugas);
            p.setTanggalPinjam(hariIni);
            p.setTanggalJatuhTempo(p.hitungJatuhTempo(param));
            p.setStatusPinjam(Peminjaman.DIPINJAM);
            p.setIdPinjam(peminjamanDao.tambah(p));
            bukuDao.ubahStatus(idBuku, Buku.DIPINJAM);
            Antrean q = antreanDao.aktifByAnggotaBuku(idAnggota, idBuku);
            if (q != null) {
                q.tandaiSelesai();
                antreanDao.simpanStatus(q);
            }
            return peminjamanDao.cariById(p.getIdPinjam());
        });
    }

    /**
     * Mencatat pengembalian: menandai peminjaman, membuat denda bila terlambat, lalu memperbarui status buku
     * dan antrean sesuai kondisi buku. Mengembalikan denda yang terbit, atau null bila tidak terlambat.
     */
    public Denda catatPengembalian(int idPinjam, LocalDate tanggalKembali, String kondisi, boolean langsungLunas,
                                   int idPetugas) {
        return KoneksiDatabase.dalamTransaksi(() -> {
            Peminjaman p = peminjamanDao.cariById(idPinjam);
            if (p == null) {
                throw new AturanException("Peminjaman tidak ditemukan.");
            }
            if (!p.isAktif()) {
                throw new AturanException("Peminjaman " + Format.kodePinjam(idPinjam) + " sudah dikembalikan pada "
                        + Format.tanggal(p.getTanggalKembali()) + ".");
            }
            bukuDao.kunci(p.getIdBuku());
            if (tanggalKembali != null && tanggalKembali.isAfter(Waktu.hariIni())) {
                throw new AturanException("Tanggal kembali tidak boleh lebih akhir daripada hari ini.");
            }
            ParameterSistem param = parameter();
            p.tandaiDikembalikan(tanggalKembali, kondisi);
            peminjamanDao.simpanPengembalian(p);

            Denda denda = null;
            if (p.hitungHariTerlambat() > 0) {
                denda = dendaService.buatDenda(p, tanggalKembali, param, langsungLunas, idPetugas);
            }
            if (Peminjaman.RUSAK.equals(kondisi)) {
                bukuDao.ubahStatus(p.getIdBuku(), Buku.RUSAK);
                antreanService.batalkanSemuaUntukBuku(p.getIdBuku());
            } else {
                bukuDao.ubahStatus(p.getIdBuku(), Buku.TERSEDIA);
                antreanService.prosesAntrean(p.getIdBuku(), tanggalKembali);
            }
            return denda;
        });
    }

    /**
     * Mencatat transaksi manual setelah gangguan listrik atau jaringan, dengan tanggal kejadian sebenarnya.
     * tanggalKembali boleh null bila buku belum kembali.
     */
    public Peminjaman catatSusulan(int idAnggota, int idBuku, LocalDate tanggalPinjam, LocalDate tanggalKembali,
                                   String kondisi, String catatan, int idPetugas) {
        if (catatan == null || catatan.isBlank()) {
            throw new AturanException("Catatan alasan susulan wajib diisi.");
        }
        LocalDate hariIni = Waktu.hariIni();
        if (tanggalPinjam == null) {
            throw new AturanException("Tanggal pinjam sebenarnya wajib diisi.");
        }
        if (tanggalPinjam.isAfter(hariIni)) {
            throw new AturanException("Tanggal pinjam tidak boleh lebih akhir daripada hari ini.");
        }
        if (tanggalKembali != null) {
            if (tanggalKembali.isAfter(hariIni)) {
                throw new AturanException("Tanggal kembali tidak boleh lebih akhir daripada hari ini.");
            }
            if (tanggalKembali.isBefore(tanggalPinjam)) {
                throw new AturanException("Tanggal kembali tidak boleh lebih awal daripada tanggal pinjam.");
            }
        }
        return KoneksiDatabase.dalamTransaksi(() -> {
            anggotaDao.kunci(idAnggota);
            Buku b = bukuDao.kunci(idBuku);
            Anggota a = anggotaDao.cariById(idAnggota);
            ParameterSistem param = parameter();

            HasilValidasi h = new HasilValidasi();
            cekAnggotaAktif(h, a);
            if (b == null) {
                h.tambah("Buku: tidak ditemukan", false, "Buku tidak ditemukan.");
            } else {
                h.tambah("Status buku: " + b.getStatusBuku(), b.isTersedia(),
                        "Buku harus berstatus Tersedia saat input susulan (status sekarang: " + b.getStatusBuku() + ").");
            }
            if (tanggalKembali == null) {
                cekBatasPinjaman(h, a, param);
                cekDenda(h, a);
                cekJudulSama(h, a, b);
            }
            h.pastikanLolos("Transaksi susulan ditolak:");

            Peminjaman p = new Peminjaman();
            p.setIdAnggota(idAnggota);
            p.setIdBuku(idBuku);
            p.setIdPetugas(idPetugas);
            p.setTanggalPinjam(tanggalPinjam);
            p.setTanggalJatuhTempo(p.hitungJatuhTempo(param));
            p.setSusulan(true);
            p.setCatatanSusulan(catatan.trim());
            if (tanggalKembali == null) {
                p.setStatusPinjam(p.isTerlambat(hariIni) ? Peminjaman.TERLAMBAT : Peminjaman.DIPINJAM);
                p.setIdPinjam(peminjamanDao.tambah(p));
                bukuDao.ubahStatus(idBuku, Buku.DIPINJAM);
            } else {
                p.tandaiDikembalikan(tanggalKembali, kondisi == null || kondisi.isBlank() ? Peminjaman.BAIK : kondisi);
                p.setIdPinjam(peminjamanDao.tambah(p));
                if (p.hitungHariTerlambat() > 0) {
                    dendaService.buatDenda(p, tanggalKembali, param, false, idPetugas);
                }
            }
            return peminjamanDao.cariById(p.getIdPinjam());
        });
    }
}
