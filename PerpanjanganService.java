package service;

import config.Format;
import config.KoneksiDatabase;
import config.Waktu;
import dao.AntreanDao;
import dao.BukuDao;
import dao.ParameterDao;
import dao.PeminjamanDao;
import dao.PerpanjanganDao;
import model.AturanException;
import model.ParameterSistem;
import model.Peminjaman;
import model.Perpanjangan;

import java.time.LocalDate;
import java.util.List;

/** Perpanjangan masa pinjam. */
public class PerpanjanganService {
    private final PeminjamanDao peminjamanDao = new PeminjamanDao();
    private final PerpanjanganDao perpanjanganDao = new PerpanjanganDao();
    private final AntreanDao antreanDao = new AntreanDao();
    private final BukuDao bukuDao = new BukuDao();
    private final ParameterDao parameterDao = new ParameterDao();

    private ParameterSistem parameter() {
        ParameterSistem p = parameterDao.aktif();
        return p != null ? p : ParameterSistem.bawaan();
    }

    public ParameterSistem parameterAktif() {
        return parameter();
    }

    /** Tiga pemeriksaan perpanjangan pada Subbab 4.4.2. */
    public HasilValidasi periksa(Peminjaman p, ParameterSistem param, LocalDate hariIni) {
        HasilValidasi h = new HasilValidasi();
        h.tambah("Status bukan Terlambat", p.isAktif() && !p.isTerlambat(hariIni),
                p.isAktif() ? "Peminjaman sudah melewati jatuh tempo (Terlambat)." : "Peminjaman sudah dikembalikan.");
        int antrean = antreanDao.hitungAktifByBuku(p.getIdBuku());
        h.tambah("Tidak ada antrean pada buku", antrean == 0, "Buku memiliki " + antrean + " antrean aktif.");
        long total = p.hitungTotalHari(p.hitungJatuhTempoBaru(param));
        h.tambah("Total masa pinjam " + total + " dari " + param.getBatasTotalHari() + " hari",
                total <= param.getBatasTotalHari(),
                "Total masa pinjam " + total + " hari melebihi batas " + param.getBatasTotalHari() + " hari.");
        return h;
    }

    public HasilValidasi periksa(Peminjaman p) {
        return periksa(p, parameter(), Waktu.hariIni());
    }

    public List<Perpanjangan> riwayat(int idPinjam) {
        return perpanjanganDao.byPinjam(idPinjam);
    }

    /** Memperpanjang masa pinjam dan mencatat petugas pemroses. */
    public Perpanjangan prosesPerpanjangan(int idPinjam, int idPetugas) {
        return KoneksiDatabase.dalamTransaksi(() -> {
            Peminjaman p = peminjamanDao.cariById(idPinjam);
            if (p == null) {
                throw new AturanException("Peminjaman tidak ditemukan.");
            }
            if (!p.isAktif()) {
                throw new AturanException("Peminjaman " + Format.kodePinjam(idPinjam) + " sudah dikembalikan.");
            }
            bukuDao.kunci(p.getIdBuku());
            ParameterSistem param = parameter();
            LocalDate hariIni = Waktu.hariIni();
            periksa(p, param, hariIni).pastikanLolos("Perpanjangan ditolak:");
            if (!p.validasiPerpanjangan(param, hariIni)) {
                throw new AturanException("Perpanjangan ditolak: syarat masa pinjam tidak terpenuhi.");
            }
            Perpanjangan x = new Perpanjangan();
            x.setIdPinjam(idPinjam);
            x.setIdPetugas(idPetugas);
            x.setTanggalPerpanjangan(hariIni);
            x.setJatuhTempoBaru(p.hitungJatuhTempoBaru(param));
            x.setIdPerpanjangan(perpanjanganDao.tambah(x));
            p.perbaruiJatuhTempo(x.getJatuhTempoBaru());
            peminjamanDao.simpanJatuhTempo(p);
            return x;
        });
    }
}
