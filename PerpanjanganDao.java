package dao;

import model.Perpanjangan;

import java.util.List;

/** Akses tabel perpanjangan. */
public class PerpanjanganDao extends BaseDao {

    public int tambah(Perpanjangan p) {
        return sisip("INSERT INTO perpanjangan (id_pinjam, id_petugas, tanggal_perpanjangan, jatuh_tempo_baru) "
                        + "VALUES (?, ?, ?, ?)",
                p.getIdPinjam(), p.getIdPetugas(), p.getTanggalPerpanjangan(), p.getJatuhTempoBaru());
    }

    public List<Perpanjangan> byPinjam(int idPinjam) {
        return daftar("SELECT x.id_perpanjangan, x.id_pinjam, x.id_petugas, x.tanggal_perpanjangan, "
                        + "x.jatuh_tempo_baru, u.username AS nama_petugas FROM perpanjangan x "
                        + "JOIN users u ON u.id_user = x.id_petugas WHERE x.id_pinjam = ? ORDER BY x.id_perpanjangan",
                rs -> {
                    Perpanjangan p = new Perpanjangan();
                    p.setIdPerpanjangan(rs.getInt("id_perpanjangan"));
                    p.setIdPinjam(rs.getInt("id_pinjam"));
                    p.setIdPetugas(rs.getInt("id_petugas"));
                    p.setTanggalPerpanjangan(tgl(rs, "tanggal_perpanjangan"));
                    p.setJatuhTempoBaru(tgl(rs, "jatuh_tempo_baru"));
                    p.setNamaPetugas(rs.getString("nama_petugas"));
                    return p;
                }, idPinjam);
    }
}
