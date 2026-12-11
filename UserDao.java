package dao;

import model.Admin;
import model.Anggota;
import model.PetugasSirkulasi;
import model.Pengguna;

import java.util.List;

/** Akses tabel users. */
public class UserDao extends BaseDao {
    private static final String DASAR = "SELECT id_user, username, password_hash, nama_lengkap, role, "
            + "bagian_layanan, status_aktif FROM users";

    private static final Pemeta<Pengguna> PEMETA = rs -> {
        String role = rs.getString("role");
        Pengguna p = "Admin".equals(role) ? new Admin() : "Petugas".equals(role) ? new PetugasSirkulasi() : new Anggota();
        p.setIdUser(rs.getInt("id_user"));
        p.setUsername(rs.getString("username"));
        p.setPasswordHash(rs.getString("password_hash"));
        p.setNamaLengkap(rs.getString("nama_lengkap"));
        p.setRole(role);
        p.setBagianLayanan(rs.getString("bagian_layanan"));
        p.setStatusAktif(rs.getInt("status_aktif") == 1);
        return p;
    };

    public Pengguna cariByUsername(String username) {
        return satu(DASAR + " WHERE username = ?", PEMETA, username);
    }

    public Pengguna cariById(int idUser) {
        return satu(DASAR + " WHERE id_user = ?", PEMETA, idUser);
    }

    public List<Pengguna> cari(String kata) {
        return daftar(DASAR + " WHERE username LIKE ? OR nama_lengkap LIKE ? ORDER BY id_user",
                PEMETA, suka(kata), suka(kata));
    }

    public int hitung() {
        return hitung("SELECT COUNT(*) FROM users");
    }

    public boolean usernameAda(String username, int kecualiIdUser) {
        return hitung("SELECT COUNT(*) FROM users WHERE username = ? AND id_user <> ?", username, kecualiIdUser) > 0;
    }

    public int tambah(Pengguna p) {
        return sisip("INSERT INTO users (username, password_hash, nama_lengkap, role, bagian_layanan, status_aktif) "
                        + "VALUES (?, ?, ?, ?, ?, ?)",
                p.getUsername(), p.getPasswordHash(), p.getNamaLengkap(), p.getRole(), p.getBagianLayanan(), p.isStatusAktif());
    }

    public void ubah(Pengguna p) {
        ubah("UPDATE users SET username = ?, nama_lengkap = ?, bagian_layanan = ? WHERE id_user = ?",
                p.getUsername(), p.getNamaLengkap(), p.getBagianLayanan(), p.getIdUser());
    }

    public void ubahHash(int idUser, String hash) {
        ubah("UPDATE users SET password_hash = ? WHERE id_user = ?", hash, idUser);
    }

    public void setAktif(int idUser, boolean aktif) {
        ubah("UPDATE users SET status_aktif = ? WHERE id_user = ?", aktif, idUser);
    }

    public void hapus(int idUser) {
        ubah("DELETE FROM users WHERE id_user = ?", idUser);
    }
}
