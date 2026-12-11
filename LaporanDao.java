package dao;

import model.Peminjaman;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Kueri agregat untuk dashboard dan laporan per rentang tanggal. */
public class LaporanDao extends BaseDao {

    /** Ringkasan dashboard dengan urutan tetap sesuai delapan kartu. */
    public Map<String, Integer> ringkasan(LocalDate hariIni) {
        Map<String, Integer> r = new LinkedHashMap<>();
        r.put("Buku Tersedia", hitung("SELECT COUNT(*) FROM buku WHERE status_buku = 'Tersedia'"));
        r.put("Buku Dipinjam", hitung("SELECT COUNT(*) FROM buku WHERE status_buku = 'Dipinjam'"));
        r.put("Buku Dicadangkan", hitung("SELECT COUNT(*) FROM buku WHERE status_buku = 'Dicadangkan'"));
        r.put("Buku Rusak", hitung("SELECT COUNT(*) FROM buku WHERE status_buku = 'Rusak'"));
        r.put("Jatuh Tempo Hari Ini", hitung(
                "SELECT COUNT(*) FROM peminjaman WHERE tanggal_kembali IS NULL AND tanggal_jatuh_tempo = ?", hariIni));
        r.put("Peminjaman Terlambat", hitung(
                "SELECT COUNT(*) FROM peminjaman WHERE tanggal_kembali IS NULL AND tanggal_jatuh_tempo < ?", hariIni));
        r.put("Antrean Aktif", hitung(
                "SELECT COUNT(*) FROM antrean WHERE status_antrean IN ('Menunggu', 'Siap Diambil')"));
        r.put("Denda Belum Lunas", hitung("SELECT COUNT(*) FROM denda WHERE status_bayar = 'Belum Lunas'"));
        return r;
    }

    public List<Peminjaman> peminjamanBerdasarkanTanggalPinjam(LocalDate dari, LocalDate sampai) {
        return daftar(PeminjamanDao.DASAR + " WHERE p.tanggal_pinjam BETWEEN ? AND ? ORDER BY p.id_pinjam",
                PeminjamanDao.PEMETA, dari, sampai);
    }

    public List<Peminjaman> peminjamanBerdasarkanTanggalKembali(LocalDate dari, LocalDate sampai) {
        return daftar(PeminjamanDao.DASAR + " WHERE p.tanggal_kembali BETWEEN ? AND ? ORDER BY p.id_pinjam",
                PeminjamanDao.PEMETA, dari, sampai);
    }

    /** Peminjaman yang menimbulkan denda dan dikembalikan pada rentang tanggal. */
    public List<Peminjaman> dendaBerdasarkanTanggalKembali(LocalDate dari, LocalDate sampai) {
        return daftar(PeminjamanDao.DASAR + " WHERE d.id_denda IS NOT NULL AND p.tanggal_kembali BETWEEN ? AND ? "
                + "ORDER BY p.id_pinjam", PeminjamanDao.PEMETA, dari, sampai);
    }

    public double totalDendaBelumLunas() {
        return jumlah("SELECT COALESCE(SUM(total_denda), 0) FROM denda WHERE status_bayar = 'Belum Lunas'");
    }

}
