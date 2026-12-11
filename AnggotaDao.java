package dao;

import model.Anggota;

import java.util.List;

/** Akses tabel anggota (digabung dengan users untuk data akun). */
public class AnggotaDao extends BaseDao {
    private static final String DASAR = "SELECT a.id_anggota, a.id_user, a.nomor_identitas, a.jenis_anggota, "
            + "a.nomor_kpm, a.alamat, a.telepon, u.username, u.password_hash, u.nama_lengkap, u.role, "
            + "u.bagian_layanan, u.status_aktif FROM anggota a JOIN users u ON u.id_user = a.id_user";

    static final Pemeta<Anggota> PEMETA = rs -> {
        Anggota a = new Anggota();
        a.setIdAnggota(rs.getInt("id_anggota"));
        a.setIdUser(rs.getInt("id_user"));
        a.setNomorIdentitas(rs.getString("nomor_identitas"));
        a.setJenisAnggota(rs.getString("jenis_anggota"));
        a.setNomorKpm(rs.getString("nomor_kpm"));
        a.setAlamat(rs.getString("alamat"));
        a.setTelepon(rs.getString("telepon"));
        a.setUsername(rs.getString("username"));
        a.setPasswordHash(rs.getString("password_hash"));
        a.setNamaLengkap(rs.getString("nama_lengkap"));
        a.setRole(rs.getString("role"));
        a.setBagianLayanan(rs.getString("bagian_layanan"));
        a.setStatusAktif(rs.getInt("status_aktif") == 1);
        return a;
    };

    public List<Anggota> cari(String kata) {
        return daftar(DASAR + " WHERE u.nama_lengkap LIKE ? OR a.nomor_identitas LIKE ? ORDER BY a.id_anggota",
                PEMETA, suka(kata), suka(kata));
    }

    public Anggota cariById(int idAnggota) {
        return satu(DASAR + " WHERE a.id_anggota = ?", PEMETA, idAnggota);
    }

    public Anggota cariByIdUser(int idUser) {
        return satu(DASAR + " WHERE a.id_user = ?", PEMETA, idUser);
    }

    public Anggota cariByIdentitas(String nomorIdentitas) {
        return satu(DASAR + " WHERE a.nomor_identitas = ?", PEMETA, nomorIdentitas);
    }

    /** Mengunci baris anggota selama transaksi berjalan. */
    public void kunci(int idAnggota) {
        satu("SELECT id_anggota FROM anggota WHERE id_anggota = ? FOR UPDATE", rs -> rs.getInt(1), idAnggota);
    }

    public boolean identitasAda(String nomorIdentitas, int kecualiIdAnggota) {
        return hitung("SELECT COUNT(*) FROM anggota WHERE nomor_identitas = ? AND id_anggota <> ?",
                nomorIdentitas, kecualiIdAnggota) > 0;
    }

    public int tambah(Anggota a) {
        return sisip("INSERT INTO anggota (id_user, nomor_identitas, jenis_anggota, nomor_kpm, alamat, telepon) "
                        + "VALUES (?, ?, ?, ?, ?, ?)",
                a.getIdUser(), a.getNomorIdentitas(), a.getJenisAnggota(), a.getNomorKpm(), a.getAlamat(), a.getTelepon());
    }

    public void ubah(Anggota a) {
        ubah("UPDATE anggota SET nomor_identitas = ?, jenis_anggota = ?, nomor_kpm = ?, alamat = ?, telepon = ? "
                        + "WHERE id_anggota = ?",
                a.getNomorIdentitas(), a.getJenisAnggota(), a.getNomorKpm(), a.getAlamat(), a.getTelepon(), a.getIdAnggota());
    }

    public void hapus(int idAnggota) {
        ubah("DELETE FROM anggota WHERE id_anggota = ?", idAnggota);
    }
}
