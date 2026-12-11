package dao;

import model.Denda;
import model.Peminjaman;

import java.time.LocalDate;
import java.util.List;

/** Akses tabel peminjaman beserta data anggota, buku, petugas, dan denda yang terkait. */
public class PeminjamanDao extends BaseDao {
    static final String DASAR = "SELECT p.id_pinjam, p.id_anggota, p.id_buku, p.id_petugas, p.tanggal_pinjam, "
            + "p.tanggal_jatuh_tempo, p.tanggal_kembali, p.is_susulan, p.catatan_susulan, p.kondisi_buku, "
            + "p.status_pinjam, ua.nama_lengkap AS nama_anggota, a.nomor_identitas, b.judul, b.isbn, "
            + "up.username AS nama_petugas, d.id_denda, d.jumlah_hari_terlambat, d.tarif_harian, d.total_denda, "
            + "d.status_bayar, d.tanggal_bayar FROM peminjaman p "
            + "JOIN anggota a ON a.id_anggota = p.id_anggota JOIN users ua ON ua.id_user = a.id_user "
            + "JOIN buku b ON b.id_buku = p.id_buku LEFT JOIN users up ON up.id_user = p.id_petugas "
            + "LEFT JOIN denda d ON d.id_pinjam = p.id_pinjam";

    static final Pemeta<Peminjaman> PEMETA = rs -> {
        Peminjaman p = new Peminjaman();
        p.setIdPinjam(rs.getInt("id_pinjam"));
        p.setIdAnggota(rs.getInt("id_anggota"));
        p.setIdBuku(rs.getInt("id_buku"));
        p.setIdPetugas(rs.getInt("id_petugas"));
        p.setTanggalPinjam(tgl(rs, "tanggal_pinjam"));
        p.setTanggalJatuhTempo(tgl(rs, "tanggal_jatuh_tempo"));
        p.setTanggalKembali(tgl(rs, "tanggal_kembali"));
        p.setSusulan(rs.getInt("is_susulan") == 1);
        p.setCatatanSusulan(rs.getString("catatan_susulan"));
        p.setKondisiBuku(rs.getString("kondisi_buku"));
        p.setStatusPinjam(rs.getString("status_pinjam"));
        p.setNamaAnggota(rs.getString("nama_anggota"));
        p.setNomorIdentitas(rs.getString("nomor_identitas"));
        p.setJudulBuku(rs.getString("judul"));
        p.setIsbnBuku(rs.getString("isbn"));
        p.setNamaPetugas(rs.getString("nama_petugas"));
        int idDenda = rs.getInt("id_denda");
        if (!rs.wasNull()) {
            Denda d = new Denda();
            d.setIdDenda(idDenda);
            d.setIdPinjam(p.getIdPinjam());
            d.setJumlahHariTerlambat(rs.getInt("jumlah_hari_terlambat"));
            d.setTarifHarian(rs.getDouble("tarif_harian"));
            d.setTotalDenda(rs.getDouble("total_denda"));
            d.setStatusBayar(rs.getString("status_bayar"));
            d.setTanggalBayar(tgl(rs, "tanggal_bayar"));
            d.setNamaAnggota(p.getNamaAnggota());
            d.setNomorIdentitas(p.getNomorIdentitas());
            p.setDenda(d);
        }
        return p;
    };

    public Peminjaman cariById(int idPinjam) {
        return satu(DASAR + " WHERE p.id_pinjam = ?", PEMETA, idPinjam);
    }

    /** Peminjaman yang belum kembali, dicari dengan ID pinjam atau nomor identitas anggota. */
    public List<Peminjaman> aktifByKata(String kata) {
        return daftar(DASAR + " WHERE p.tanggal_kembali IS NULL AND (a.nomor_identitas = ? OR p.id_pinjam = ?) "
                        + "ORDER BY p.id_pinjam",
                PEMETA, kata.trim(), config.Format.angkaDari(kata));
    }

    public List<Peminjaman> aktifByAnggota(int idAnggota) {
        return daftar(DASAR + " WHERE p.tanggal_kembali IS NULL AND p.id_anggota = ? ORDER BY p.id_pinjam",
                PEMETA, idAnggota);
    }

    public List<Peminjaman> riwayatByAnggota(int idAnggota) {
        return daftar(DASAR + " WHERE p.id_anggota = ? ORDER BY p.id_pinjam DESC", PEMETA, idAnggota);
    }

    public List<Peminjaman> terbaru(int jumlah) {
        return daftar(DASAR + " ORDER BY p.id_pinjam DESC LIMIT ?", PEMETA, jumlah);
    }

    public int hitungAktifByAnggota(int idAnggota) {
        return hitung("SELECT COUNT(*) FROM peminjaman WHERE id_anggota = ? AND tanggal_kembali IS NULL", idAnggota);
    }

    public int hitungIsbnAktifByAnggota(int idAnggota, String isbn) {
        return hitung("SELECT COUNT(*) FROM peminjaman p JOIN buku b ON b.id_buku = p.id_buku "
                + "WHERE p.id_anggota = ? AND p.tanggal_kembali IS NULL AND b.isbn = ?", idAnggota, isbn);
    }

    public boolean adaPinjamAktif(int idAnggota, int idBuku) {
        return hitung("SELECT COUNT(*) FROM peminjaman WHERE id_anggota = ? AND id_buku = ? AND tanggal_kembali IS NULL",
                idAnggota, idBuku) > 0;
    }

    public int hitungRiwayatByAnggota(int idAnggota) {
        return hitung("SELECT COUNT(*) FROM peminjaman WHERE id_anggota = ?", idAnggota);
    }

    public int hitungByBuku(int idBuku) {
        return hitung("SELECT COUNT(*) FROM peminjaman WHERE id_buku = ?", idBuku);
    }

    public int tambah(Peminjaman p) {
        return sisip("INSERT INTO peminjaman (id_anggota, id_buku, id_petugas, tanggal_pinjam, tanggal_jatuh_tempo, "
                        + "tanggal_kembali, is_susulan, catatan_susulan, kondisi_buku, status_pinjam) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
                p.getIdAnggota(), p.getIdBuku(), p.getIdPetugas(), p.getTanggalPinjam(), p.getTanggalJatuhTempo(),
                p.getTanggalKembali(), p.isSusulan(), p.getCatatanSusulan(), p.getKondisiBuku(), p.getStatusPinjam());
    }

    public void simpanPengembalian(Peminjaman p) {
        ubah("UPDATE peminjaman SET tanggal_kembali = ?, kondisi_buku = ?, status_pinjam = ? WHERE id_pinjam = ?",
                p.getTanggalKembali(), p.getKondisiBuku(), p.getStatusPinjam(), p.getIdPinjam());
    }

    public void simpanJatuhTempo(Peminjaman p) {
        ubah("UPDATE peminjaman SET tanggal_jatuh_tempo = ?, status_pinjam = ? WHERE id_pinjam = ?",
                p.getTanggalJatuhTempo(), p.getStatusPinjam(), p.getIdPinjam());
    }

    /** Menandai Terlambat pada peminjaman yang belum kembali dan sudah melewati jatuh tempo. */
    public int perbaruiStatusTerlambat(LocalDate hariIni) {
        return ubah("UPDATE peminjaman SET status_pinjam = 'Terlambat' WHERE tanggal_kembali IS NULL "
                + "AND tanggal_jatuh_tempo < ? AND status_pinjam = 'Dipinjam'", hariIni);
    }
}
