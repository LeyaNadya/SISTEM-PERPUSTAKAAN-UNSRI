package dao;

import model.Denda;

import java.util.List;

/** Akses tabel denda. */
public class DendaDao extends BaseDao {
    private static final String DASAR = "SELECT d.id_denda, d.id_pinjam, d.jumlah_hari_terlambat, d.tarif_harian, "
            + "d.total_denda, d.status_bayar, d.tanggal_bayar, d.id_petugas_bayar, ua.nama_lengkap AS nama_anggota, "
            + "a.nomor_identitas FROM denda d JOIN peminjaman p ON p.id_pinjam = d.id_pinjam "
            + "JOIN anggota a ON a.id_anggota = p.id_anggota JOIN users ua ON ua.id_user = a.id_user";

    private static final Pemeta<Denda> PEMETA = rs -> {
        Denda d = new Denda();
        d.setIdDenda(rs.getInt("id_denda"));
        d.setIdPinjam(rs.getInt("id_pinjam"));
        d.setJumlahHariTerlambat(rs.getInt("jumlah_hari_terlambat"));
        d.setTarifHarian(rs.getDouble("tarif_harian"));
        d.setTotalDenda(rs.getDouble("total_denda"));
        d.setStatusBayar(rs.getString("status_bayar"));
        d.setTanggalBayar(tgl(rs, "tanggal_bayar"));
        d.setIdPetugasBayar(rs.getInt("id_petugas_bayar"));
        d.setNamaAnggota(rs.getString("nama_anggota"));
        d.setNomorIdentitas(rs.getString("nomor_identitas"));
        return d;
    };

    public int tambah(Denda d) {
        return sisip("INSERT INTO denda (id_pinjam, jumlah_hari_terlambat, tarif_harian, total_denda, status_bayar, "
                        + "tanggal_bayar, id_petugas_bayar) VALUES (?, ?, ?, ?, ?, ?, ?)",
                d.getIdPinjam(), d.getJumlahHariTerlambat(), d.getTarifHarian(), d.getTotalDenda(), d.getStatusBayar(),
                d.getTanggalBayar(), d.getIdPetugasBayar() == 0 ? null : d.getIdPetugasBayar());
    }

    public Denda cariById(int idDenda) {
        return satu(DASAR + " WHERE d.id_denda = ?", PEMETA, idDenda);
    }

    public Denda cariByPinjam(int idPinjam) {
        return satu(DASAR + " WHERE d.id_pinjam = ?", PEMETA, idPinjam);
    }

    /** Denda milik anggota (nomor identitas) atau denda dari satu ID pinjam. */
    public List<Denda> cariByKata(String kata) {
        return daftar(DASAR + " WHERE a.nomor_identitas = ? OR d.id_pinjam = ? ORDER BY d.id_denda DESC",
                PEMETA, kata.trim(), config.Format.angkaDari(kata));
    }

    public void simpanPelunasan(Denda d) {
        ubah("UPDATE denda SET status_bayar = ?, tanggal_bayar = ?, id_petugas_bayar = ? WHERE id_denda = ?",
                d.getStatusBayar(), d.getTanggalBayar(), d.getIdPetugasBayar(), d.getIdDenda());
    }

    public int hitungBelumLunasByAnggota(int idAnggota) {
        return hitung("SELECT COUNT(*) FROM denda d JOIN peminjaman p ON p.id_pinjam = d.id_pinjam "
                + "WHERE p.id_anggota = ? AND d.status_bayar = 'Belum Lunas'", idAnggota);
    }

    public double totalBelumLunasByAnggota(int idAnggota) {
        return jumlah("SELECT COALESCE(SUM(d.total_denda), 0) FROM denda d JOIN peminjaman p ON p.id_pinjam = d.id_pinjam "
                + "WHERE p.id_anggota = ? AND d.status_bayar = 'Belum Lunas'", idAnggota);
    }
}
