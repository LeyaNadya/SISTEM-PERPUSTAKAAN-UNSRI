package service;

import config.Format;
import config.Waktu;
import dao.DendaDao;
import dao.LaporanDao;
import dao.PeminjamanDao;
import model.AturanException;
import model.Denda;
import model.Peminjaman;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Dashboard, riwayat anggota, serta laporan yang dapat dicetak atau diekspor. */
public class LaporanService {
    public static final String LAPORAN_PEMINJAMAN = "Peminjaman";
    public static final String LAPORAN_PENGEMBALIAN = "Pengembalian";
    public static final String LAPORAN_DENDA = "Denda";

    private final LaporanDao laporanDao = new LaporanDao();
    private final PeminjamanDao peminjamanDao = new PeminjamanDao();
    private final DendaDao dendaDao = new DendaDao();

    /** Isi laporan: judul kolom dan baris yang sudah berformat teks. */
    public static class HasilLaporan {
        public String jenis;
        public LocalDate dari;
        public LocalDate sampai;
        public List<String> kolom = new ArrayList<>();
        public List<Object[]> baris = new ArrayList<>();
    }

    public static class RingkasanAnggota {
        public int pinjamanAktif;
        public int batas;
        public double dendaBelumLunas;
    }

    public Map<String, Integer> ringkasan() {
        peminjamanDao.perbaruiStatusTerlambat(Waktu.hariIni());
        return laporanDao.ringkasan(Waktu.hariIni());
    }

    public List<Peminjaman> peminjamanTerbaru(int jumlah) {
        return peminjamanDao.terbaru(jumlah);
    }

    public RingkasanAnggota ringkasanAnggota(int idAnggota, int batasMaks) {
        RingkasanAnggota r = new RingkasanAnggota();
        r.pinjamanAktif = peminjamanDao.hitungAktifByAnggota(idAnggota);
        r.batas = batasMaks;
        r.dendaBelumLunas = dendaDao.totalBelumLunasByAnggota(idAnggota);
        return r;
    }

    public List<Peminjaman> riwayatAnggota(int idAnggota) {
        peminjamanDao.perbaruiStatusTerlambat(Waktu.hariIni());
        return peminjamanDao.riwayatByAnggota(idAnggota);
    }

    public static String teksDenda(Denda d, String kosong) {
        return d == null ? kosong : Format.rupiah(d.getTotalDenda()) + " " + d.getStatusBayar();
    }

    public HasilLaporan susun(String jenis, LocalDate dari, LocalDate sampai) {
        if (dari == null || sampai == null) {
            throw new AturanException("Tanggal awal dan tanggal akhir wajib diisi.");
        }
        if (dari.isAfter(sampai)) {
            throw new AturanException("Tanggal awal tidak boleh lebih akhir daripada tanggal akhir.");
        }
        HasilLaporan h = new HasilLaporan();
        h.jenis = jenis;
        h.dari = dari;
        h.sampai = sampai;
        if (LAPORAN_DENDA.equals(jenis)) {
            h.kolom = List.of("ID Denda", "ID Pinjam", "Anggota", "Hari Terlambat", "Tarif", "Total", "Status");
            for (Peminjaman p : laporanDao.dendaBerdasarkanTanggalKembali(dari, sampai)) {
                Denda d = p.getDenda();
                h.baris.add(new Object[]{Format.kodeDenda(d.getIdDenda()), Format.kodePinjam(p.getIdPinjam()),
                        p.getNamaAnggota(), d.getJumlahHariTerlambat(), Format.rupiah(d.getTarifHarian()),
                        Format.rupiah(d.getTotalDenda()), d.getStatusBayar()});
            }
            return h;
        }
        List<Peminjaman> data;
        if (LAPORAN_PEMINJAMAN.equals(jenis)) {
            data = laporanDao.peminjamanBerdasarkanTanggalPinjam(dari, sampai);
        } else if (LAPORAN_PENGEMBALIAN.equals(jenis)) {
            data = laporanDao.peminjamanBerdasarkanTanggalKembali(dari, sampai);
        } else {
            throw new AturanException("Jenis laporan tidak dikenal.");
        }
        h.kolom = List.of("ID Pinjam", "Anggota", "Judul Buku", "Tgl Pinjam", "Tgl Kembali", "Denda");
        for (Peminjaman p : data) {
            h.baris.add(new Object[]{Format.kodePinjam(p.getIdPinjam()), p.getNamaAnggota(), p.getJudulBuku(),
                    Format.tanggal(p.getTanggalPinjam()), Format.tanggal(p.getTanggalKembali(), "-"),
                    p.getDenda() == null ? "Rp0" : Format.rupiah(p.getDenda().getTotalDenda())});
        }
        return h;
    }

    /** Menyusun teks CSV dengan tanda kutip ganda pada setiap isian. */
    public static String keCsv(HasilLaporan h) {
        StringBuilder sb = new StringBuilder();
        sb.append(String.join(",", h.kolom.stream().map(LaporanService::kutip).toList())).append("\r\n");
        for (Object[] baris : h.baris) {
            List<String> sel = new ArrayList<>();
            for (Object o : baris) {
                sel.add(kutip(String.valueOf(o)));
            }
            sb.append(String.join(",", sel)).append("\r\n");
        }
        return sb.toString();
    }

    private static String kutip(String s) {
        return "\"" + s.replace("\"", "\"\"") + "\"";
    }

}
