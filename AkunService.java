package service;

import config.KoneksiDatabase;
import dao.UserDao;
import model.Admin;
import model.AturanException;
import model.Pengguna;
import model.PetugasSirkulasi;

import java.util.List;

/** Pengelolaan akun Admin dan Petugas. Akun Anggota dibuat oleh AnggotaService. */
public class AkunService {
    private static final int SANDI_MINIMAL = 6;
    private final UserDao userDao = new UserDao();

    public List<Pengguna> cari(String kata) {
        return userDao.cari(kata);
    }

    public Pengguna cariById(int idUser) {
        return userDao.cariById(idUser);
    }

    static void periksaSandi(String sandi) {
        if (sandi == null || sandi.length() < SANDI_MINIMAL) {
            throw new AturanException("Kata sandi minimal " + SANDI_MINIMAL + " karakter.");
        }
    }

    public int tambah(String username, String namaLengkap, String peran, String sandi) {
        Pengguna p;
        if ("Admin".equals(peran)) {
            p = new Admin();
        } else if ("Petugas".equals(peran)) {
            p = new PetugasSirkulasi();
        } else {
            throw new AturanException("Peran akun harus Admin atau Petugas.");
        }
        p.setUsername(username == null ? null : username.trim());
        p.setNamaLengkap(namaLengkap == null ? null : namaLengkap.trim());
        p.validasi();
        periksaSandi(sandi);
        if (userDao.usernameAda(p.getUsername(), 0)) {
            throw new AturanException("Username " + p.getUsername() + " sudah dipakai.");
        }
        p.setStatusAktif(true);
        p.setPasswordHash(HashSandi.buat(sandi));
        return userDao.tambah(p);
    }

    public void ubah(int idUser, String username, String namaLengkap, String bagianLayanan) {
        Pengguna p = userDao.cariById(idUser);
        if (p == null) {
            throw new AturanException("Akun tidak ditemukan.");
        }
        if ("Anggota".equals(p.getRole())) {
            throw new AturanException("Akun Anggota diubah melalui menu Data Anggota.");
        }
        p.setUsername(username == null ? null : username.trim());
        p.setNamaLengkap(namaLengkap == null ? null : namaLengkap.trim());
        p.setBagianLayanan("Petugas".equals(p.getRole()) && bagianLayanan != null && !bagianLayanan.isBlank()
                ? bagianLayanan.trim() : null);
        p.validasi();
        if (userDao.usernameAda(p.getUsername(), idUser)) {
            throw new AturanException("Username " + p.getUsername() + " sudah dipakai.");
        }
        userDao.ubah(p);
    }

    public void resetSandi(int idUser, String sandiBaru) {
        periksaSandi(sandiBaru);
        if (userDao.cariById(idUser) == null) {
            throw new AturanException("Akun tidak ditemukan.");
        }
        userDao.ubahHash(idUser, HashSandi.buat(sandiBaru));
    }

    public void setAktif(int idUser, boolean aktif, int idPelaku) {
        if (!aktif && idUser == idPelaku) {
            throw new AturanException("Akun yang sedang dipakai tidak dapat dinonaktifkan.");
        }
        if (userDao.cariById(idUser) == null) {
            throw new AturanException("Akun tidak ditemukan.");
        }
        KoneksiDatabase.dalamTransaksi(() -> {
            userDao.setAktif(idUser, aktif);
            return null;
        });
    }
}
