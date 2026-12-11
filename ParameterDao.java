package dao;

import model.ParameterSistem;

import java.util.List;

/** Akses tabel parameter_sistem. Setiap perubahan disimpan sebagai versi baru. */
public class ParameterDao extends BaseDao {
    private static final String DASAR = "SELECT id_parameter, id_user, durasi_pinjam_hari, durasi_perpanjangan_hari, "
            + "batas_total_hari, tarif_denda_harian, batas_maks_buku, batas_ambil_antrean_hari, tanggal_berlaku, "
            + "status_aktif FROM parameter_sistem";

    private static final Pemeta<ParameterSistem> PEMETA = rs -> {
        ParameterSistem p = new ParameterSistem();
        p.setIdParameter(rs.getInt("id_parameter"));
        p.setIdUser(rs.getInt("id_user"));
        p.setDurasiPinjamHari(rs.getInt("durasi_pinjam_hari"));
        p.setDurasiPerpanjanganHari(rs.getInt("durasi_perpanjangan_hari"));
        p.setBatasTotalHari(rs.getInt("batas_total_hari"));
        p.setTarifDendaHarian(rs.getDouble("tarif_denda_harian"));
        p.setBatasMaksBuku(rs.getInt("batas_maks_buku"));
        p.setBatasAmbilAntreanHari(rs.getInt("batas_ambil_antrean_hari"));
        p.setTanggalBerlaku(waktu(rs, "tanggal_berlaku"));
        p.setStatusAktif(rs.getInt("status_aktif") == 1);
        return p;
    };

    public ParameterSistem aktif() {
        return satu(DASAR + " WHERE status_aktif = 1 ORDER BY id_parameter DESC LIMIT 1", PEMETA);
    }

    public List<ParameterSistem> riwayat() {
        return daftar(DASAR + " ORDER BY id_parameter DESC", PEMETA);
    }

    public void nonaktifkanSemua() {
        ubah("UPDATE parameter_sistem SET status_aktif = 0 WHERE status_aktif = 1");
    }

    public int tambah(ParameterSistem p) {
        return sisip("INSERT INTO parameter_sistem (id_user, durasi_pinjam_hari, durasi_perpanjangan_hari, "
                        + "batas_total_hari, tarif_denda_harian, batas_maks_buku, batas_ambil_antrean_hari, "
                        + "tanggal_berlaku, status_aktif) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)",
                p.getIdUser(), p.getDurasiPinjamHari(), p.getDurasiPerpanjanganHari(), p.getBatasTotalHari(),
                p.getTarifDendaHarian(), p.getBatasMaksBuku(), p.getBatasAmbilAntreanHari(), p.getTanggalBerlaku(),
                p.isStatusAktif());
    }
}
